package io.redspace.ironsspellbooks.mixin;

import io.redspace.ironsspellbooks.registries.MobEffectRegistry;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Replaces the old NeoForge IItemStackExtension Elytra hooks.
 * In 26.3 both the client start-flight check (LocalPlayer) and the
 * server flight validation go through LivingEntity.canGlide(boolean).
 */
@Mixin(LivingEntity.class)
public abstract class IItemExtensionMixin {
    @Inject(method = "canGlide(Z)Z", at = @At("RETURN"), cancellable = true)
    private void irons_spellbooks$angelWingsCanGlide(boolean isNeoForgeConnection, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.hasEffect(MobEffectRegistry.ANGEL_WINGS)
                && !self.onGround()
                && !self.isPassenger()
                && !self.hasEffect(MobEffects.LEVITATION)) {
            cir.setReturnValue(true);
        }
    }
}
