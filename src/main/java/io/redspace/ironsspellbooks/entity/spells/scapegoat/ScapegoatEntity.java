package io.redspace.ironsspellbooks.entity.spells.scapegoat;

import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.entity.mobs.AntiMagicSusceptible;
import io.redspace.ironsspellbooks.entity.mobs.wizards.fire_boss.NotIdioticNavigation;
import io.redspace.ironsspellbooks.registries.EntityRegistry;
import io.redspace.ironsspellbooks.registries.ParticleRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import io.redspace.ironsspellbooks.util.NbtCompat;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.state.AnimationTest;
import com.geckolib.animation.object.PlayState;
import com.geckolib.animation.RawAnimation;
import com.geckolib.util.GeckoLibUtil;

import javax.annotation.Nullable;
import java.util.UUID;

public class ScapegoatEntity extends PathfinderMob implements AntiMagicSusceptible, GeoEntity {
    class RunToTargetGoal extends Goal {
        int pathingDelay;

        @Override
        public boolean canUse() {
            return ScapegoatEntity.this.targetPos != null && ScapegoatEntity.this.distanceToSqr(Vec3.atCenterOf(ScapegoatEntity.this.targetPos)) > 1.5 * 1.5;
        }

        @Override
        public void tick() {
            if (ScapegoatEntity.this.targetPos == null) {
                // logically impossible
                return;
            }
            var path = ScapegoatEntity.this.navigation.getPath();
            if (path != null && path.isDone() || (path == null && (pathingDelay-- <= 0 || tickCount < 20))) {
                pathingDelay = 30;
                Vec3 flee = Vec3.atCenterOf(ScapegoatEntity.this.targetPos);
//                Vec3 flee = Optional.ofNullable(DefaultRandomPos.getPosTowards(ScapegoatEntity.this, 16, 7, Vec3.atCenterOf(this.targetPos), 1f)).orElse(Vec3.atCenterOf(this.targetPos));
                ScapegoatEntity.this.getNavigation().moveTo(flee.x, flee.y, flee.z, 1);
            }
        }

        @Override
        public void stop() {
            ScapegoatEntity.this.navigation.stop();
        }
    }

    @Override
    protected @NotNull PathNavigation createNavigation(@NotNull Level level) {
        return new NotIdioticNavigation(this, level);
    }

    @Nullable
    private UUID ownerUUID;
    @Nullable
    private Entity cachedOwner;

    @Nullable
    protected BlockPos targetPos;

    protected int jumpDelay;

    protected int durationRemaining;

    public int getDurationRemaining() {
        return durationRemaining;
    }

    public void setDurationRemaining(int durationRemaining) {
        this.durationRemaining = durationRemaining;
    }

    public ScapegoatEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
    }

    public ScapegoatEntity(Level level) {
        this(EntityRegistry.SCAPEGOAT.get(), level);
    }

    public void setTargetPos(BlockPos targetPos) {
        this.targetPos = targetPos;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new RunToTargetGoal());
    }

    public void setOwner(@Nullable Entity owner) {
        if (owner != null) {
            this.ownerUUID = owner.getUUID();
            this.cachedOwner = owner;
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (jumpDelay > 0) {
            jumpDelay--;
        } else if (jumpDelay == 0) {
            jumpDelay = 20;
            this.playSound(SoundEvents.GOAT_DEATH, 2f, 1f + random.nextFloat() * .2f);
            if (level.isClientSide()) {
                animationToPlay = RawAnimation.begin().thenPlay("scapegoat_run_accent");
            }
        }
        if (tickCount % 5 == 0) {
            poofParticles(1, 1);
        }
        if (durationRemaining > 0) {
            if (--durationRemaining == 0) {
                poofAndDiscard();
            }
        }
    }

    @Nullable
    public Entity getOwner() {
        if (this.cachedOwner != null && !this.cachedOwner.isRemoved()) {
            return this.cachedOwner;
        } else if (this.ownerUUID != null && this.level instanceof ServerLevel serverlevel) {
            this.cachedOwner = serverlevel.getEntity(this.ownerUUID);
            return this.cachedOwner;
        } else {
            return null;
        }
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        if (!DamageSources.isFriendlyFireBetween(source.getEntity(), this.getOwner()) && super.hurtServer(serverLevel, source, amount)) {
            if (!serverLevel.isClientSide()) {
                poofParticles(10, 0.4f);
            }
            return true;
        }
        return false;
    }

    public void poofAndDiscard() {
        if (level instanceof ServerLevel serverLevel) {
            poofParticles(30, 1f);
            discard();
        }
    }

    @Override
    public float getVoicePitch() {
        return 0.5f;
    }

    @Override
    protected @Nullable SoundEvent getDeathSound() {
        return SoundEvents.BREEZE_WIND_CHARGE_BURST.value();
    }

    @Override
    protected void playHurtSound(DamageSource source) {
        this.playSound(SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), 1, 0.75f);
    }

    public void poofParticles(int amount, float strength) {
        if (level.isClientSide()) return;
        Vec3 pos = this.getBoundingBox().getCenter();
        MagicManager.spawnParticles(level, ParticleRegistry.FALLING_SPARKLE_PARTICLE.get(), pos.x, pos.y + 0.5, pos.z, amount, .1, .1, .1, .3 * strength, false);
    }

    @Override
    public void onAntiMagic(MagicData playerMagicData) {
        poofAndDiscard();
    }

    @Override
    public void die(DamageSource damageSource) {
        // preserve event firing with super call, but immediately discard without animation
        super.die(damageSource);
        if (dead) {
            poofAndDiscard();
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        if (this.ownerUUID != null) {
            NbtCompat.putUUID(output, "Owner", this.ownerUUID);
        }
        if (this.targetPos != null) {
            output.store("scapegoat_target", BlockPos.CODEC, this.targetPos);
        }
        if (durationRemaining > 0) {
            output.putInt("duration_remaining", durationRemaining);
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.ownerUUID = NbtCompat.getUUID(input, "Owner");
        this.cachedOwner = null;
        this.targetPos = input.read("scapegoat_target", BlockPos.CODEC).orElse(null);
        this.durationRemaining = input.getIntOr("duration_remaining", 0);
    }

    public static AttributeSupplier.Builder prepareAttributes() {
        return LivingEntity.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, 1)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6)
                .add(Attributes.FOLLOW_RANGE, 32)
                .add(Attributes.ENTITY_INTERACTION_RANGE, 4)
                .add(Attributes.STEP_HEIGHT, 1)
                .add(Attributes.MOVEMENT_SPEED, .35);
    }

    /*
     Geckolib Impl
     */
    RawAnimation animationToPlay = null;

    private PlayState animationPredicate(AnimationTest<ScapegoatEntity> event) {
        var controller = event.controller();
        if (this.animationToPlay != null) {
            controller.reset();
            controller.setAnimation(animationToPlay);
            animationToPlay = null;
        }
        return PlayState.CONTINUE;
    }

    private final RawAnimation ANIMATION = RawAnimation.begin().thenPlay("emerge");

    private final AnimationController controller = new AnimationController<>("controller", this::animationPredicate);

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
        controllerRegistrar.add(controller);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
}
