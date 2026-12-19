package io.redspace.ironsspellbooks.entity.spells.black_hole;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.config.ServerConfigs;
import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.entity.mobs.AntiMagicSusceptible;
import io.redspace.ironsspellbooks.registries.EntityRegistry;
import io.redspace.ironsspellbooks.registries.SoundRegistry;
import io.redspace.ironsspellbooks.util.ParticleHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;

import java.util.ArrayList;
import java.util.List;

public class BlackHole extends Projectile implements AntiMagicSusceptible {
    private static final EntityDataAccessor<Float> DATA_RADIUS = SynchedEntityData.defineId(BlackHole.class, EntityDataSerializers.FLOAT);

    public BlackHole(EntityType<? extends Projectile> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    public BlackHole(Level pLevel, LivingEntity owner) {
        this(EntityRegistry.BLACK_HOLE.get(), pLevel);
        setOwner(owner);
    }

    List<Entity> trackingEntities = new ArrayList<>();

    @Override
    public void onAntiMagic(MagicData playerMagicData) {
    }

    public void refreshDimensions() {
        double d0 = this.getX();
        double d1 = this.getY();
        double d2 = this.getZ();
        super.refreshDimensions();
        this.setPos(d0, d1, d2);
    }


    private float damage;
    private int duration = 20 * 15 * 2;

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public void setDamage(float damage) {
        this.damage = damage;
    }

    public float getDamage() {
        return damage;
    }

    @Override
    public EntityDimensions getDimensions(Pose pPose) {
        return EntityDimensions.scalable(this.getRadius() * 2.0F, this.getRadius() * 2.0F);
    }

    protected void defineSynchedData(SynchedEntityData.Builder pBuilder) {
        pBuilder.define(DATA_RADIUS, 5F);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> pKey) {
        if (DATA_RADIUS.equals(pKey)) {
            this.refreshDimensions();
            if (getRadius() < .1f)
                this.discard();
        }

        super.onSyncedDataUpdated(pKey);
    }

    public void setRadius(float pRadius) {
        if (!this.level().isClientSide()) {
            this.getEntityData().set(DATA_RADIUS, Math.min(pRadius, 48));
        }
    }

    public float getRadius() {
        return this.getEntityData().get(DATA_RADIUS);
    }

    protected void addAdditionalSaveData(ValueOutput pCompound) {
        pCompound.putFloat("Radius", this.getRadius());
        pCompound.putInt("Age", this.tickCount);
        pCompound.putFloat("Damage", this.getDamage());
        pCompound.putInt("Duration", this.duration);

        super.addAdditionalSaveData(pCompound);
    }

    protected void readAdditionalSaveData(ValueInput pCompound) {
        this.tickCount = pCompound.getIntOr("Age", 0);
        this.damage = pCompound.getFloatOr("Damage", 0f);
        this.duration = pCompound.getIntOr("Duration", 0);
        if (pCompound.getIntOr("Radius", 0) > 0)
            this.setRadius(pCompound.getFloatOr("Radius", 0f));

        super.readAdditionalSaveData(pCompound);

    }

    protected boolean updateInWaterStateAndDoFluidPushing() {
        // the fluid scan reads every block in the hitbox each tick; cut for performance (we aren't pushed by fluids anyways)
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        this.xo = getX();
        this.yo = getY();
        this.zo = getZ();
        setPos(position().add(getDeltaMovement()));
        int update = Math.max((int) (getRadius() / 2), 2);
        // only query entities at low rate, especially with large hitboxes, and reuse a cached result instead
        if (tickCount % update == 0) {
            updateTrackingEntities();
        }
        var bb = this.getBoundingBox();
        float radius = (float) (bb.getXsize());
        boolean hitTick = this.tickCount % 10 == 0;
        Vec3 center = bb.getCenter();
        handleGravity(center, radius, hitTick);
        handleSpellGriefing(radius, center);
        handleClientEffects(center);
    }

    private void handleGravity(Vec3 center, float radius, boolean hitTick) {
        for (Entity entity : trackingEntities) {
            if (entity != getOwner() && !DamageSources.isFriendlyFireBetween(getOwner(), entity) && !entity.isSpectator() && !(entity instanceof BlackHole)) {
                float distance = (float) center.distanceTo(entity.position());
                if (distance > radius) {
                    continue;
                }
                float f = 1 - distance / radius;
                float scale = f * f * f * f * .25f;
                float resistance = Utils.clampedKnockbackResistanceFactor(entity, .3f, 1f);
                float bossResistance = entity.typeHolder().is(Tags.EntityTypes.BOSSES) ? 0.5f : 1f;
                Vec3 diff = center.subtract(entity.position()).scale(scale * resistance * bossResistance);
                entity.push(diff.x, diff.y, diff.z);
                double dmgRadius = Math.min(2.0, radius / 5.0);
                if (damage > 0 && hitTick && distance < dmgRadius * dmgRadius && canHitEntity(entity)) {
                    DamageSources.applyDamage(entity, damage, SpellRegistry.BLACK_HOLE_SPELL.get().getDamageSource(this, getOwner()));
                }
                entity.fallDistance = 0;
            }
        }
    }

    private void handleSpellGriefing(float radius, Vec3 center) {
        if (!level.isClientSide() && ServerConfigs.SPELL_GREIFING.get()) {
            int tries = 0;
            BlockHitResult blockHit;
            do {
                Vec3 dir = Utils.getRandomVec3(1).normalize();
                Vec3 pick = dir.scale(radius * 1.25);
                blockHit = Utils.raycastForBlock(level, center, center.add(pick), ClipContext.Fluid.NONE);
                if (blockHit.getType() != HitResult.Type.MISS) {
                    var blockpos = blockHit.getBlockPos();
                    if (level.getBlockEntity(blockpos) == null) {
                        BlockState state = level.getBlockState(blockpos);
                        level.setBlockAndUpdate(blockpos, Blocks.AIR.defaultBlockState());
                        Vec3 spawn = Vec3.atCenterOf(blockpos).subtract(dir.scale(1.5));
                        FallingBlockEntity fallingBlockEntity = new FallingBlockEntity(level, spawn.x, spawn.y, spawn.z, state);
                        fallingBlockEntity.setDeltaMovement(dir.scale(-.1));
                        level.addFreshEntity(fallingBlockEntity);
                    }
                }

            } while (blockHit.getType() == HitResult.Type.MISS && tries++ < 3);
        }
    }

    private void handleClientEffects(Vec3 center) {
        if (!level().isClientSide()) {
            if (tickCount > duration) {
                this.discard();
                this.playSound(SoundRegistry.BLACK_HOLE_CAST.get(), getRadius() / 2f, 1);
                MagicManager.spawnParticles(level(), ParticleHelper.UNSTABLE_ENDER, getX(), getY() + getRadius(), getZ(), 200, 1, 1, 1, 1, true);
                for (Entity entity : trackingEntities) {
                    if (entity.distanceToSqr(center) < 9) {
                        entity.setDeltaMovement(entity.getDeltaMovement().add(entity.position().subtract(center).normalize().scale(0.5f)));
                        entity.syncVelocity = true;
                    }
                }
            } else if ((tickCount - 1) % loopSoundDurationInTicks == 0 && (duration < loopSoundDurationInTicks || tickCount + loopSoundDurationInTicks < duration)) {
                this.playSound(SoundRegistry.BLACK_HOLE_LOOP.get(), getRadius() / 3f, .9f + Utils.random.nextFloat() * .2f);
            }
        }
    }

    private void updateTrackingEntities() {
        trackingEntities = level().getEntities(this, this.getBoundingBox().inflate(1));
    }

    private static final int loopSoundDurationInTicks = 40;

    public boolean displayFireAnimation() {
        return false;
    }
}
