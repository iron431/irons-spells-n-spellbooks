package io.redspace.skillcasting.summon;

import io.redspace.skillcasting.api.event.SummonEvent;
import io.redspace.skillcasting.data.CastContext;
import io.redspace.skillcasting.data.cast.CasterId;
import io.redspace.skillcasting.data.cast.CasterRef;
import io.redspace.skillcasting.data.cast.EntityCasterRef;
import io.redspace.skillcasting.data.recast.RecastInstance;
import io.redspace.skillcasting.data.recast.RecastResult;
import io.redspace.skillcasting.network.SyncSummonDataPacket;
import io.redspace.skillcasting.registry.SkillcastingAttachments;
import io.redspace.skillcasting.registry.SkillcastingComponentTypes;
import io.redspace.skillcasting.relation.Allyship;
import io.redspace.skillcasting.util.SkillcastingUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Unit;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent;
import net.neoforged.neoforge.event.entity.living.LivingConversionEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobDespawnEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.Set;
import java.util.UUID;

public final class SummonManager {
    public static void registerListeners(IEventBus bus) {
        bus.register(SummonManager.class);
        bus.register(PlayerSummonTravel.class);
    }

    public static @Nullable Entity summon(CastContext castContext, Entity summon, int lifetime) {
        CasterRef owner = SummonHelper.ownerOf(castContext);
        CasterId ownerId = owner.id();
        var spawn = new SummonEvent.Spawn(summon, ownerId, castContext, lifetime);
        if (NeoForge.EVENT_BUS.post(spawn).isCanceled()) {
            return null;
        }
        Entity created = spawn.getSummon();
        created.setData(SkillcastingAttachments.SUMMON_DATA, new SummonData(ownerId, isPlayerOwner(ownerId, owner, created.getServer()), spawn.getLifetime()));
        if (!castContext.level().addFreshEntity(created)) {
            return null;
        }
        castContext.getOrCreate(SkillcastingComponentTypes.SUMMONED_ENTITY_DATA, SummonedEntitiesCastData::new).add(created);
        castContext.set(SkillcastingComponentTypes.UNINTERRUPTIBLE_RECAST, Unit.INSTANCE);
        SkillcastingUtils.attachToContext(created, castContext);
        NeoForge.EVENT_BUS.post(new SummonEvent.Bound(created, ownerId, new SummonEvent.Bound.Cast(castContext)));
        return created;
    }

    public static void setOwner(Entity summon, CasterId ownerId) {
        bind(summon, ownerId, null);
    }

    public static void setOwner(Entity summon, CasterId ownerId, int lifetime) {
        bind(summon, ownerId, lifetime);
    }

    public static void unsummon(Entity summon, SummonEvent.Ended.Reason reason) {
        SummonData data = SummonData.find(summon);
        if (data != null) {
            end(summon, data, reason);
            data.setState(SummonData.State.ENDING);
        }
        if (summon instanceof ISummon iSummon) {
            iSummon.onUnsummon();
        } else {
            summon.discard();
        }
    }

    public static void dismissRecastSummons(CastContext castContext, RecastResult result) {
        if (result == RecastResult.TIMEOUT || castContext.level().isClientSide()) {
            return;
        }
        SummonedEntitiesCastData castData = castContext.getOrNull(SkillcastingComponentTypes.SUMMONED_ENTITY_DATA);
        if (castData == null) {
            return;
        }
        for (UUID uuid : Set.copyOf(castData.getSummons())) {
            Entity summon = findActiveSummon(castContext.level().getServer(), uuid);
            if (summon != null) {
                unsummon(summon, SummonEvent.Ended.Reason.DISMISSED);
            }
        }
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Pre event) {
        Entity summon = event.getEntity();
        SummonData data = SummonData.find(summon);
        if (data == null || summon.level().isClientSide()) {
            return;
        }
        SummonData.State state = data.state();
        if (state == SummonData.State.ENDING) {
            return;
        }
        // stale copies end without an event
        if (state == SummonData.State.ENDED || (data.playerOwned() && findPlayerOwner(summon, data) == null)) {
            endSilently(summon, data);
        } else if (data.countDown()) {
            unsummon(summon, SummonEvent.Ended.Reason.EXPIRED);
        }
        if (summon.isRemoved()) {
            event.setCanceled(true);
        }
    }

