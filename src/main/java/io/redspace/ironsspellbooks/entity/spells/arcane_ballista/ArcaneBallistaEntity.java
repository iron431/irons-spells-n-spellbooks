package io.redspace.ironsspellbooks.entity.spells.arcane_ballista;

import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.entity.spells.magic_arrow.MagicArrowProjectile;
import io.redspace.ironsspellbooks.registries.EntityRegistry;
import io.redspace.ironsspellbooks.registries.SoundRegistry;
import io.redspace.ironsspellbooks.util.ParticleHelper;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidType;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class ArcaneBallistaEntity extends LivingEntity {
    enum ChargePhase {
        WARNING,
        CHARGING,
        SHOOT
    }

    public static final int CHARGE_DURATION = 120;
    public static final int COOLDOWN_DURATION = 160;
    public static final double DETECTION_RANGE = 32.0;
    public static final float VOLUME = (float) DETECTION_RANGE * 2 / 12f;

    private static final EntityDataAccessor<Integer> DATA_CHARGE_TICKS = SynchedEntityData.defineId(
            ArcaneBallistaEntity.class, EntityDataSerializers.INT
    );

    private int cooldownTicks;

    public ArcaneBallistaEntity(EntityType<? extends ArcaneBallistaEntity> entityType, Level level) {
        super(entityType, level);
        this.setNoGravity(true);
    }

    public ArcaneBallistaEntity(Level level, double x, double y, double z) {
        this(EntityRegistry.ARCANE_BALLISTA.get(), level);
        this.setPos(x, y, z);
    }

    @Override
    protected Entity.MovementEmission getMovementEmission() {
        return Entity.MovementEmission.NONE;
    }

    @Override
    protected void defineSynchedData(@NotNull SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_CHARGE_TICKS, 0);
    }

    @Nullable
    Entity currentTarget;

