package io.redspace.ironsspellbooks.mixin;

import io.redspace.ironsspellbooks.api.spells.IPresetSpellContainer;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @Inject(method = "<init>(Lnet/minecraft/core/Holder;ILnet/minecraft/core/component/PatchedDataComponentMap;)V", at = @At("TAIL"))
    public void init(Holder<Item> itemHolder, int pCount, PatchedDataComponentMap pComponents, CallbackInfo ci) {
        if (itemHolder.value() instanceof IPresetSpellContainer iPresetSpellContainer) {
            iPresetSpellContainer.initializeSpellContainer((ItemStack) (Object) this);
        }
    }
}