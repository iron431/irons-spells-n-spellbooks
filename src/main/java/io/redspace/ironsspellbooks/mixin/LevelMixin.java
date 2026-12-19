package io.redspace.ironsspellbooks.mixin;

import io.redspace.ironsspellbooks.capabilities.magic.PocketDimensionManager;
import io.redspace.ironsspellbooks.util.NoopWorldBorder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.border.WorldBorder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerLevel.class)
public abstract class LevelMixin {
    @Unique
    private WorldBorder irons_spellbooks$noOpWorldBorder;

    @Inject(method = "getWorldBorder", at = @At("HEAD"), cancellable = true)
    private void irons_spellbooks$noopWorldBorder(CallbackInfoReturnable<WorldBorder> cir) {
        ServerLevel self = (ServerLevel) (Object) this;
        if (PocketDimensionManager.POCKET_DIMENSION.equals(self.dimension())) {
            if (irons_spellbooks$noOpWorldBorder == null) {
                irons_spellbooks$noOpWorldBorder = new NoopWorldBorder();
            }
            cir.setReturnValue(irons_spellbooks$noOpWorldBorder);
        }
    }
}