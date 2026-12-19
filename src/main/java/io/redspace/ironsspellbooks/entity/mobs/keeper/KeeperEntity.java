package io.redspace.ironsspellbooks.entity.mobs.keeper;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.entity.mobs.IAnimatedAttacker;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;
import io.redspace.ironsspellbooks.entity.mobs.goals.melee.AttackAnimationData;
import io.redspace.ironsspellbooks.entity.mobs.wizards.fire_boss.NotIdioticNavigation;
import io.redspace.ironsspellbooks.entity.mobs.wizards.fire_boss.FireBossEntity;
import io.redspace.ironsspellbooks.registries.EntityRegistry;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import io.redspace.ironsspellbooks.registries.ParticleRegistry;
import io.redspace.ironsspellbooks.registries.SoundRegistry;
import io.redspace.ironsspellbooks.util.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.IEntityWithComplexSpawn;
import com.geckolib.animation.*;
import com.geckolib.animation.state.AnimationTest;
import com.geckolib.animation.object.PlayState;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.state.AnimationTest;

import java.util.EnumSet;
import javax.annotation.Nullable;

public class KeeperEntity extends AbstractSpellCastingMob implements Enemy, IAnimatedAttacker, IEntityWithComplexSpawn {
    private static final EntityDataAccessor<Boolean> DATA_IS_SUMMONED = SynchedEntityData.defineId(KeeperEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_IS_RESTORED = SynchedEntityData.defineId(KeeperEntity.class, EntityDataSerializers.BOOLEAN);

    @Override
    public void writeSpawnData(RegistryFriendlyByteBuf buffer) {
        buffer.writeInt(this.riseAnimTick);
    }

    @Override
    public void readSpawnData(RegistryFriendlyByteBuf additionalData) {
        this.riseAnimTick = additionalData.readInt();
        if (riseAnimTick > 0) {
            animationToPlay = RawAnimation.begin().thenPlay("keeper_kneeling_rise");
        }
        float y = this.getYRot();
        this.yBodyRot = y;
        this.yBodyRotO = y;
        this.yHeadRot = y;
        this.yHeadRotO = y;
        this.yRotO = y;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder pBuilder) {
        super.defineSynchedData(pBuilder);
        pBuilder.define(DATA_IS_SUMMONED, false);
        pBuilder.define(DATA_IS_RESTORED, false);
    }

    public enum AttackType {
        //data measured from blockbench
        Double_Slash(43, "sword_double_slash", 13, 29),
        //Triple_Slash(41, "sword_triple_slash", 11, 21, 35),
        //Slash_Stab(38, "sword_slash_stab", 13, 33),
        Single_Upward(26, "sword_single_upward", 13),
        Single_Horizontal(28, "sword_single_horizontal", 12),
        Single_Horizontal_Fast(24, "sword_single_horizontal_fast", 12),
        Single_Stab(21, "sword_stab", 11),
        Lunge(76, "sword_lunge", 56, 57, 58, 59, 60, 61, 62, 63, 64);

        AttackType(int lengthInTicks, String animationId, int... attackTimestamps) {
            this.data = new AttackAnimationData(lengthInTicks, animationId, attackTimestamps);
        }

        public final AttackAnimationData data;

    }

    public static final int RISE_ANIM_TIME = 25;
    public int riseAnimTick;
    public int destroyBlockDelay;

    public void triggerRise() {
        this.riseAnimTick = RISE_ANIM_TIME;
    }

    public KeeperEntity(EntityType<? extends AbstractSpellCastingMob> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        xpReward = 25;
        this.lookControl = createLookControl();
        this.moveControl = createMoveControl();

    }

    public boolean isSummoned() {
        return entityData.get(DATA_IS_SUMMONED);
    }

    public void setIsSummoned() {
        entityData.set(DATA_IS_SUMMONED, true);
    }

    public boolean isRestored() {
        return entityData.get(DATA_IS_RESTORED);
    }

    public void setIsRestored() {
        entityData.set(DATA_IS_RESTORED, true);
    }

    @Override
    protected boolean shouldDropLoot(ServerLevel serverLevel) {
        return super.shouldDropLoot(serverLevel) && !isSummoned();
    }

    @Override
    public boolean shouldDropExperience() {
        return super.shouldDropExperience() && !isSummoned();
    }

    @Override
    public void tick() {
        super.tick();
        if (!level.isClientSide() && isSummoned() && tickCount % 10 == 0) {
            LivingEntity target = getTarget();
            if (target != null && !isWithinTyrosRange(target)) {
                setTarget(null);
            }
        }
        if (riseAnimTick > 0) {
            riseAnimTick--;
            if (!level.isClientSide()) {
                Vec3 vec3 = this.getBoundingBox().getCenter();
                MagicManager.spawnParticles(level, ParticleRegistry.EMBEROUS_ASH_PARTICLE.get(), vec3.x, vec3.y, vec3.z, 5, 0.2, 0.2, 0.2, 0.05, false);
            }
        }
    }

    public boolean isRising() {
        return riseAnimTick > 0;
    }

    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || isRising();
    }

