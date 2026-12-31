package io.redspace.ironsspellbooks.effect.guiding_bolt;

import io.redspace.ironsspellbooks.util.Utils;
import io.redspace.ironsspellbooks.data.IronsDataStorage;
import io.redspace.ironsspellbooks.network.spells.GuidingBoltManagerStartTrackingPacket;
import io.redspace.ironsspellbooks.network.spells.GuidingBoltManagerStopTrackingPacket;
import io.redspace.ironsspellbooks.util.ModTags;
import net.minecraft.client.Minecraft;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.INBTSerializable;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@EventBusSubscriber
public class GuidingBoltManager implements INBTSerializable<CompoundTag> {

    public static final GuidingBoltManager INSTANCE = new GuidingBoltManager();
    // Client and server managers must be separated so that singleplayer instances do not reuse the same static data
    public static final GuidingBoltManager CLIENT_INSTANCE = new GuidingBoltManager();
    private final HashMap<UUID, HashSet<Projectile>> trackedEntities = new HashMap<>();
    private final HashMap<ResourceKey<Level>, List<Projectile>> dirtyProjectiles = new HashMap<>();
    private final int tickDelay = 1;

    public void startTracking(LivingEntity entity) {
        if (!entity.level.isClientSide) {
            if (!trackedEntities.containsKey(entity.getUUID())) {
                trackedEntities.put(entity.getUUID(), new HashSet<>());
                IronsDataStorage.INSTANCE.setDirty();
            }
        }
    }

    public void stopTracking(LivingEntity entity) {
        if (!entity.level.isClientSide) {
            trackedEntities.remove(entity.getUUID());
            IronsDataStorage.INSTANCE.setDirty();
            PacketDistributor.sendToPlayersTrackingEntity(entity, new GuidingBoltManagerStopTrackingPacket(entity));
        }
    }

    public void clear() {
        trackedEntities.clear();
        dirtyProjectiles.clear();
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider pRegistries) {
        var tag = new CompoundTag();
        ListTag uuids = new ListTag();
        for (UUID key : trackedEntities.keySet()) {
            uuids.add(NbtUtils.createUUID(key));
        }
        tag.put("TrackedEntities", uuids);
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider pRegistries, CompoundTag compoundTag) {
        ListTag list = compoundTag.getList("TrackedEntities", 11);
        for (Tag uuidTag : list) {
            try {
                var uuid = NbtUtils.loadUUID(uuidTag);
                trackedEntities.put(uuid, new HashSet<>());
            } catch (Exception ignored) {
                continue;
            }
        }
    }

