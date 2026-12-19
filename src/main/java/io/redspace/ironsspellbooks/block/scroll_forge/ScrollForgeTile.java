package io.redspace.ironsspellbooks.block.scroll_forge;

import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.gui.scroll_forge.ScrollForgeMenu;
import io.redspace.ironsspellbooks.item.InkItem;
import io.redspace.ironsspellbooks.util.ModTags;
import io.redspace.ironsspellbooks.registries.BlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Clearable;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import org.jetbrains.annotations.Nullable;

public class ScrollForgeTile extends BlockEntity implements MenuProvider, Clearable {
    private ScrollForgeMenu menu;

    private final ItemStacksResourceHandler itemHandler = new ItemStacksResourceHandler(4) {
        @Override
        public boolean isValid(int slot, ItemResource resource) {
            return resource.isEmpty() || isValidInput(slot, resource.toStack(1));
        }

        @Override
        protected void onContentsChanged(int slot, ItemStack stack) {
            updateMenuSlots(slot);
            setChanged();
        }
    };

    public ScrollForgeTile(BlockPos pWorldPosition, BlockState pBlockState) {
        super(BlockRegistry.SCROLL_FORGE_TILE.get(), pWorldPosition, pBlockState);
    }

    private static boolean isValidInput(int slot, ItemStack stack) {
        if (stack.isEmpty()) return true;
        return switch (slot) {
            case 0 -> stack.getItem() instanceof InkItem;
            case 1 -> stack.is(Items.PAPER);
            case 2 -> stack.is(ModTags.SCHOOL_FOCUS);
            default -> false;
        };
    }

    private void sanitizeInputSlots() {
        for (int slot = 0; slot < 3; slot++) {
            ItemStack stack = getStackInSlot(slot);
            if (!isValidInput(slot, stack)) {
                setStackInSlot(slot, ItemStack.EMPTY);
            }
        }
    }

    private void updateMenuSlots(int slot) {
        if (menu != null) {
            menu.onSlotsChanged(slot);
            if (level != null) {
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
            }
        }
    }

    public ItemStacksResourceHandler getItemHandler() {
        return itemHandler;
    }

    public ItemStack getStackInSlot(int slot) {
        return itemHandler.getResource(slot).toStack(itemHandler.getAmountAsInt(slot));
    }

    public void setStackInSlot(int slot, ItemStack stack) {
        itemHandler.set(slot, ItemResource.of(stack), stack.getCount());
    }

    @Override
    public MutableComponent getDisplayName() {
        return Component.translatable("ui.irons_spellbooks.scroll_forge_title");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        // Remove incompatible stacks left by earlier 26.3 quick-move bugs.
        sanitizeInputSlots();
        menu = new ScrollForgeMenu(containerId, inventory, this);
        return menu;
    }

    public void setRecipeSpell(String spellId) {
        menu.setRecipeSpell(SpellRegistry.getSpell(spellId));
    }

    @Override
    public void setRemoved() {
        if (this.level != null && !this.level.isClientSide() && !this.level.getBlockState(this.worldPosition).is(BlockRegistry.SCROLL_FORGE_BLOCK.get())) {
            this.drops();
        }
        super.setRemoved();
    }

    public void drops() {
        SimpleContainer simpleContainer = new SimpleContainer(itemHandler.size());
        for (int i = 0; i < itemHandler.size() - 1; i++) {
            simpleContainer.setItem(i, getStackInSlot(i));
        }
        if (level != null) {
            Containers.dropContents(level, worldPosition, simpleContainer);
        }
    }

    private void loadInventory(CompoundTag tag, HolderLookup.Provider registries) {
        NonNullList<ItemStack> items = NonNullList.withSize(itemHandler.size(), ItemStack.EMPTY);
        Utils.loadAllItems(tag, items, "inventory", registries);
        for (int i = 0; i < items.size(); i++) {
            setStackInSlot(i, items.get(i));
        }
    }

    private void saveInventory(CompoundTag tag, HolderLookup.Provider registries) {
        Utils.saveAllItems(tag, itemHandler.copyToList(), "inventory", registries);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        var stacks = input.listOrEmpty("inventory", ItemStack.CODEC);
        int slot = 0;
        for (ItemStack stack : stacks) {
            if (slot >= itemHandler.size()) break;
            if (slot == 3 || isValidInput(slot, stack)) {
                setStackInSlot(slot, stack);
            }
            slot++;
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        var stacks = output.list("inventory", ItemStack.CODEC);
        for (ItemStack stack : itemHandler.copyToList()) {
            stacks.add(stack);
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider pRegistries) {
        CompoundTag tag = new CompoundTag();
        saveInventory(tag, pRegistries);
        return tag;
    }

@Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

@Override
    public void clearContent() {
        for (int i = 0; i < itemHandler.size(); i++) {
            setStackInSlot(i, ItemStack.EMPTY);
        }
    }
}