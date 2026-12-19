package io.redspace.ironsspellbooks.spells.blood;

import io.redspace.ironsspellbooks.config.spell_config.DefaultConfig;
import io.redspace.ironsspellbooks.registries.SchoolRegistry;
import io.redspace.ironsspellbooks.spells.AbstractSpell;
import io.redspace.ironsspellbooks.spells.SpellRarity;
import io.redspace.skillcasting.animation.AnimationHolder;
import io.redspace.ironsspellbooks.util.Utils;
import io.redspace.ironsspellbooks.registries.MobEffectRegistry;
import io.redspace.ironsspellbooks.registries.SoundRegistry;
import io.redspace.ironsspellbooks.spells.ender.TeleportSpell;
import io.redspace.skillcasting.data.cast.PositionAnchor;
import io.redspace.skillcasting.data.CastContext;
import io.redspace.skillcasting.data.cast.CasterRef;
import io.redspace.skillcasting.data.cast.CastType;
import io.redspace.skillcasting.data.PlayableSound;
import io.redspace.skillcasting.registry.SkillcastingComponentTypes;
import io.redspace.skillcasting.util.RaycastBuilder;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;

public class BloodStepSpell extends AbstractSpell {

    private final DefaultConfig defaultConfig = new DefaultConfig()
            .setMinRarity(SpellRarity.UNCOMMON)
            .setSchoolResource(SchoolRegistry.BLOOD_RESOURCE)
            .setMaxLevel(5)
            .setCooldownSeconds(12)
            .build();

    public BloodStepSpell() {
        this.baseSpellPower = 8;
        this.spellPowerPerLevel = 1;
        this.baseManaCost = 30;
        this.manaCostPerLevel = 10;
        this.castTime = 0;
    }

    @Override
    public List<MutableComponent> getUniqueInfo(CastContext castContext) {
        return List.of(Component.translatable("ui.irons_spellbooks.distance",
                Utils.stringTruncation(castContext.getOrDefault(SkillcastingComponentTypes.TELEPORT_RANGE, 0f), 1)));
    }

    @Override
    public CastType getCastType() {
        return CastType.INSTANT;
    }

    @Override
    public DefaultConfig getDefaultConfig() {
        return defaultConfig;
    }

    @Override
    public Optional<PlayableSound> provideOnCastSound(CastContext castContext) {
        return PlayableSound.standard(SoundRegistry.BLOOD_STEP).toOpt();
    }

    @Override
    public AnimationHolder provideCastFinishAnimation(CastContext castContext) {
        return AnimationHolder.stop();
    }

    @Override
    public void buildContextComponents(CastContext castContext) {
        super.buildContextComponents(castContext);
        castContext.set(SkillcastingComponentTypes.TELEPORT_RANGE,
                (float) (Utils.softCapFormula(getSpellPowerMultiplier(castContext))
                        * (baseSpellPower + spellPowerPerLevel * (castContext.getSkillLevel() - 1))
                        * getConfigPowerMultiplier()));
        castContext.set(SkillcastingComponentTypes.EFFECT_DURATION_TICKS, 100);
    }

    @Override
    public void onClientCastStart(CastContext castContext) {
        super.onClientCastStart(castContext);
        CasterRef caster = castContext.caster();
        Vec3 forward = castContext.direction().normalize();
        var level = caster.level();
        var origin = castContext.position(PositionAnchor.ORIGIN);
        for (int i = 0; i < 35; i++) {
            Vec3 motion = forward.scale(level.random.nextDouble() * 0.25);
            level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                    origin.x + (level.random.nextFloat() - 0.5f) * 0.4f,
                    origin.y + level.random.nextFloat(),
                    origin.z + (level.random.nextFloat() - 0.5f) * 0.4f,
                    motion.x, motion.y, motion.z);
        }
    }

    @Override
    public void onCast(ServerLevel level, CastContext castContext) {
        if (!(castContext.entityOwner() instanceof LivingEntity entity)) {
            return;
        }
        Vec3 dest = castContext.getOrNull(SkillcastingComponentTypes.TARGET_POSITION);
        float range = castContext.getOrDefault(SkillcastingComponentTypes.TELEPORT_RANGE, 12f);

        if (dest == null) {
            HitResult hitResult = RaycastBuilder.fromCast(castContext, PositionAnchor.CASTING_POSITION, castContext.getOrDefault(SkillcastingComponentTypes.TELEPORT_RANGE, 0f))
                    .checkForBlocks(true)
                    .build();
            if (entity.isPassenger()) {
                entity.stopRiding();
            }
            if (hitResult.getType() == HitResult.Type.ENTITY && ((EntityHitResult) hitResult).getEntity() instanceof LivingEntity target) {
                for (int i = 0; i < 8; i++) {
                    dest = target.position().subtract(new Vec3(0, 0, 1.5).yRot(-(target.getYRot() + i * 45) * Mth.DEG_TO_RAD));
                    if (level.getBlockState(BlockPos.containing(dest).above()).isAir()) {
                        break;
                    }
                }
                Utils.handleSpellTeleport(this, entity, dest.add(0, 1, 0));
                entity.lookAt(EntityAnchorArgument.Anchor.EYES, target.getEyePosition().subtract(0, 0.15, 0));
            } else {
                dest = TeleportSpell.findTeleportLocation(level, entity, castContext.position(PositionAnchor.CASTING_POSITION), castContext.direction(), range);
                Utils.handleSpellTeleport(this, entity, dest);
            }
        } else {
            if (entity.isPassenger()) {
                entity.stopRiding();
            }
            Utils.handleSpellTeleport(this, entity, dest);
        }

        entity.resetFallDistance();
        Vec3 soundPos = dest;
        this.provideOnCastSound(castContext).ifPresent(sound -> level.playSound(null, soundPos.x, soundPos.y, soundPos.z,
                sound.soundEventHolder().value(), SoundSource.NEUTRAL, 1f, 1f));

        entity.setInvisible(true);
        entity.addEffect(new MobEffectInstance(
                MobEffectRegistry.TRUE_INVISIBILITY,
                castContext.getOrDefault(SkillcastingComponentTypes.EFFECT_DURATION_TICKS, 100),
                0,
                false,
                false,
                true));
    }

    @Override
    public void setupAIContext(CastContext castContext, Mob mob) {
        super.setupAIContext(castContext, mob);
        TeleportSpell.findMobTeleportDestination(castContext, mob).ifPresent(vec3 -> castContext.set(SkillcastingComponentTypes.TARGET_POSITION, vec3));
    }
}
