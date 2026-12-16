package io.redspace.ironsspellbooks.spells.fire;

import com.mojang.math.Axis;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.SpellAnimations;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.skillcasting.animation.AnimationHolder;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.entity.spells.fire_arrow.FireArrowProjectile;
import io.redspace.ironsspellbooks.entity.spells.fire_arrow.FireArrowRenderer;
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

public class FireArrowSpell extends AbstractSpell {

    private final DefaultConfig defaultConfig = new DefaultConfig()
            .setMinRarity(SpellRarity.RARE)
            .setSchoolResource(SchoolRegistry.FIRE_RESOURCE)
            .setMaxLevel(10)
            .setCooldownSeconds(8)
            .build();

    public FireArrowSpell() {
        this.manaCostPerLevel = 5;
        this.baseSpellPower = 11;
        this.spellPowerPerLevel = 1;
        this.castTime = 20;
        this.baseManaCost = 40;
    }

    @Override
    public List<MutableComponent> getUniqueInfo(CastContext castContext) {
        return List.of(
                Component.translatable("ui.irons_spellbooks.damage", Utils.stringTruncation(castContext.getOrDefault(SkillcastingComponentTypes.DAMAGE, 0f), 1)),
                Component.translatable("ui.irons_spellbooks.radius", Utils.stringTruncation(castContext.getOrDefault(SkillcastingComponentTypes.CAST_RADIUS, 0f), 1)),
                Component.translatable("ui.irons_spellbooks.aoe_damage", Utils.stringTruncation(castContext.getOrDefault(SkillcastingComponentTypes.DAMAGE, 0f) * 0.5f, 1))
        );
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
        return PlayableSound.standard(SoundRegistry.FIRE_ARROW_CHARGE).toOpt();
    }

    @Override
    public Optional<PlayableSound> provideOnCastSound(CastContext castContext) {
        return PlayableSound.standard(SoundRegistry.FIRE_ARROW_CAST).toOpt();
    }

    @Override
    public void buildContextComponents(CastContext castContext) {
        super.buildContextComponents(castContext);
        castContext.set(SkillcastingComponentTypes.DAMAGE, getSpellPower(castContext));
        castContext.set(SkillcastingComponentTypes.CAST_RADIUS, 3f);
        castContext.set(SkillcastingComponentTypes.PROJECTILE_SPEED, 2f);
    }

    @Override
    public void onCast(ServerLevel level, CastContext castContext) {
        FireArrowProjectile magicArrow = new FireArrowProjectile(level, castContext.entityOwner());
        magicArrow.setPos(castContext.position(PositionAnchor.CASTING_POSITION).add(castContext.direction().scale(1.5)).subtract(0, magicArrow.getBbHeight() * 0.25, 0));
        magicArrow.shootFromContext(magicArrow, castContext);
        level.addFreshEntity(magicArrow);
    }

    @Override
    public Optional<LevelRenderable> createLevelRenderable(CastContext castContext) {
        return Optional.of(LevelRenderable.atHand((poseStack, buf, packedLight, partialTick, activeCast) -> FireArrowRenderer.renderModel(poseStack, buf))
                .handTransform((poseStack, arm) -> {
                    int side = arm == HumanoidArm.LEFT ? -1 : 1;
                    poseStack.translate(side / 32f, .5f, 0);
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
