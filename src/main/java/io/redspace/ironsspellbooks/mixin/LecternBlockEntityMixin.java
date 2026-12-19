package io.redspace.ironsspellbooks.mixin;

import io.redspace.ironsspellbooks.item.ILecternPlaceable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LecternBlockEntity.class)
public abstract class LecternBlockEntityMixin extends BlockEntity {
    public LecternBlockEntityMixin(BlockEntityType<?> pType, BlockPos pPos, BlockState pBlockState) {
        super(pType, pPos, pBlockState);
    }

    @Shadow
    ItemStack book;

    @Shadow
    private int page;


    @Inject(
            method = "hasBook",
            at = @At(value = "HEAD"),
            cancellable = true)
    private void fudgeLecternValidity(CallbackInfoReturnable<Boolean> cir) {
        if (book.getItem() instanceof ILecternPlaceable) {
            cir.setReturnValue(true);
        }
    }

    //    @Inject(
//            method = "getPageCount",
//            remap = false,
//            at = @At(value = "HEAD"),
//            cancellable = true)
//    private static void getPageCount(ItemStack pStack, CallbackInfoReturnable<Integer> cir) {
//        if (pStack.getItem() instanceof ILecternPlaceable lecternPlaceable) {
//            cir.setReturnValue(lecternPlaceable.getPages(pStack).size());
//        }
//    }
    @Shadow
    private int pageCount;

    @Inject(
            method = "setBook(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/player/Player;)V",
            at = @At(value = "RETURN"))
    private void irons_spellbooks$getPageCount(ItemStack pStack, Player pPlayer, CallbackInfo ci) {
        if (pStack.getItem() instanceof ILecternPlaceable lecternPlaceable) {
            pageCount = lecternPlaceable.getPages(pStack).size();
        }
    }

    @Inject(
            method = "load",
            at = @At(value = "RETURN"))
    private void irons_spellbooks$getPageCount2(CompoundTag pTag, CallbackInfo ci) {
        if (!this.book.isEmpty() && this.book.getItem() instanceof ILecternPlaceable lecternPlaceable) {
            pageCount = lecternPlaceable.getPages(book).size();
        }
    }

    @Inject(
            method = {
                    "setBook(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/player/Player;)V",
                    "setPage(I)V"
            },
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/LecternBlockEntity;setChanged()V", shift = At.Shift.AFTER))
    private void irons_spellbooks$syncToClients(CallbackInfo ci) {
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }
}
