package io.redspace.ironsspellbooks.entity.spells.arcane_ballista;

import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.entity.spells.magic_arrow.MagicArrowProjectile;
import io.redspace.ironsspellbooks.registries.EntityRegistry;
import io.redspace.ironsspellbooks.registries.SoundRegistry;
import io.redspace.ironsspellbooks.util.ParticleHelper;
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

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class ArcaneBallistaEntity extends LivingEntity {
    public static final int CHARGE_DURATION = 120;
    public static final int COOLDOWN_DURATION = 160;
    public static final double DETECTION_RANGE = 32.0;

    private static final EntityDataAccessor<Integer> DATA_CHARGE_TICKS = SynchedEntityData.defineId(
            ArcaneBallistaEntity.class, EntityDataSerializers.INT
    );

    private int cooldownTicks;

    public ArcaneBallistaEntity(EntityType<? extends ArcaneBallistaEntity> entityType, Level level) {
        super(entityType, level);
        this.blocksBuilding = true;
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

    @org.jetbrains.annotations.Nullable Entity currentTarget;

    public void setTarget(@NotNull Entity entity) {
        this.setChargeTicks(0);
        this.currentTarget = entity;
        this.playSound(SoundEvents.BEACON_ACTIVATE, (float) DETECTION_RANGE / 16f * 2, 1.5f);
    }

    @Override
    public void tick() {
        if (!level.isClientSide) {
            Vec3 anchoredPos = this.position();
            super.tick();
            this.setPos(anchoredPos);
        } else {
            super.tick();
        }
        this.setDeltaMovement(Vec3.ZERO);

        if (level.isClientSide) {
            tickClientEffects();
            return;
        }
        if (isDeadOrDying()) {
            return;
        }

        if (cooldownTicks > 0) {
            cooldownTicks--;
            return;
        }

        findTarget();
        var target = currentTarget;
        if (target == null) {
            setChargeTicks(0);
            return;
        }

        int chargeTicks = getChargeTicks() + 1;
        setChargeTicks(chargeTicks);

        if (chargeTicks % 10 == 0) {
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, (float) DETECTION_RANGE / 16f, 0.8f + chargeTicks / (float) CHARGE_DURATION * 0.4f);
//            Vec3 dir = target.position().subtract(this.position());

        }
        Vec3 start = position().add(0, getBbHeight() * 0.75, 0);
        Vec3 end = target.getBoundingBox().getCenter();
        double d = start.distanceTo(end) * 2;
        double scatter = 1 * Math.max(0, 1 - (chargeTicks + 20) / (double) CHARGE_DURATION);
        for (int i = 0; i < d; i++) {
            double p = i / d;
            Vec3 vec = start.add(end.subtract(start).scale(p));
            MagicManager.spawnParticles(level, ParticleHelper.UNSTABLE_ENDER, vec.x, vec.y, vec.z, 1, scatter, scatter, scatter, 0, true);
        }
        if (chargeTicks >= CHARGE_DURATION) {
            fireMagicArrow(target);
            cooldownTicks = COOLDOWN_DURATION;
            level.playSound(null, getX(), getY(), getZ(), SoundRegistry.MAGIC_ARROW_RELEASE.get(), SoundSource.HOSTILE, 2f, 1f);
            setChargeTicks(0);
            this.currentTarget = null;
        }
    }

    private void tickClientEffects() {
        if (getChargeTicks() <= 0) {
            return;
        }
    }

    private void findTarget() {
        if (currentTarget == null) {
            if (tickCount % 40 != 0) {
                return;
            }
            AABB searchBox = getBoundingBox().inflate(DETECTION_RANGE, DETECTION_RANGE, DETECTION_RANGE);
            List<Player> players = level.getEntitiesOfClass(Player.class, searchBox, player -> TargetingConditions.forCombat().test(this, player));
            if (players.isEmpty()) {
                return;
            }
            players.sort(Comparator.comparingDouble(entity -> entity.distanceToSqr(this)));
            for (Entity e : players) {
                if (Utils.hasLineOfSight(level, this, e, true)) {
                    setTarget(e);
                    return;
                }
            }
        }
    }

    private void fireMagicArrow(Entity target) {
        Vec3 start = position().add(0, getBbHeight() * 0.75, 0);
        Vec3 direction = target.getBoundingBox().getCenter().subtract(start).normalize();

        MagicArrowProjectile arrow = new MagicArrowProjectile(EntityRegistry.MAGIC_ARROW_PROJECTILE.get(), level);
        arrow.setPos(start);
        arrow.shoot(direction);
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
