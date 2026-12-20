package io.redspace.skillcasting.summon;

import io.redspace.skillcasting.api.event.SummonEvent;
import io.redspace.skillcasting.data.cast.CasterId;
import io.redspace.skillcasting.data.cast.CasterRef;
import io.redspace.skillcasting.registry.SkillcastingAttachments;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

final class PlayerSummonTravel {
    private static final Set<ServerPlayer> PENDING_RESTORES = new LinkedHashSet<>();
    private static final int PLACEMENT_TRIES = 8;
    private static final double PLACEMENT_RADIUS = 2;

    // vanilla writes the player file before the player leaves its level
    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            store(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerLeaveLevel(EntityLeaveLevelEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && !(player instanceof FakePlayer) && !event.getLevel().isClientSide()) {
            store(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerJoinLevel(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && !(player instanceof FakePlayer) && !event.getLevel().isClientSide()) {
            PENDING_RESTORES.add(player);
        }
    }

    // adding entities inside the player's join is unsafe, and its chunk may not be loaded yet
    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        for (ServerPlayer player : List.copyOf(PENDING_RESTORES)) {
            if (player.isRemoved()) {
                PENDING_RESTORES.remove(player);
            } else if (player.serverLevel().isPositionEntityTicking(player.blockPosition())) {
                PENDING_RESTORES.remove(player);
                restore(player);
            }
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        PENDING_RESTORES.clear();
    }

    private static void store(ServerPlayer player) {
        // vanilla carries the player's vehicle and its passengers itself
        Entity root = player.getRootVehicle();
        StoredSummons stored = player.getData(SkillcastingAttachments.STORED_SUMMONS);
        for (Entity summon : SummonHelper.getSummons(player.server, CasterId.entity(player))) {
            if (summon.isRemoved() || summon == root || root.hasIndirectPassenger(summon)) {
                continue;
            }
            // Entity.save refuses a passenger, so ask the type instead
            if (!summon.getType().canSerialize()) {
                SummonManager.unsummon(summon, SummonEvent.Ended.Reason.LEFT_BEHIND);
                continue;
            }
            summon.stopRiding();
            summon.ejectPassengers();
            CompoundTag tag = new CompoundTag();
            summon.save(tag);
            stored.add(tag);
            summon.remove(Entity.RemovalReason.UNLOADED_WITH_PLAYER);
        }
    }

    private static void restore(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        for (CompoundTag tag : player.getData(SkillcastingAttachments.STORED_SUMMONS).takeAll()) {
            // a copy of a summon that is already loaded, such as from an autosave before a crash
            if (tag.hasUUID("UUID") && isLoaded(player, tag)) {
                continue;
            }
            Entity summon = EntityType.create(tag, level).orElse(null);
            if (summon != null) {
                placeBeside(player, summon);
            }
            if ((summon == null || !level.addFreshEntity(summon)) && tag.hasUUID("UUID")) {
                SummonManager.leaveRecast(CasterRef.entity(player), tag.getUUID("UUID"));
            }
        }
        // clients know the owner by the entity id the player had when they began tracking
        for (Entity summon : SummonHelper.getSummons(level.getServer(), CasterId.entity(player))) {
            SummonManager.sync(summon);
        }
    }

    private static boolean isLoaded(ServerPlayer player, CompoundTag tag) {
        for (ServerLevel level : player.server.getAllLevels()) {
            if (level.getEntity(tag.getUUID("UUID")) != null) {
                return true;
            }
        }
        return false;
    }

    private static void placeBeside(ServerPlayer player, Entity summon) {
        for (int i = 0; i < PLACEMENT_TRIES; i++) {
            summon.setPos(player.getX() + (player.getRandom().nextDouble() * 2 - 1) * PLACEMENT_RADIUS,
                    player.getY(),
                    player.getZ() + (player.getRandom().nextDouble() * 2 - 1) * PLACEMENT_RADIUS);
            if (player.serverLevel().noCollision(summon)) {
                return;
            }
        }
        summon.setPos(player.getX(), player.getY(), player.getZ());
    }
}