    // the combat tracker forgets the killing blow once the entity is removed
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDeath(LivingDeathEvent event) {
        var summon = event.getEntity();
        SummonData data = SummonData.find(summon);
        if (data == null || summon.level().isClientSide()) {
            return;
        }
        end(summon, data, SummonEvent.Ended.Reason.DIED);
        data.setState(SummonData.State.ENDING);
    }

    @SubscribeEvent
    public static void onLeaveLevel(EntityLeaveLevelEvent event) {
        Entity summon = event.getEntity();
        SummonData data = SummonData.find(summon);
        if (data == null || event.getLevel().isClientSide()) {
            return;
        }
        Entity.RemovalReason reason = summon.getRemovalReason();
        if (reason == null) {
            // the entity is still in the section being hidden, so it is not removed here
            if (data.playerOwned() && findPlayerOwner(summon, data) != null) {
                end(summon, data, SummonEvent.Ended.Reason.LEFT_BEHIND);
            }
            return;
        }
        if (reason == Entity.RemovalReason.KILLED) {
            end(summon, data, SummonEvent.Ended.Reason.DIED);
        } else if (reason.shouldDestroy()) {
            end(summon, data, SummonEvent.Ended.Reason.REMOVED);
        }
    }

    @SubscribeEvent
    public static void sendEndMessage(SummonEvent.Ended event) {
        Entity summon = event.getSummon();
        if (!(SummonHelper.getOwner(summon) instanceof ServerPlayer player)) {
            return;
        }
        if (event.getReason() != SummonEvent.Ended.Reason.DIED) {
            player.sendSystemMessage(Component.translatable("ui.skillcasting.summon_despawn_message", summon.getDisplayName()));
        } else if (summon instanceof LivingEntity living && summon.level().getGameRules().getBoolean(GameRules.RULE_SHOWDEATHMESSAGES)) {
            player.sendSystemMessage(living.getCombatTracker().getDeathMessage());
        }
    }