    @SubscribeEvent
    public static void onProjectileShot(EntityJoinLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel serverLevel) {
            if (!INSTANCE.trackedEntities.isEmpty() && event.getEntity() instanceof Projectile projectile && !projectile.getType().is(ModTags.GUIDING_BOLT_IMMUNE)) {
                INSTANCE.dirtyProjectiles.computeIfAbsent(serverLevel.dimension(), (key) -> new ArrayList<>()).add(projectile);
            }
        }
    }

    @SubscribeEvent
    public static void onProjectileLeave(EntityLeaveLevelEvent event) {
        if (event.getEntity() instanceof Projectile projectile) {
            getManagerFor(event.getLevel()).trackedEntities.values().forEach(projectiles -> projectiles.remove(projectile));
        }
    }

    @SubscribeEvent
    public static void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel().isClientSide()) {
            CLIENT_INSTANCE.clear();
        }
    }

    private static GuidingBoltManager getManagerFor(Level level) {
        return level.isClientSide() ? CLIENT_INSTANCE : INSTANCE;
    }

    /**
     * Delayed handler for checking if dirty projectiles that have just been added to the level should be tracked. Does not perform homing itself.
     */
    @SubscribeEvent
    public static void serverTick(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel serverLevel) {
            List<Projectile> dirtyProjectiles = INSTANCE.dirtyProjectiles.remove(serverLevel.dimension());
            if (dirtyProjectiles == null) {
                return;
            }
            HashMap<Entity, List<Projectile>> toSync = new HashMap<Entity, List<Projectile>>();
            for (Projectile projectile : dirtyProjectiles) {
                if (projectile.isAddedToLevel() && !projectile.isRemoved()) {
                    Vec3 start = projectile.position();
                    int searchRange = 48;
                    Vec3 end = Utils.raycastForBlock(serverLevel, start, projectile.getDeltaMovement().normalize().scale(searchRange).add(start), ClipContext.Fluid.NONE).getLocation();
                    for (Map.Entry<UUID, HashSet<Projectile>> entityToTrackedProjectiles : GuidingBoltManager.INSTANCE.trackedEntities.entrySet()) {
                        var entity = serverLevel.getEntity(entityToTrackedProjectiles.getKey());
                        if (entity != null) {
                            if (Math.abs(entity.getX() - projectile.getX()) > searchRange || Math.abs(entity.getY() - projectile.getY()) > searchRange || Math.abs(entity.getZ() - projectile.getZ()) > searchRange) {
                                continue;
                            }
                            float homeRadius = 3.5f + Math.min(entity.getBbWidth() * .5f, 2);
                            if (!entity.equals(projectile.getOwner()) && (entity.getBoundingBox().inflate(homeRadius).contains(start) || Utils.checkEntityIntersecting(entity, start, end, homeRadius).getType() == HitResult.Type.ENTITY)) {
                                updateTrackedProjectiles(entityToTrackedProjectiles.getValue(), projectile);
                                toSync.computeIfAbsent(entity, (key) -> new ArrayList<>()).add(projectile);
                                break;
                            }
                        }
                    }
                }
            }
            for (Map.Entry<Entity, List<Projectile>> entry : toSync.entrySet()) {
                var entity = entry.getKey();
                PacketDistributor.sendToPlayersTrackingEntity(entity, new GuidingBoltManagerStartTrackingPacket(entity, entry.getValue()));
            }
        }
    }

    private static void updateTrackedProjectiles(Set<Projectile> tracked, Projectile toTrack) {
        updateTrackedProjectiles(tracked, Set.of(toTrack));
    }

    private static void updateTrackedProjectiles(Set<Projectile> tracked, Set<Projectile> toTrack) {
        tracked.removeIf(Entity::isRemoved);
        tracked.addAll(toTrack);
    }

    /**
     * Handles homing for an entity on a per-entity basis
     */
    @SubscribeEvent
    public static void livingTick(EntityTickEvent.Pre event) {
        GuidingBoltManager manager = getManagerFor(event.getEntity().level);
//        if (MinecraftInstanceHelper.getPlayer() == event.getEntity() && event.getEntity().tickCount % 20 == 0) {
//            IronsSpellbooks.LOGGER.debug("\nGuiding Bolt Dump");
//            for (Map.Entry entry : GuidingBoltManager.INSTANCE.trackedEntities.entrySet()) {
//                IronsSpellbooks.LOGGER.debug("{}: {}", entry.getKey(), entry.getValue());
//            }
//        }
        if (manager.trackedEntities.isEmpty()) {
            return;
        }
        if (event.getEntity() instanceof LivingEntity livingEntity) {
            if (livingEntity.tickCount % manager.tickDelay == 0) {
                var projectiles = manager.trackedEntities.get(event.getEntity().getUUID());
                if (projectiles != null) {
                    if (livingEntity.isRemoved() || livingEntity.isDeadOrDying()) {
                        manager.stopTracking(livingEntity);
                        return;
                    }
                    List<Projectile> projectilesToRemove = new ArrayList<>();
                    for (Projectile projectile : projectiles) {
                        Vec3 motion = projectile.getDeltaMovement();
                        float speed = (float) motion.length();
                        Vec3 home = livingEntity.getBoundingBox().getCenter().subtract(projectile.position()).normalize().scale(speed * .55f * manager.tickDelay / 3f);
                        if (projectile.isRemoved() || home.dot(motion) < -0.75) {
                            //We have passed the entity
                            projectilesToRemove.add(projectile);
                            continue;
                        }
                        Vec3 newMotion = motion.add(home).normalize().scale(speed);
                        projectile.setDeltaMovement(newMotion);
                    }
                    projectiles.removeAll(projectilesToRemove);
                }
            }
        }
    }

    public static void handleClientboundStartTracking(UUID uuid, List<Integer> projectileIds) {
        var level = Minecraft.getInstance().level;
        Set<Projectile> projectiles = new HashSet<>();
        for (Integer i : projectileIds) {
            if (level.getEntity(i) instanceof Projectile projectile) {
                updateTrackedProjectiles(projectiles, projectile);
            }
        }
        CLIENT_INSTANCE.trackedEntities.computeIfAbsent(uuid, (key) -> new HashSet<>()).addAll(projectiles);
    }

    public static void handleClientboundStopTracking(UUID uuid) {
        CLIENT_INSTANCE.trackedEntities.remove(uuid);
    }
}
