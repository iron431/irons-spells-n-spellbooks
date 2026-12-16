package io.redspace.ironsspellbooks.mixin.skillcasting;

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
        if (Allyship.decidesAlliance(self, other)) {
            cir.setReturnValue(Allyship.alliedThroughOwners(self, other));
        }
    }
}
