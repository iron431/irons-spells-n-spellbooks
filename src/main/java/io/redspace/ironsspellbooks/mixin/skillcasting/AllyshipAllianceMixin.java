package io.redspace.ironsspellbooks.mixin.skillcasting;

import io.redspace.ironsspellbooks.capabilities.magic.SummonManager;
import io.redspace.skillcasting.relation.Allyship;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class AllyshipAllianceMixin {
    @Inject(method = "isAlliedTo(Lnet/minecraft/world/entity/Entity;)Z", at = @At("HEAD"), cancellable = true)
    private void allyAsRoots(Entity other, CallbackInfoReturnable<Boolean> cir) {
        Entity self = (Entity) (Object) this;
        if (SummonManager.getOwner(self) == null && SummonManager.getOwner(other) == null) {
            return;
        }
        Entity selfRoot = Allyship.resolveOwnerChain(self);
        Entity otherRoot = Allyship.resolveOwnerChain(other);
        if (selfRoot != self || otherRoot != other) {
            cir.setReturnValue(selfRoot == otherRoot || selfRoot.isAlliedTo(otherRoot));
        }
    }
}
