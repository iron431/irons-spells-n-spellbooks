package io.redspace.ironsspellbooks.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;


public class IceSpiderLureEffect extends MobEffect implements IMobEffectEndCallback {

    public IceSpiderLureEffect(MobEffectCategory pCategory, int pColor) {
        super(pCategory, pColor);
    }

    @Override
    public void onEffectRemoved(LivingEntity pLivingEntity, int pAmplifier) {
        // Ice spider patrol spawning is temporarily disabled while world generation is ported.
    }
}
