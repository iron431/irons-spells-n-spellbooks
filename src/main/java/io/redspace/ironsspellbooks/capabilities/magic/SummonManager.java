package io.redspace.ironsspellbooks.capabilities.magic;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.api.events.summon.SummonEvent;
import io.redspace.ironsspellbooks.api.spells.SpellcastingComponentTypes;
import io.redspace.ironsspellbooks.data.IronsDataStorage;
import io.redspace.ironsspellbooks.entity.mobs.IMagicSummon;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import io.redspace.ironsspellbooks.util.Log;
import io.redspace.skillcasting.data.CastContext;
import io.redspace.skillcasting.data.cast.CasterRef;
import io.redspace.skillcasting.data.recast.RecastInstance;
import io.redspace.skillcasting.data.recast.RecastResult;
import io.redspace.skillcasting.data.SkillcastingData;
import io.redspace.skillcasting.registry.SkillcastingComponentTypes;
import io.redspace.skillcasting.relation.Allyship;
import io.redspace.skillcasting.util.SkillcastingUtils;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Unit;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.INBTSerializable;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.apache.commons.lang3.stream.Streams;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.UUID;

@EventBusSubscriber
public class SummonManager implements INBTSerializable<CompoundTag> {

    record ExpirationInstance(UUID uuid, int summonedServerTick, int expirationServerTick) {
    }

    public static final SummonManager INSTANCE = new SummonManager();

    /**
     * Map of Owner UUID to a List of their serialized summoned mobs, including additional "summon_duration_remaining" entry.
     * It is populated when a player disconnects, including when the server stops. This means it is the only thing that must be written to disk.
     */
    private final HashMap<UUID, List<CompoundTag>> offlineSummonersToSavedEntities = new HashMap<>();
    /**
     * A quick lookup holding a summon's owner information. A summon can only have 1 owner
     */
    private final HashMap<UUID, UUID> summonToOwner = new HashMap<>();
    /**
     * Map of Owner UUID to a set of UUID's of active summoned creatures
     */
    private final HashMap<UUID, Set<UUID>> ownerToSummons = new HashMap<>();
    /**
     * Heap-Based Priority Queue of Expiration Instances, sorted by nearest to expiration time. Chosen for Constant-time peeking, as queue/dequeue operations are separated by large quantities of real-life time
     */
    private final PriorityQueue<ExpirationInstance> summonExpirations = new PriorityQueue<>(Comparator.comparingInt(ExpirationInstance::expirationServerTick));

    /**
     * Attempts to perform entity-lookup for the owner of the summon. Always returns null on the client.
     */
    public static @Nullable Entity getOwner(@NotNull Entity summon) {
        if (summon.level instanceof ServerLevel serverLevel) {
            if (INSTANCE.summonToOwner.containsKey(summon.getUUID())) {
                return serverLevel.getEntity(INSTANCE.summonToOwner.get(summon.getUUID()));
            }
        }
        return null;
    }

    public static Set<UUID> getSummons(Entity owner) {
        return Set.copyOf(INSTANCE.ownerToSummons.getOrDefault(owner.getUUID(), Set.of()));
    }