//    public void setTarget(@NotNull Entity entity) {
//        this.setChargeTicks(0);
//        this.currentTarget = entity;
//        this.playSound(SoundEvents.BEACON_ACTIVATE, (float) DETECTION_RANGE / 16f * 2, 1.5f);
//    }

    @Override
    public void tick() {
        super.tick();
        this.setDeltaMovement(Vec3.ZERO);
        if (level.isClientSide) {
            tickClientEffects();
        } else if (!isDeadOrDying()) {
            handleShootingSequence();
        }
    }

    private void handleShootingSequence() {
        if (cooldownTicks > 0) {
            cooldownTicks--;
            return;
        }

        if (currentTarget == null) {
            setChargeTicks(0);
            if (tickCount % 40 != 0) {
                return;
            }
            Entity entity = findTarget();
            if (entity == null) {
                return;
            }
            // alarm sound
            this.playSound(SoundEvents.TRIDENT_THUNDER.value(), VOLUME, 2);
            this.playSound(SoundEvents.BEACON_DEACTIVATE, VOLUME, 0.5f);
            this.currentTarget = entity;
        }
        int chargeTicks = getChargeTicks() + 1;
        setChargeTicks(chargeTicks);
        ChargePhase phase = chargeTicks < 40 ? ChargePhase.WARNING : chargeTicks > CHARGE_DURATION ? ChargePhase.SHOOT : ChargePhase.CHARGING;
        if (phase == ChargePhase.WARNING) {
            if (chargeTicks % 5 == 0 && !Utils.hasLineOfSight(level, this, currentTarget, false)) {
                this.playSound(SoundEvents.BEACON_DEACTIVATE, VOLUME, 1.5f);
                this.currentTarget = null;
                this.cooldownTicks = 10;
                return;
            }
            Vec3 end = currentTarget.getBoundingBox().getCenter();
            particleTelegraph(0.25, end, 1.25, 0.25, ParticleHelper.ELECTRICITY);
        } else if (phase == ChargePhase.CHARGING) {
            if (chargeTicks % 10 == 0) {
                level.playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, VOLUME, 0.8f + chargeTicks / (float) CHARGE_DURATION * 1f);
            }
            Vec3 end = currentTarget.getBoundingBox().getCenter();
            double scatter = 1 * Math.max(0, 1 - (chargeTicks + 20) / (double) CHARGE_DURATION);
            particleTelegraph(2, end, 1.5, scatter, ParticleHelper.UNSTABLE_ENDER);
        } else {
            fireMagicArrow(currentTarget);
            cooldownTicks = COOLDOWN_DURATION;
            level.playSound(null, getX(), getY(), getZ(), SoundRegistry.MAGIC_ARROW_RELEASE.get(), SoundSource.HOSTILE, VOLUME, 1f);
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, VOLUME, 2f);
            setChargeTicks(0);
            this.currentTarget = null;
        }
    }

    private void particleTelegraph(double density, Vec3 end, double rangeMultiplier, double scatter, ParticleOptions particleType) {
        Vec3 start = position().add(0, getBbHeight() * 0.75, 0);
        end = end.subtract(start).scale(rangeMultiplier).add(start);
        double d = start.distanceTo(end) * density;
        for (int i = 0; i < d; i++) {
            double p = i / d;
            Vec3 vec = start.add(end.subtract(start).scale(p));
            MagicManager.spawnParticles(level, particleType, vec.x, vec.y, vec.z, 1, scatter, scatter, scatter, 0, true);
        }
    }

    private void tickClientEffects() {
        if (getChargeTicks() <= 0) {
            return;
        }
    }

    private @Nullable Entity findTarget() {
        AABB searchBox = getBoundingBox().inflate(DETECTION_RANGE, DETECTION_RANGE, DETECTION_RANGE);
        List<Player> players = level.getEntitiesOfClass(Player.class, searchBox, player -> TargetingConditions.forCombat().test(this, player));
        if (players.isEmpty()) {
            return null;
        }
        players.sort(Comparator.comparingDouble(entity -> entity.distanceToSqr(this)));
        for (Entity e : players) {
            if (Utils.hasLineOfSight(level, this, e, true)) {
                return e;
            }
        }
        return null;
    }

    private void fireMagicArrow(Entity target) {
        Vec3 start = position().add(0, getBbHeight() * 0.75, 0);
        Vec3 direction = target.getBoundingBox().getCenter().subtract(start).normalize();

        MagicArrowProjectile arrow = new MagicArrowProjectile(EntityRegistry.MAGIC_ARROW_PROJECTILE.get(), level);
        arrow.setPos(start);
        arrow.setDeltaMovement(direction.scale(6));
        arrow.setDamage(20f);
        arrow.setOwner(this);
        level.addFreshEntity(arrow);
    }

    public int getChargeTicks() {
        return this.getEntityData().get(DATA_CHARGE_TICKS);
    }

    public void setChargeTicks(int chargeTicks) {
        this.getEntityData().set(DATA_CHARGE_TICKS, Mth.clamp(chargeTicks, 0, CHARGE_DURATION));
    }

    public float getChargeProgress() {
        return getChargeTicks() / (float) CHARGE_DURATION;
    }

    public boolean isCharging() {
        return getChargeTicks() > 0;
    }

    @Override
    protected double getDefaultGravity() {
        return 0;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean canBeCollidedWith() {
        return true;
    }

    @Override
    public boolean canCollideWith(@NotNull Entity entity) {
        return true;
    }

    @Override
    protected void doPush(@NotNull Entity entity) {
    }

    @Override
    public void push(@NotNull Entity entity) {
    }

    @Override
    protected void pushEntities() {
    }

    @Override
    public void knockback(double strength, double x, double z) {
    }

    @Override
    protected boolean isImmobile() {
        return true;
    }

    @Override
    public boolean isPushedByFluid(FluidType type) {
        return false;
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public @NotNull HumanoidArm getMainArm() {
        return HumanoidArm.RIGHT;
    }

    @Override
    public @NotNull Iterable<ItemStack> getArmorSlots() {
        return Collections.singleton(ItemStack.EMPTY);
    }

    @Override
    public @NotNull ItemStack getItemBySlot(@NotNull EquipmentSlot pSlot) {
        return ItemStack.EMPTY;
    }

    @Override
    public void setItemSlot(@NotNull EquipmentSlot pSlot, @NotNull ItemStack pStack) {

    }
}