    @SubscribeEvent
    public static void onTravelToDimension(EntityTravelToDimensionEvent event) {
        Entity summon = event.getEntity();
        if (!SummonHelper.isSummon(summon)) {
            return;
        }
        Entity owner = SummonHelper.getOwner(summon);
        if (owner == null || !summon.hasIndirectPassenger(owner)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onMobDespawn(MobDespawnEvent event) {
        SummonData data = SummonData.find(event.getEntity());
        if (data != null && data.playerOwned()) {
            event.setResult(MobDespawnEvent.Result.DENY);
        }
    }

    @SubscribeEvent
    public static void onConversion(LivingConversionEvent.Pre event) {
        if (SummonHelper.isSummon(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer player && SummonHelper.isSummon(event.getTarget())) {
            PacketDistributor.sendToPlayer(player, syncPacket(event.getTarget()));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void cancelBlockedSummonDamage(LivingIncomingDamageEvent event) {
        LivingEntity summon = event.getEntity();
        DamageSource source = event.getSource();
        boolean summonInvolved = SummonHelper.getOwner(summon) != null || SummonHelper.findSummonSource(source) != null;
        if (summonInvolved && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && !Allyship.canHurt(source, summon)) {
            event.setCanceled(true);
        }
    }

    static void sync(Entity summon) {
        PacketDistributor.sendToPlayersTrackingEntity(summon, syncPacket(summon));
    }

    static void leaveRecast(CasterRef owner, UUID summon) {
        RecastInstance recast = SummonHelper.findRecastListing(owner.get(), summon);
        if (recast != null) {
            recast.components().getOrNull(SkillcastingComponentTypes.SUMMONED_ENTITY_DATA.get()).handleRemove(summon, owner, recast);
        }
    }

    private static void bind(Entity summon, CasterId ownerId, @Nullable Integer lifetime) {
        if (summon instanceof Player) {
            throw new IllegalArgumentException("A player cannot be a summon");
        }
        CasterRef owner = ownerId.resolve(summon.level());
        CasterId previousOwner = SummonHelper.getOwnerId(summon);
        if (previousOwner != null && !previousOwner.equals(ownerId) && !summon.level().isClientSide()) {
            leaveRecast(summon);
        }
        summon.setData(SkillcastingAttachments.SUMMON_DATA, new SummonData(ownerId, isPlayerOwner(ownerId, owner, summon.getServer()), lifetime));
        if (summon.level().isClientSide()) {
            return;
        }
        sync(summon);
        SummonEvent.Bound.Source source = previousOwner == null || previousOwner.equals(ownerId)
                ? new SummonEvent.Bound.Assigned()
                : new SummonEvent.Bound.Transferred(previousOwner);
        NeoForge.EVENT_BUS.post(new SummonEvent.Bound(summon, ownerId, source));
    }

    private static void end(Entity summon, SummonData data, SummonEvent.Ended.Reason reason) {
        // Ended fires once per summon
        if (data.state() != SummonData.State.ACTIVE) {
            return;
        }
        data.setState(SummonData.State.ENDED);
        leaveRecast(summon);
        NeoForge.EVENT_BUS.post(new SummonEvent.Ended(summon, data.owner(), reason));
    }

    private static void endSilently(Entity summon, SummonData data) {
        leaveRecast(summon);
        // so leaving the level fires no Ended
        summon.removeData(SkillcastingAttachments.SUMMON_DATA);
        summon.discard();
    }

    private static @Nullable Entity findActiveSummon(MinecraftServer server, UUID uuid) {
        for (ServerLevel level : server.getAllLevels()) {
            Entity entity = level.getEntity(uuid);
            SummonData data = entity == null ? null : SummonData.find(entity);
            if (data != null && data.state() == SummonData.State.ACTIVE) {
                return entity;
            }
        }
        return null;
    }

    // a dead player leaves the level 20 ticks after death but stays listed until it respawns
    private static @Nullable Player findPlayerOwner(Entity summon, SummonData data) {
        if (!(data.owner() instanceof CasterId.Entity owner) || !(summon.level() instanceof ServerLevel level)) {
            return null;
        }
        if (level.getEntity(owner.uuid()) instanceof Player player) {
            return player;
        }
        ServerPlayer player = findListedPlayer(level.getServer(), owner);
        return player != null && player.level() == level ? player : null;
    }

    private static @Nullable ServerPlayer findListedPlayer(@Nullable MinecraftServer server, CasterId.Entity owner) {
        return server == null ? null : server.getPlayerList().getPlayer(owner.uuid());
    }

    private static boolean isPlayerOwner(CasterId ownerId, @Nullable CasterRef owner, @Nullable MinecraftServer server) {
        if (owner instanceof EntityCasterRef(Entity entity)) {
            return entity instanceof Player && !(entity instanceof FakePlayer);
        }
        return ownerId instanceof CasterId.Entity entityId && findListedPlayer(server, entityId) != null;
    }

    private static void leaveRecast(Entity summon) {
        CasterRef owner = SummonHelper.getOwnerRef(summon);
        // a player in another level or dead still holds the recast
        if (owner == null && SummonHelper.getOwnerId(summon) instanceof CasterId.Entity ownerId) {
            ServerPlayer player = findListedPlayer(summon.getServer(), ownerId);
            owner = player == null ? null : CasterRef.entity(player);
        }
        if (owner != null) {
            leaveRecast(owner, summon.getUUID());
        }
    }

    private static SyncSummonDataPacket syncPacket(Entity summon) {
        SummonData data = SummonData.find(summon);
        CasterRef owner = SummonHelper.getOwnerRef(summon);
        CasterId ownerId = owner == null ? data.owner() : owner.id();
        return new SyncSummonDataPacket(summon.getId(), ownerId, data.playerOwned());
    }
}