    public static boolean isRecastSummon(Entity owner, UUID summon) {
        if (!SkillcastingData.has(owner)) {
            return false;
        }
        for (RecastInstance recast : SkillcastingData.get(owner).recasts().getActiveRecasts()) {
            SummonedEntitiesCastData summons = recast.components().getOrNull(SpellcastingComponentTypes.SUMMONED_ENTITY_DATA.get());
            if (summons != null && summons.getSummons().contains(summon)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Assigns summon to given owner. Removes any previously present associations
     */
    public static void setOwner(@NotNull Entity summon, @NotNull Entity owner) {
        // fixme: this is not compatible on the client
        removeSummon(summon);
        INSTANCE.summonToOwner.put(summon.getUUID(), owner.getUUID());
        startTrackingSummon(owner, summon);
        IronsDataStorage.INSTANCE.setDirty();
        if (owner.level() instanceof ServerLevel) {
            NeoForge.EVENT_BUS.post(new SummonEvent.OwnerSet(summon, CasterRef.entity(owner)));
        }
    }

    /**
     * Helper to handle all summon initialization logic for summons not produced by a cast (see {@link #summon} for casts)
     */
    public static void initSummon(@Nullable Entity owner, Entity summon, int duration, SummonedEntitiesCastData summonedEntitiesCastData) {
        // fixme: this is not compatible on the client
        if (owner != null) {
            setOwner(summon, owner);
        }
        setDuration(summon, duration);
        summonedEntitiesCastData.add(summon);
    }

    /**
     * Spawns a cast-produced summon: posts {@link SummonEvent.Pre} (cancellable, may substitute the entity), adds the resulting entity to the level,
     * assigns ownership and duration, records it in the given cast data, attaches it to the cast context and posts {@link SummonEvent.Post}.
     *
     * @return the spawned entity (possibly substituted by an event listener), or null if the spawn was cancelled
     */
    public static @Nullable Entity summon(CastContext castContext, Entity summon, int duration, SummonedEntitiesCastData summonedEntitiesCastData) {
        var pre = new SummonEvent.Pre(summon, castContext.caster(), castContext);
        if (NeoForge.EVENT_BUS.post(pre).isCanceled()) {
            return null;
        }
        Entity creature = pre.getSummon();
        castContext.level().addFreshEntity(creature);
        initSummon(castContext.entityOwner(), creature, duration, summonedEntitiesCastData);
        SkillcastingUtils.attachToContext(creature, castContext);
        NeoForge.EVENT_BUS.post(new SummonEvent.Post(creature, castContext.caster(), castContext));
        return creature;
    }

    /**
     * Dismisses a summon: posts {@link SummonEvent.Unsummon}, then calls {@link IMagicSummon#onUnSummon()} or {@link Entity#discard()}
     */
    public static void unsummon(Entity summon, SummonEvent.Unsummon.Reason reason) {
        var owner = getOwner(summon);
        NeoForge.EVENT_BUS.post(new SummonEvent.Unsummon(summon, owner == null ? null : CasterRef.entity(owner), reason));
        if (summon instanceof IMagicSummon magicSummon) {
            magicSummon.onUnSummon();
        } else {
            summon.discard();
        }
    }

    /**
     * Begins tracking this summon for a duration, upon which calling {@link IMagicSummon#onUnSummon()} or {@link Entity#discard()} after the set time
     *
     * @param summon   Entity to track
     * @param duration Duration to live in ticks
     */
    public static void setDuration(Entity summon, int duration) {
        if (!(summon.level instanceof ServerLevel serverLevel)) return;
        INSTANCE.summonExpirations.add(new ExpirationInstance(summon.getUUID(), serverLevel.getServer().getTickCount(), serverLevel.getServer().getTickCount() + duration));
    }

    /**
     * Removes summon from ownership of its owner, and handles all cleanup thereof
     *
     * @param summon Entity to decouple from its owner
     */
    public static void removeSummon(Entity summon) {
        // decouple summon from owner
        UUID owner = INSTANCE.summonToOwner.remove(summon.getUUID());
        if (owner == null) {
            return;
        }
        IronsDataStorage.INSTANCE.setDirty();
        Set<UUID> summons = INSTANCE.ownerToSummons.get(owner);
        if (summons == null) {
            return;
        }
        // remove summon from owner's "party"
        var summonUuid = summon.getUUID();
        summons.remove(summonUuid);
        IronsDataStorage.INSTANCE.setDirty();
        if (summons.isEmpty()) {
            INSTANCE.ownerToSummons.remove(owner);
        }
        if (summon.level instanceof ServerLevel serverLevel) {
            removeFromRecastData(serverLevel, owner, summonUuid);
        }
    }

    /**
     * Handles unsummon functionality of a Recast Finishing, including manual recast or recast timing out. Takes item buffs into account.
     */
    public static void recastFinishedHelper(CastContext castContext, RecastResult recastResult) {
        // summons automatically die on timeout, only handle other cases
        if (recastResult != RecastResult.TIMEOUT) {
            SummonedEntitiesCastData summonedEntitiesCastData = castContext.getOrNull(SpellcastingComponentTypes.SUMMONED_ENTITY_DATA);
            if (summonedEntitiesCastData != null && castContext.level() instanceof ServerLevel serverLevel) {
                Set<UUID> uuids = Set.copyOf(summonedEntitiesCastData.getSummons());
                uuids.forEach(uuid -> {
                    var toRemove = serverLevel.getEntity(uuid);
                    if (toRemove != null) {
                        unsummon(toRemove, SummonEvent.Unsummon.Reason.DISMISSED);
                    }
                });
            }
        }
        if (castContext.entityOwner() instanceof LivingEntity livingEntity && ItemRegistry.GREATER_CONJURERS_TALISMAN.get().isEquippedBy(livingEntity)) {
            castContext.set(SkillcastingComponentTypes.IGNORE_COOLDOWN, Unit.INSTANCE);
        }
    }

    private static void removeFromRecastData(ServerLevel level, UUID ownerUuid, UUID summonUuid) {
        if (!(level.getEntity(ownerUuid) instanceof Player player)) {
            return;
        }
        var recasts = SkillcastingData.get(player).recasts();
        for (RecastInstance recastInstance : recasts.getActiveRecasts()) {
            if (recastInstance.components().has(SpellcastingComponentTypes.SUMMONED_ENTITY_DATA.get())) {
                SummonedEntitiesCastData summonData = recastInstance.components().getOrNull(SpellcastingComponentTypes.SUMMONED_ENTITY_DATA.get());
                if (summonData.getSummons().contains(summonUuid)) {
                    summonData.handleRemove(summonUuid, CasterRef.entity(player), recastInstance);
                    break;
                }
            }
        }
    }

    /**
     * Linear search over {@link SummonManager#summonExpirations}
     */
    private Optional<ExpirationInstance> getExpirationInstance(UUID uuid) {
        for (ExpirationInstance inst : summonExpirations) {
            if (inst.uuid.equals(uuid)) {
                return Optional.of(inst);
            }
        }
        return Optional.empty();
    }

    private int getExpirationTick(UUID uuid) {
        return getExpirationInstance(uuid).map(ExpirationInstance::expirationServerTick).orElse(0);
    }

    /**
     * Links summon to owner, and adds to or initializes owner's summon tracking
     */
    private static void startTrackingSummon(Entity owner, Entity summon) {
        Set<UUID> summons = INSTANCE.ownerToSummons.computeIfAbsent(owner.getUUID(), uuid -> new HashSet<>());
        summons.add(summon.getUUID());
        IronsDataStorage.INSTANCE.setDirty();
    }

    /**
     * Removes the summoner and their summons from {@link SummonManager#ownerToSummons}, {@link SummonManager#summonToOwner}, and {@link SummonManager#summonExpirations}
     */
    private void stopTrackingSummonerAndSummons(Entity summoner) {
        var summons = ownerToSummons.remove(summoner.getUUID());
        if (summons != null) {
            IronsDataStorage.INSTANCE.setDirty();
            summons.forEach(summonUUID -> {
                if (summonToOwner.remove(summonUUID) != null) {
                    getExpirationInstance(summonUUID).ifPresent(summonExpirations::remove);
                }
            });
        }
    }

    /**
     * Stops tracking the expiration time for this entity
     */
    public static void stopTrackingExpiration(Entity summon) {
        INSTANCE.getExpirationInstance(summon.getUUID()).ifPresent(INSTANCE.summonExpirations::remove);
    }

    /**
     * Removes active summons from the world and serializes them to world storage
     */
    public synchronized void saveSummonerData(ServerLevel serverLevel, Entity summoner) {
        Set<UUID> summons = ownerToSummons.get(summoner.getUUID());
        if (summons == null) {
            return;
        }
        var savedSummons = new ArrayList<CompoundTag>();
        List<Entity> toRemove = new ArrayList<>();
        for (UUID uuid : summons) {
            Entity entity = serverLevel.getEntity(uuid);
            if (entity != null && !entity.isRemoved() && entity.isAddedToLevel()) {
                CompoundTag saveData = new CompoundTag();
                entity.save(saveData);
                int durationRemaining = INSTANCE.getExpirationTick(entity.getUUID()) - serverLevel.getServer().getTickCount();
                saveData.putInt("summon_duration_remaining", durationRemaining);
                savedSummons.add(saveData);
                toRemove.add(entity);
            }
        }
        for (Entity entity : toRemove) {
            entity.setRemoved(Entity.RemovalReason.UNLOADED_WITH_PLAYER);
        }
        IronsDataStorage.INSTANCE.setDirty();
        INSTANCE.offlineSummonersToSavedEntities.put(summoner.getUUID(), savedSummons);
        INSTANCE.stopTrackingSummonerAndSummons(summoner);
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider pRegistries) {
        CompoundTag manager = new CompoundTag();
        ListTag offlineSummonsInstances = new ListTag();
        for (var entry : offlineSummonersToSavedEntities.entrySet()) {
            CompoundTag tag = new CompoundTag();
            tag.putUUID("summoner", entry.getKey());
            ListTag summons = new ListTag();
            summons.addAll(entry.getValue());
            tag.put("summons", summons);
            offlineSummonsInstances.add(tag);
        }
        manager.put("OfflineSummons", offlineSummonsInstances);
        return manager;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider pRegistries, CompoundTag compoundTag) {
        ListTag offline = compoundTag.getList("OfflineSummons", Tag.TAG_COMPOUND);
        for (Tag tag : offline) {
            CompoundTag entry = (CompoundTag) tag;
            var uuid = entry.getUUID("summoner");
            ListTag summons = entry.getList("summons", Tag.TAG_COMPOUND);
            ArrayList<CompoundTag> summonsList = new ArrayList<>();
            summons.forEach(t -> summonsList.add((CompoundTag) t));
            offlineSummonersToSavedEntities.put(uuid, summonsList);
        }
    }

    @SubscribeEvent
    public static void levelTick(ServerTickEvent.Post event) {
        var server = event.getServer();
        int tick = server.getTickCount();
        if (!INSTANCE.summonExpirations.isEmpty() && tick % 20 == 0) {
            var nextDespawn = INSTANCE.summonExpirations.peek();
            while (nextDespawn.expirationServerTick < tick) {
                INSTANCE.summonExpirations.remove();

                var uuid = nextDespawn.uuid;
                Entity toRemove = Streams.of(server.getAllLevels())
                        .map(level -> level.getEntity(uuid))
                        .filter(Objects::nonNull)
                        .findFirst()
                        .orElse(null);
                if (toRemove != null) {
                    unsummon(toRemove, SummonEvent.Unsummon.Reason.EXPIRED);
                }

                if (INSTANCE.summonExpirations.isEmpty()) {
                    break;
                } else {
                    nextDespawn = INSTANCE.summonExpirations.peek();
                }
            }
        }
        if (Log.SUMMON_MANAGER && tick % 100 == 0) {
            IronsSpellbooks.LOGGER.debug("SummonManagerDump -------------");
            IronsSpellbooks.LOGGER.debug("SummonManagerDump ownerToSummons: {}", INSTANCE.ownerToSummons.toString());
            IronsSpellbooks.LOGGER.debug("SummonManagerDump summonToOwner: {}", INSTANCE.summonToOwner.toString());
            IronsSpellbooks.LOGGER.debug("SummonManagerDump summonExpirations: {}", INSTANCE.summonExpirations.toString());
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void cancelBlockedDamage(LivingIncomingDamageEvent event) {
        LivingEntity summon = event.getEntity();
        DamageSource source = event.getSource();
        if (getOwner(summon) != null && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && !Allyship.canHurt(source, summon)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
//        event.getServer().getPlayerList().getPlayers().forEach(INSTANCE::handlePlayerDisconnect);
        List<UUID> summoners = INSTANCE.ownerToSummons.keySet().stream().toList();
        for (ServerLevel serverLevel : event.getServer().getAllLevels()) {
            for (UUID summonerId : summoners) {
                Entity summoner = serverLevel.getEntity(summonerId);
                if (summoner != null) {
                    INSTANCE.saveSummonerData(serverLevel, summoner);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onSummonerLogin(EntityJoinLevelEvent event) {
        if (INSTANCE.offlineSummonersToSavedEntities.isEmpty()) {
            return;
        }
        var entity = event.getEntity();
        if (entity.level instanceof ServerLevel serverLevel) {
            IronsDataStorage.INSTANCE.setDirty();
            var savedSummons = INSTANCE.offlineSummonersToSavedEntities.remove(entity.getUUID());
            if (savedSummons != null) {
                // Note: summons always get added to summoner's level, even if that conflicts with where they were saved
                // However, it is logically impossible for a summon to not be in the summoner's level, so that should be fine
                var server = serverLevel.getServer();
                Set<UUID> summonsSet = new HashSet<>();
                UUID ownerUUID = entity.getUUID();
                for (CompoundTag summon : savedSummons) {
                    var summonedEntity = EntityType.create(summon, serverLevel).orElse(null);
                    if (summonedEntity != null) {
                        serverLevel.addFreshEntityWithPassengers(summonedEntity);
                        var summonUUID = summonedEntity.getUUID();
                        summonsSet.add(summonUUID);
                        INSTANCE.summonToOwner.put(summonUUID, ownerUUID);
                        INSTANCE.summonExpirations.add(new ExpirationInstance(summonUUID, server.getTickCount(), server.getTickCount() + summon.getInt("summon_duration_remaining")));
                    }
                    INSTANCE.ownerToSummons.put(ownerUUID, summonsSet);
                }
            }
        }
    }
//    @SubscribeEvent
//    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
//        var player = event.getEntity();
//        if (player.level instanceof ServerLevel serverLevel) {
//            IronsDataStorage.INSTANCE.setDirty();
//            var savedSummons = INSTANCE.offlineSummonersToSavedEntities.remove(player.getUUID());
//            var server = serverLevel.getServer();
//            if (savedSummons != null) {
//                // Note: summons always get added to summoner's level, even if that conflicts with where they were saved
//                // However, it is logically impossible for a summon to not be in the summoner's level, so that should be fine
//                Set<UUID> summonsSet = new HashSet<>();
//                UUID ownerUUID = player.getUUID();
//                for (CompoundTag summon : savedSummons) {
//                    var summonedEntity = EntityType.create(summon, serverLevel).orElse(null);
//                    if (summonedEntity != null) {
//                        serverLevel.addFreshEntityWithPassengers(summonedEntity);
//                        var summonUUID = summonedEntity.getUUID();
//                        summonsSet.add(summonUUID);
//                        INSTANCE.summonToOwner.put(summonUUID, ownerUUID);
//                        INSTANCE.summonExpirations.add(new ExpirationInstance(summonUUID, server.getTickCount(), server.getTickCount() + summon.getInt("summon_duration_remaining")));
//                    }
//                    INSTANCE.ownerToSummons.put(ownerUUID, summonsSet);
//                }
//            }
//        }
//    }
}