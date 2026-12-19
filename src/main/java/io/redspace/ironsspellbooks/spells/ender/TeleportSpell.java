package io.redspace.ironsspellbooks.spells.ender;

import io.redspace.ironsspellbooks.config.spell_config.DefaultConfig;
import io.redspace.ironsspellbooks.registries.SchoolRegistry;
import io.redspace.ironsspellbooks.spells.AbstractSpell;
import io.redspace.ironsspellbooks.spells.SpellRarity;
import io.redspace.skillcasting.animation.AnimationHolder;
import io.redspace.ironsspellbooks.util.Utils;
import io.redspace.ironsspellbooks.network.particles.TeleportParticlesPacket;
import io.redspace.skillcasting.data.CastContext;
import io.redspace.skillcasting.data.cast.CastType;
import io.redspace.skillcasting.data.PlayableSound;
import io.redspace.skillcasting.registry.SkillcastingComponentTypes;
import io.redspace.skillcasting.util.SkillcastingUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import io.redspace.skillcasting.data.cast.PositionAnchor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

import java.util.List;
import java.util.Optional;

public class TeleportSpell extends AbstractSpell {

    private final DefaultConfig defaultConfig = new DefaultConfig()
            .setMinRarity(SpellRarity.UNCOMMON)
            .setSchoolResource(SchoolRegistry.ENDER_RESOURCE)
            .setMaxLevel(5)
            .setCooldownSeconds(6)
            .build();

    public TeleportSpell() {
        this.baseSpellPower = 8;
        this.spellPowerPerLevel = 2;
        this.baseManaCost = 20;
        this.manaCostPerLevel = 5;
        this.castTime = 0;
    }

    @Override
    public DefaultConfig getDefaultConfig() {
        return defaultConfig;
    }

    @Override
    public CastType getCastType() {
        return CastType.INSTANT;
    }

    @Override
    public List<MutableComponent> getUniqueInfo(CastContext castContext) {
        return List.of(Component.translatable("ui.irons_spellbooks.distance",
                Utils.stringTruncation(castContext.getOrDefault(SkillcastingComponentTypes.TELEPORT_RANGE, 0f), 1)));
    }

    @Override
    public Optional<PlayableSound> provideOnCastSound(CastContext castContext) {
        return PlayableSound.of(SoundEvents.ENDERMAN_TELEPORT, 2f, 1f, 1f).toOpt();
    }

    @Override
    public void buildContextComponents(CastContext castContext) {
        super.buildContextComponents(castContext);
        castContext.set(SkillcastingComponentTypes.TELEPORT_RANGE, provideDistance(castContext));
    }

    @Override
    public void onCast(ServerLevel level, CastContext castContext) {
        if (!(castContext.entityOwner() instanceof LivingEntity entity)) {
            return;
        }
        Vec3 dest = castContext.getOrNull(SkillcastingComponentTypes.TARGET_POSITION);
        if (dest == null) {
            dest = findTeleportLocation(level, entity, castContext.position(PositionAnchor.CASTING_POSITION), castContext.direction(), castContext.getOrDefault(SkillcastingComponentTypes.TELEPORT_RANGE, 0f));
        }
        final Vec3 teleportDest = dest;

        castContext.caster().distributeToClients(new TeleportParticlesPacket(entity.position(), teleportDest));

        if (entity.isPassenger()) {
            entity.stopRiding();
        }
        Utils.handleSpellTeleport(this, entity, teleportDest);
        entity.resetFallDistance();

        this.provideOnCastSound(castContext).ifPresent(sound -> level.playSound(null, teleportDest.x, teleportDest.y, teleportDest.z,
                sound.soundEventHolder().value(), SoundSource.NEUTRAL, sound.volume(), sound.samplePitch(level.getRandom())));
    }

    public static Vec3 findTeleportLocation(Level level, LivingEntity entity, Vec3 start, Vec3 direction, float maxDistance) {
        var blockHitResult = Utils.raycastForBlock(level, start, start.add(direction.normalize().scale(maxDistance)), ClipContext.Fluid.NONE);
        return solveTeleportDestination(level, entity, direction, blockHitResult.getBlockPos(), blockHitResult.getLocation());
    }