    public KeeperEntity(Level pLevel) {
        this(EntityRegistry.KEEPER.get(), pLevel);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(4, new KeeperAnimatedWarlockAttackGoal(this, 1f, 10, 30));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 1.0D) {
            @Override
            public boolean canUse() {
                return !KeeperEntity.this.isSummoned() && super.canUse();
            }
        });
        this.goalSelector.addGoal(5, new FollowTyrosGoal());
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this) {
            @Override
            public boolean canUse() {
                LivingEntity attacker = KeeperEntity.this.getLastHurtByMob();
                return super.canUse() && (attacker == null || isWithinTyrosRange(attacker));
            }
        });
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true,
                (entity, serverLevel) -> isWithinTyrosRange(entity)));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Mob.class, true,
                (entity, serverLevel) -> !entity.getType().builtInRegistryHolder().is(ModTags.INFERNAL_ALLIES)
                        && !(isSummoned() && entity instanceof FireBossEntity)
                        && isWithinTyrosRange(entity)));
    }

    private FireBossEntity findSummonLeader() {
        if (!isSummoned() || level.isClientSide()) {
            return null;
        }

        FireBossEntity nearest = null;
        double nearestDistance = 64.0D * 64.0D;
        for (FireBossEntity candidate : level.getEntitiesOfClass(FireBossEntity.class, getBoundingBox().inflate(64.0D))) {
            if (!candidate.isAlive()) {
                continue;
            }
            double distance = distanceToSqr(candidate);
            if (distance < nearestDistance) {
                nearestDistance = distance;
                nearest = candidate;
            }
        }
        return nearest;
    }

    private boolean isWithinTyrosRange(LivingEntity target) {
        if (!isSummoned()) {
            return true;
        }
        FireBossEntity leader = findSummonLeader();
        return leader != null && target.distanceToSqr(leader) <= 12.0D * 12.0D;
    }

    private final class FollowTyrosGoal extends Goal {
        @Nullable
        private FireBossEntity leader;
        private int pathRecalculationDelay;

        private FollowTyrosGoal() {
            setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (!isSummoned() || getTarget() != null) {
                return false;
            }
            leader = findSummonLeader();
            return leader != null && distanceToSqr(leader) > 6.0D * 6.0D;
        }

        @Override
        public boolean canContinueToUse() {
            return isSummoned()
                    && getTarget() == null
                    && leader != null
                    && leader.isAlive()
                    && distanceToSqr(leader) > 3.0D * 3.0D;
        }

        @Override
        public void start() {
            pathRecalculationDelay = 0;
        }

        @Override
        public void tick() {
            if (leader == null) {
                return;
            }
            getLookControl().setLookAt(leader, 30.0F, 30.0F);
            if (pathRecalculationDelay-- <= 0) {
                pathRecalculationDelay = 10;
                getNavigation().moveTo(leader, 1.15D);
            }
        }

        @Override
        public void stop() {
            leader = null;
            getNavigation().stop();
        }
    }
    @Override
    protected BodyRotationControl createBodyControl() {
        return new BodyRotationControl(this);
    }

    protected LookControl createLookControl() {
        return new LookControl(this) {
            //This allows us to more rapidly turn towards our target. Helps to make sure his targets are aligned with his swing animations
            @Override
            public float rotateTowards(float pFrom, float pTo, float pMaxDelta) {
                return super.rotateTowards(pFrom, pTo, pMaxDelta * 2.5f);
            }
        };
    }

    protected MoveControl createMoveControl() {
        return new MoveControl(this) {
            //This fixes a bug where a mob tries to path into the block it's already standing, and spins around trying to look "forward"
            //We nullify our rotation calculation if we are close to block we are trying to get to
            @Override
            protected float rotlerp(float pSourceAngle, float pTargetAngle, float pMaximumChange) {
                double d0 = this.wantedX - this.mob.getX();
                double d1 = this.wantedZ - this.mob.getZ();
                if (d0 * d0 + d1 * d1 < .5f) {
                    return pSourceAngle;
                } else {
                    return super.rotlerp(pSourceAngle, pTargetAngle, pMaximumChange * .25f);
                }
            }
        };
    }

    protected SoundEvent getAmbientSound() {
        return SoundRegistry.KEEPER_IDLE.get();
    }

    @Override
    public void playAmbientSound() {
        this.playSound(getAmbientSound(), 1, Mth.randomBetweenInclusive(getRandom(), 5, 10) * .1f);
    }

    protected SoundEvent getHurtSound(DamageSource pDamageSource) {
        return SoundRegistry.KEEPER_HURT.get();
    }

    protected SoundEvent getDeathSound() {
        return SoundRegistry.KEEPER_DEATH.get();
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor pLevel, DifficultyInstance pDifficulty, EntitySpawnReason pReason, @Nullable SpawnGroupData pSpawnData) {
        RandomSource randomsource = Utils.random;
        this.populateDefaultEquipmentSlots(randomsource, pDifficulty);
        return pSpawnData;
    }

    @Override
    protected void populateDefaultEquipmentSlots(RandomSource pRandom, DifficultyInstance pDifficulty) {
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(isRestored() ? ItemRegistry.LEGIONNAIRE_FLAMBERGE : ItemRegistry.KEEPER_FLAMBERGE));
    }

    public static AttributeSupplier.Builder prepareAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.ATTACK_DAMAGE, 10.0)
                .add(Attributes.MAX_HEALTH, 60.0)
                .add(Attributes.FOLLOW_RANGE, 25.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8)
                .add(Attributes.ATTACK_KNOCKBACK, 2.0)
                .add(Attributes.STEP_HEIGHT, 1)
                .add(Attributes.ENTITY_INTERACTION_RANGE, 3.5)
                .add(Attributes.MOVEMENT_SPEED, .19);
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource pSource, float pAmount) {
        if (isSummoned() && (DamageSources.isTyrosSummonAlly(pSource.getEntity(), this)
                || DamageSources.isTyrosSummonAlly(pSource.getDirectEntity(), this))) {
            return false;
        }
        if (pSource.getDirectEntity() instanceof Projectile projectile) {
            pAmount *= .75f;
        }
        if (tickCount < 10 && pSource.is(DamageTypes.IN_WALL)) {
            Utils.doMobBreakSuffocatingBlocks(this);
        }

        return super.hurtServer(serverLevel, pSource, pAmount);
    }

    @Override
    protected void playStepSound(BlockPos pPos, BlockState pState) {
        this.playSound(SoundRegistry.KEEPER_STEP.get(), .25f, 1f);
    }

    @Override
    protected float nextStep() {
        return moveDist + .8f;
    }

    @Override
    public boolean isInvulnerableTo(ServerLevel serverLevel, DamageSource pSource) {
        return super.isInvulnerableTo(serverLevel, pSource) || pSource.is(DamageTypeTags.IS_FALL);
    }

    private final AnimationController<KeeperEntity> meleeController = new AnimationController<>("keeper_animations", 0, this::predicate);
    RawAnimation animationToPlay = null;

    @Override
    public void playAnimation(String animationId) {
        try {
            var attackType = AttackType.valueOf(animationId);
            animationToPlay = RawAnimation.begin().thenPlay(attackType.data.animationId);
        } catch (Exception ignored) {
            IronsSpellbooks.LOGGER.error("Entity {} Failed to play animation: {}", this, animationId);
        }
    }

    private PlayState predicate(AnimationTest<KeeperEntity> animationEvent) {
        var controller = animationEvent.controller();

        if (this.animationToPlay != null) {
            controller.reset();
            controller.setAnimation(animationToPlay);
            animationToPlay = null;
        }
        return PlayState.CONTINUE;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
        controllerRegistrar.add(meleeController);
        super.registerControllers(controllerRegistrar);
    }



    @Override
    public boolean isAnimating() {
        return !io.redspace.ironsspellbooks.util.GeckoCompat.isStopped(meleeController) || super.isAnimating();
    }

    @Override
    protected PathNavigation createNavigation(Level pLevel) {
        return new NotIdioticNavigation(this, pLevel);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        if (isSummoned()) {
            output.putBoolean("summoned", true);
        }
        if (isRestored()) {
            output.putBoolean("restored", true);
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        if (input.getBooleanOr("summoned", false)) {
            setIsSummoned();
        }
        if (input.getBooleanOr("restored", false)) {
            setIsRestored();
        }
    }


}
