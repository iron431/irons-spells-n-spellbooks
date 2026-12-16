package io.redspace.ironsspellbooks.spells.nature;

import com.mojang.math.Axis;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.SpellAnimations;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.skillcasting.animation.AnimationHolder;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.entity.spells.poison_arrow.PoisonArrow;
import io.redspace.ironsspellbooks.entity.spells.poison_arrow.PoisonArrowRenderer;
import io.redspace.ironsspellbooks.registries.SoundRegistry;
import io.redspace.skillcasting.client.render.LevelRenderable;
import io.redspace.skillcasting.data.CastContext;
import io.redspace.skillcasting.data.PlayableSound;
import io.redspace.skillcasting.data.cast.CastType;
import io.redspace.skillcasting.data.cast.PositionAnchor;
import io.redspace.skillcasting.registry.SkillcastingComponentTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.HumanoidArm;

import java.util.List;
import java.util.Optional;

public class PoisonArrowSpell extends AbstractSpell {

    private static final float PROJECTILE_BASE_SPEED = 2.5f;

    private final DefaultConfig defaultConfig = new DefaultConfig()
            .setMinRarity(SpellRarity.COMMON)
            .setSchoolResource(SchoolRegistry.NATURE_RESOURCE)
            .setMaxLevel(10)
            .setCooldownSeconds(15)
            .build();

    public PoisonArrowSpell() {
        this.manaCostPerLevel = 5;
        this.baseSpellPower = 5;
        this.spellPowerPerLevel = 1;
        this.castTime = 20;
        this.baseManaCost = 40;
    }

    @Override
    public List<MutableComponent> getUniqueInfo(CastContext castContext) {
        return List.of(
                Component.translatable("ui.irons_spellbooks.damage",
                        Utils.stringTruncation(castContext.getOrDefault(SkillcastingComponentTypes.DAMAGE, 0f), 1)),
                Component.translatable("ui.irons_spellbooks.aoe_damage",
                        Utils.stringTruncation(castContext.getOrDefault(SkillcastingComponentTypes.DOT_DAMAGE, 0f), 1)));
    }

    @Override
    public CastType getCastType() {
        return CastType.LONG;
    }

    @Override
    public DefaultConfig getDefaultConfig() {
        return defaultConfig;
    }

    @Override
    public Optional<PlayableSound> provideCastStartSound(CastContext castContext) {
        return PlayableSound.standard(SoundRegistry.POISON_ARROW_CHARGE).toOpt();
    }

    @Override
    public Optional<PlayableSound> provideOnCastSound(CastContext castContext) {
        return PlayableSound.standard(SoundRegistry.POISON_ARROW_CAST).toOpt();
    }

    @Override
    public void buildContextComponents(CastContext castContext) {
        super.buildContextComponents(castContext);
        float power = getSpellPower(castContext);
        castContext.set(SkillcastingComponentTypes.DAMAGE, power);
        castContext.set(SkillcastingComponentTypes.DOT_DAMAGE, power * 0.185f);
        castContext.set(SkillcastingComponentTypes.PROJECTILE_SPEED, PROJECTILE_BASE_SPEED);
        castContext.set(SkillcastingComponentTypes.EFFECT_DURATION_TICKS, 200);
    }

    @Override
    public void onCast(ServerLevel level, CastContext castContext) {
        PoisonArrow magicArrow = new PoisonArrow(level, castContext.entityOwner());
        magicArrow.setPos(castContext.position(PositionAnchor.CASTING_POSITION)
                .add(castContext.direction())
                .add(0, magicArrow.getBoundingBox().getYsize() * -0.5f, 0));
        magicArrow.shootFromContext(magicArrow, castContext);
        level.addFreshEntity(magicArrow);
    }

    @Override
    public Optional<LevelRenderable> createLevelRenderable(CastContext castContext) {
        return Optional.of(LevelRenderable.atHand((poseStack, buf, packedLight, partialTick, activeCast) -> PoisonArrowRenderer.renderModel(poseStack, buf, packedLight))
                .handTransform((poseStack, arm) -> {
                    int side = arm == HumanoidArm.LEFT ? -1 : 1;
                    poseStack.translate(side / 32f, 1, 0);
                    poseStack.mulPose(Axis.YP.rotationDegrees(180));
                    poseStack.mulPose(Axis.XP.rotationDegrees(90));
                })
                .rotateWithCast()
                .worldTransform(poseStack -> {
                    poseStack.mulPose(Axis.YP.rotationDegrees(180));
                    poseStack.translate(0, 0, -1);
                })
                .growIn());
    }

    @Override
    public AnimationHolder provideCastStartAnimation(CastContext castContext) {
        return SpellAnimations.BOW_CHARGE_ANIMATION;
    }

    @Override
    public AnimationHolder provideCastFinishAnimation(CastContext castContext) {
        return AnimationHolder.stop();
    }
}