    public static Vec3 solveTeleportDestination(Level level, LivingEntity entity, Vec3 direction, BlockPos blockPos, Vec3 vec3) {
        BlockPos pos = blockPos;
        Vec3 bbOffset = direction.normalize().multiply(entity.getBbWidth() * 0.75f, 0, entity.getBbWidth() * 0.75f);
        Vec3 bbImpact = vec3.subtract(bbOffset);

        double ledgeY = level.clip(new ClipContext(Vec3.atBottomCenterOf(pos).add(0, 3, 0), Vec3.atBottomCenterOf(pos),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty())).getLocation().y;
        BlockPos above = BlockPos.containing(pos.getX(), ledgeY, pos.getZ()).above();
        boolean isOpen = level.getBlockState(above).getCollisionShape(level, above).isEmpty();
        boolean los = level.clip(new ClipContext(bbImpact, bbImpact.add(0, ledgeY - pos.getY(), 0),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity)).getType() == HitResult.Type.MISS;

        if (isOpen && los && Math.abs(ledgeY - pos.getY()) <= 3) {
            return new Vec3(pos.getX() + 0.5, ledgeY + 0.001, pos.getZ() + 0.5);
        }
        return level.clip(new ClipContext(bbImpact, bbImpact.add(0, -entity.getBbHeight(), 0),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity)).getLocation().add(0, 0.001, 0);
    }

    public static void particleCloud(Level level, Vec3 pos) {
        if (level.isClientSide) {
            double width = 0.5;
            float height = 1;
            for (int i = 0; i < 55; i++) {
                double x = pos.x + Utils.random.nextDouble() * width * 2 - width;
                double y = pos.y + height + Utils.random.nextDouble() * height * 1.2 * 2 - height * 1.2;
                double z = pos.z + Utils.random.nextDouble() * width * 2 - width;
                double dx = Utils.random.nextDouble() * 0.1 * (Utils.random.nextBoolean() ? 1 : -1);
                double dy = Utils.random.nextDouble() * 0.1 * (Utils.random.nextBoolean() ? 1 : -1);
                double dz = Utils.random.nextDouble() * 0.1 * (Utils.random.nextBoolean() ? 1 : -1);
                level.addParticle(ParticleTypes.PORTAL, true, x, y, z, dx, dy, dz);
            }
        }
    }

    private float provideDistance(CastContext castContext) {
        return (float) (Utils.softCapFormula(getSpellPowerMultiplier(castContext))
                * (baseSpellPower + spellPowerPerLevel * (castContext.getSkillLevel() - 1))
                * getConfigPowerMultiplier());
    }

    @Override
    public AnimationHolder provideCastFinishAnimation(CastContext castContext) {
        return AnimationHolder.stop();
    }

    @Override
    public void setupAIContext(CastContext castContext, Mob mob) {
        super.setupAIContext(castContext, mob);
        findMobTeleportDestination(castContext, mob).ifPresent(vec3 -> castContext.set(SkillcastingComponentTypes.TARGET_POSITION, vec3));
    }

    public static Optional<Vec3> findMobTeleportDestination(CastContext castContext, Mob mob) {
        if (mob.getTarget() != null && !castContext.has(SkillcastingComponentTypes.TARGET_POSITION)) {
            var target = mob.getTarget();
            var level = castContext.level();
            float range = castContext.getOrDefault(SkillcastingComponentTypes.TELEPORT_RANGE, 8f);
            Vec3 mobCenter = mob.getBoundingBox().getCenter();
            Vec3 targetCenter = target.getBoundingBox().getCenter();
            Vec3 wantedDirection;
            if (!SkillcastingUtils.hasLineOfSight(castContext.level(), mobCenter, targetCenter, true)) {
                // teleport to regain line of sight
                wantedDirection = targetCenter.subtract(mobCenter).normalize();
            } else {
                // teleport behind target
                wantedDirection = target.getForward().scale(-1);
            }
            int attempts = 24;
            for (int i = 0; i < attempts; i++) {
                float f = (i + 1f) / attempts;
                float randomness = Mth.lerp(f, 0.25f, 2f);
                Vec3 randomDirection = wantedDirection.add(Utils.getRandomVec3(randomness)).normalize();
                HitResult hitResult = Utils.raycastForBlock(level, targetCenter, targetCenter.add(randomDirection.scale(range * (1 + f))), ClipContext.Fluid.ANY);
                Vec3 destination = hitResult.getLocation();
                if (hitResult.getType() != HitResult.Type.MISS) {
                    destination = destination.subtract(randomDirection.scale(mob.getBbWidth() * .6f));
                }
                destination = Utils.moveToRelativeGroundLevel(level, destination, 6);
                if (!level.getBlockState(BlockPos.containing(destination).below()).isAir() &&
                        Utils.hasLineOfSight(level, mobCenter, destination.add(0, 1, 0), false) &&
                        destination.distanceToSqr(mobCenter) <= (range + i) * (range + i) &&
                        !level.collidesWithSuffocatingBlock(null, mob.getBoundingBox().move(destination.subtract(mob.position())))
                ) {
                    return Optional.of(destination);
                }
            }
        }
        return Optional.empty();
    }
}
