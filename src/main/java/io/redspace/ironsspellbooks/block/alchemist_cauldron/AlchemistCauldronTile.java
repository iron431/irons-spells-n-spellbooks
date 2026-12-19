package io.redspace.ironsspellbooks.block.alchemist_cauldron;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.config.ServerConfigs;
import io.redspace.ironsspellbooks.fluids.PotionFluid;
import io.redspace.ironsspellbooks.item.InkItem;
import io.redspace.ironsspellbooks.recipe_types.alchemist_cauldron.BrewAlchemistCauldronRecipe;
import io.redspace.ironsspellbooks.recipe_types.alchemist_cauldron.EmptyAlchemistCauldronRecipe;
import io.redspace.ironsspellbooks.recipe_types.alchemist_cauldron.FillAlchemistCauldronRecipe;
import io.redspace.ironsspellbooks.registries.BlockRegistry;
import io.redspace.ironsspellbooks.registries.FluidRegistry;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import io.redspace.ironsspellbooks.registries.ParticleRegistry;
import io.redspace.ironsspellbooks.particle.CauldronParticleOptions;
import io.redspace.ironsspellbooks.registries.RecipeRegistry;
import io.redspace.ironsspellbooks.registries.SoundRegistry;
import io.redspace.ironsspellbooks.util.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.util.Prediction;
import net.minecraft.nbt.Tag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;

import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidStackTemplate;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;



import org.jetbrains.annotations.Nullable;

import javax.annotation.Nonnull;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class AlchemistCauldronTile extends BlockEntity implements WorldlyContainer {
    public class AlchemistCauldronFluidHandler extends FluidStacksResourceHandler {
        public AlchemistCauldronFluidHandler() {
            super(4, 1000);
        }

        @Override
        protected void onContentsChanged(int slot, FluidStack stack) {
            super.onContentsChanged(slot, stack);
            AlchemistCauldronTile.this.setChanged();
        }

        public int getTanks() { return size(); }

        public FluidStack getFluidInTank(int tank) {
            return tank < 0 || tank >= size() ? FluidStack.EMPTY : getResource(tank).toStack(getAmountAsInt(tank));
        }

        public int getTankCapacity(int tank) { return 1000; }

        public int fluidAmount() {
            int amount = 0;
            for (int i = 0; i < size(); i++) amount += getAmountAsInt(i);
            return amount;
        }

        public boolean canFit(int fluidAmount) { return fluidAmount + fluidAmount() <= 1000; }

        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank >= 0 && tank < size() && isValid(tank, FluidResource.of(stack));
        }

        public boolean isTankCompatible(int tank, FluidStack stack) {
            return isFluidValid(tank, stack) && getResource(tank).matches(stack);
        }

        public int fill(FluidStack resource, boolean execute) {
            if (resource.isEmpty() || resource.is(ModTags.CAULDRON_FLUID_DISALLOW)) return 0;
            int matchingSlot = -1;
            int emptySlot = -1;
            int remainingCapacity = 1000 - fluidAmount();
            if (remainingCapacity <= 0) return 0;
            FluidResource incoming = FluidResource.of(resource);
            for (int i = 0; i < size(); i++) {
                FluidResource current = getResource(i);
                if (!current.isEmpty() && current.matches(resource)) {
                    matchingSlot = i;
                    break;
                }
                if (emptySlot < 0 && current.isEmpty()) emptySlot = i;
            }
            int slot = matchingSlot >= 0 ? matchingSlot : emptySlot;
            if (slot < 0) return 0;
            int amount = Math.min(remainingCapacity, resource.getAmount());
            try (Transaction transaction = Transaction.openRoot()) {
                int inserted = insert(slot, incoming, amount, transaction);
                if (execute && inserted > 0) transaction.commit();
                return inserted;
            }
        }

        public FluidStack drain(FluidStack resource, boolean execute) {
            if (resource.isEmpty()) return FluidStack.EMPTY;
            FluidResource requested = FluidResource.of(resource);
            for (int i = 0; i < size(); i++) {
                if (isTankCompatible(i, resource)) {
                    try (Transaction transaction = Transaction.openRoot()) {
                        int extracted = extract(i, requested, resource.getAmount(), transaction);
                        if (execute && extracted > 0) transaction.commit();
                        FluidStack result = requested.toStack(extracted);
                        if (execute && extracted > 0) compactTanks();
                        return result;
                    }
                }
            }
            return FluidStack.EMPTY;
        }

        public FluidStack drain(int maxDrain, boolean execute) {
            for (int i = size() - 1; i >= 0; i--) {
                FluidResource resource = getResource(i);
                if (!resource.isEmpty()) {
                    try (Transaction transaction = Transaction.openRoot()) {
                        int extracted = extract(i, resource, maxDrain, transaction);
                        if (execute && extracted > 0) transaction.commit();
                        return resource.toStack(extracted);
                    }
                }
            }
            return FluidStack.EMPTY;
        }

        private void compactTanks() {
            int target = 0;
            for (int i = 0; i < size(); i++) {
                FluidResource resource = getResource(i);
                int amount = getAmountAsInt(i);
                if (!resource.isEmpty() && i != target) {
                    set(target, resource, amount);
                    set(i, FluidResource.EMPTY, 0);
                    target++;
                } else if (!resource.isEmpty()) {
                    target++;
                }
            }
        }

        public boolean contains(FluidStack stack, int minAmount) {
            for (int i = 0; i < size(); i++) if (isTankCompatible(i, stack)) return getAmountAsInt(i) >= minAmount;
            return false;
        }

        public boolean contains(Holder<Fluid> fluid, int minAmount) {
            for (int i = 0; i < size(); i++) if (getFluidInTank(i).is(fluid)) return getAmountAsInt(i) >= minAmount;
            return false;
        }

        public boolean contains(TagKey<Fluid> fluid, int minAmount) {
            for (int i = 0; i < size(); i++) if (getFluidInTank(i).is(fluid)) return getAmountAsInt(i) >= minAmount;
            return false;
        }

        public List<FluidStack> fluids() {
            java.util.ArrayList<FluidStack> result = new java.util.ArrayList<>();
            for (int i = 0; i < size(); i++) {
                FluidStack stack = getFluidInTank(i);
                if (!stack.isEmpty()) result.add(stack);
            }
            return List.copyOf(result);
        }

        public void clear() {
            for (int i = 0; i < size(); i++) set(i, FluidResource.EMPTY, 0);
        }

        public void save(String name, ValueOutput output) {
            var list = output.list(name, FluidStack.OPTIONAL_CODEC);
            for (FluidStack fluid : fluids()) list.add(fluid);
        }

        public void load(String name, ValueInput input) {
            clear();
            for (FluidStack stack : input.listOrEmpty(name, FluidStack.OPTIONAL_CODEC)) {
                if (!stack.isEmpty()) fill(stack, true);
            }
        }
    }
    public static int INPUT_SIZE = 4;
    private static final double BOUNCE_UP_SPEED = 0.3;
    private static final double BOUNCE_OUT_SPEED = 0.1;
    //    public static final Object2ObjectOpenHashMap<Item, AlchemistCauldronInteraction> INTERACTIONS = AlchemistCauldronTile.newInteractionMap();
    public final NonNullList<ItemStack> inputItems = NonNullList.withSize(INPUT_SIZE, ItemStack.EMPTY);
    public final ItemStacksResourceHandler itemCapability = new ItemStacksResourceHandler(inputItems) {
        @Override protected int getCapacity(int slot, ItemResource resource) { return 1; }
        @Override protected void onContentsChanged(int slot, ItemStack stack) { setChanged(); }
    };
    private final int[] cooktimes = new int[INPUT_SIZE];
    boolean capDirty;
    public ResourceHandler<FluidResource> fluidCapability;
    public AlchemistCauldronFluidHandler fluidInventory;

    public void refreshCapabilities() {
        this.fluidCapability = fluidInventory;
        this.invalidateCapabilities();
        capDirty = false;
    }

    public AlchemistCauldronTile(BlockPos pWorldPosition, BlockState pBlockState) {
        super(BlockRegistry.ALCHEMIST_CAULDRON_TILE.get(), pWorldPosition, pBlockState);
        fluidInventory = new AlchemistCauldronFluidHandler();
        capDirty = false;
    }

    /************************************************************
     Logic
     ***********************************************************/
    public static void serverTick(Level level, BlockPos pos, BlockState blockState, AlchemistCauldronTile cauldronTile) {
        if (cauldronTile.capDirty) {
            cauldronTile.refreshCapabilities();
        }
        for (int i = 0; i < cauldronTile.inputItems.size(); i++) {
            ItemStack itemStack = cauldronTile.inputItems.get(i);
            if (itemStack.isEmpty() || !cauldronTile.isBoiling(blockState))
                cauldronTile.cooktimes[i] = 0;
            else {
                cauldronTile.cooktimes[i]++;
            }
            if (cauldronTile.cooktimes[i] > 100) {
                cauldronTile.tryMeltInput(itemStack);
                cauldronTile.cooktimes[i] = 0;
            }
        }
        var random = Utils.random;
        if (cauldronTile.isBoiling(blockState)) {
            float waterLevel = cauldronTile.getLiquidSurfaceHeight();
            MagicManager.spawnParticles(level,
                    new CauldronParticleOptions(ParticleRegistry.TINTED_BUBBLE_POP_PARTICLE.get(), pos),
                    pos.getX() + Mth.randomBetween(random, .2f, .8f), pos.getY() + waterLevel + 0.01, pos.getZ() + Mth.randomBetween(random, .2f, .8f),
                    1, 0, 0, 0, 0, false);
        }
    }

    public ItemStack tryExecuteRecipeInteractions(Level level, ItemStack itemStack) {
        SingleRecipeInput fillRecipeInput = new SingleRecipeInput(itemStack);
        if (!(level instanceof ServerLevel serverLevel)) return ItemStack.EMPTY;
        var recipeManager = serverLevel.getServer().getRecipeManager();
        var fillRecipe = recipeManager.getRecipeFor(RecipeRegistry.ALCHEMIST_CAULDRON_FILL_TYPE.get(), fillRecipeInput, level).map(RecipeHolder::value);
        if (fillRecipe.isEmpty() && itemStack.has(DataComponents.POTION_CONTENTS)) {
            // dynamic potion handling
            FluidStack fluid;
            if (itemStack.get(DataComponents.POTION_CONTENTS).is(Potions.WATER)) {
                fluid = new FluidStack(Fluids.WATER, 250);
            } else {
                fluid = PotionFluid.from(itemStack);
            }
            fillRecipe = Optional.of(new FillAlchemistCauldronRecipe(Ingredient.of(itemStack.getItem()), ItemStackTemplate.fromNonEmptyStack(new ItemStack(Items.GLASS_BOTTLE)), FluidStackTemplate.fromNonEmptyStack(fluid), true, BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.BOTTLE_EMPTY)));
        }
        if (fillRecipe.isPresent()) {
            var recipe = fillRecipe.get();
            var amountThatCanFit = fluidInventory.fill(recipe.result(), false);
            if ((!recipe.mustFitAll() || amountThatCanFit == recipe.result().getAmount()) && amountThatCanFit != 0) {
                fluidInventory.fill(recipe.result(), true);
                this.setChanged();
                level.playSound(null, this.getBlockPos(), recipe.fillSound().value(), SoundSource.BLOCKS);
                return recipe.assemble(fillRecipeInput);
            }
        }

        FluidStack topFluid = fluidInventory.drain(1000, false);
        EmptyAlchemistCauldronRecipe.Input emptyRecipeInput = new EmptyAlchemistCauldronRecipe.Input(itemStack, topFluid);
        var emptyRecipe = recipeManager.getRecipeFor(RecipeRegistry.ALCHEMIST_CAULDRON_EMPTY_TYPE.get(), emptyRecipeInput, level).map(RecipeHolder::value);
        if (emptyRecipe.isEmpty() && itemStack.is(Items.GLASS_BOTTLE)) {
            // dynamic potion handling

            var potionStack = PotionFluid.from(topFluid);
            if (!potionStack.isEmpty()) {
                emptyRecipe = Optional.of(new EmptyAlchemistCauldronRecipe(Ingredient.of(), ItemStackTemplate.fromNonEmptyStack(potionStack), FluidStackTemplate.fromNonEmptyStack(topFluid.copyWithAmount(250)), BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.BOTTLE_FILL)));
            }
        }
        if (emptyRecipe.isPresent()) {
            var recipe = emptyRecipe.get();
            fluidInventory.drain(recipe.fluid(), true);
            level.playSound(null, this.getBlockPos(), recipe.emptySound().value(), SoundSource.BLOCKS);
            this.setChanged();
            return recipe.assemble(emptyRecipeInput);
        }
        return ItemStack.EMPTY;
    }

    public InteractionResult handleUse(BlockState blockState, Level level, BlockPos pos, Player player, InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);
//        if (level instanceof ServerLevel serverLevel) {
        ItemStack recipeResult = tryExecuteRecipeInteractions(level, itemStack);
        if (!recipeResult.isEmpty()) {
            player.setItemInHand(hand, ItemUtils.createFilledResult(player.getItemInHand(hand), player, recipeResult));
            return InteractionResult.SUCCESS;
        }
        // item inputting
        if (isValidInput(itemStack)) {
            if (!level.isClientSide()) {
                ItemStack source = itemStack;
                if (player.getAbilities().instabuild) {
                    source = itemStack.copy();
                }
                if (insertOneInput(source)) {
                    player.setItemInHand(hand, itemStack);
                    this.setChanged();
                }
            }
            return InteractionResult.SUCCESS;
        }
        // item taking
        //fixme: players cannot trigger block interactions while crouching
        else if ((itemStack.isEmpty() || player.isCrouching()) && hand.equals(InteractionHand.MAIN_HAND)) {
            for (ItemStack item : inputItems) {
                if (!item.isEmpty()) {
                    if (!level.isClientSide()) {
                        var take = item.split(1);
                        if (player.getItemInHand(hand).isEmpty()) {
                            player.setItemInHand(hand, take);
                        } else {
                            if (!player.getInventory().add(take)) {
                                player.drop(take, false, Prediction.SERVER_ONLY);
                            }
                        }
                        this.setChanged();
                    }
                    return InteractionResult.SUCCESS;
                }
            }
        }
//        }
        //fixme: consume or pass?
        return InteractionResult.CONSUME;
    }

    public void acceptDroppedItem(ItemEntity itemEntity) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        ItemStack remaining = itemEntity.getItem().copy();
        boolean inserted = false;
        while (!remaining.isEmpty() && isValidInput(remaining) && insertOneInput(remaining)) {
            inserted = true;
        }
        if (inserted) {
            setChanged();
            if (getFluidAmount() > 0) {
                splash(serverLevel, itemEntity);
            }
        }
        if (remaining.isEmpty()) {
            itemEntity.discard();
        } else {
            itemEntity.setItem(remaining);
            bounceOut(itemEntity);
        }
    }

    private void splash(ServerLevel serverLevel, ItemEntity itemEntity) {
        double surfaceY = worldPosition.getY() + getLiquidSurfaceHeight();
        serverLevel.sendParticles(new CauldronParticleOptions(ParticleRegistry.TINTED_SPLASH_PARTICLE.get(), worldPosition), itemEntity.getX(), surfaceY, itemEntity.getZ(), 12, .15, 0, .15, 0);
        serverLevel.playSound(null, itemEntity.getX(), surfaceY, itemEntity.getZ(), SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, .4f, Mth.randomBetween(serverLevel.getRandom(), .9f, 1.1f));
    }

    private void bounceOut(ItemEntity itemEntity) {
        Vec3 launchPoint = Vec3.upFromBottomCenterOf(worldPosition, 1);
        Vec3 outward = new Vec3(itemEntity.getX() - launchPoint.x, 0, itemEntity.getZ() - launchPoint.z);
        if (outward.length() < 1 / 16d) {
            float angle = level.getRandom().nextFloat() * Mth.TWO_PI;
            outward = new Vec3(Mth.cos(angle), 0, Mth.sin(angle));
        }
        outward = outward.normalize().scale(BOUNCE_OUT_SPEED);
        itemEntity.setPos(launchPoint);
        itemEntity.setOnGround(false);
        itemEntity.setDeltaMovement(outward.x, BOUNCE_UP_SPEED, outward.z);

        level.playSound(null, launchPoint.x, launchPoint.y, launchPoint.z, SoundRegistry.FIRE_IMPACT.get(), SoundSource.BLOCKS, .25f, 0.5f);
    }

    public void tryMeltInput(ItemStack itemStack) {
        if (level == null || !(level instanceof ServerLevel serverLevel)) {
            return;
        }
        /** shouldMelt is whether the input should be consumed*/
        boolean shouldMelt = false;
        /** success is whether the process yields a result*/
        boolean success = true;
        Optional<ItemStack> byproduct = Optional.empty();
        if (itemStack.is(ItemRegistry.SCROLL.get()) && fluidInventory.contains(Tags.Fluids.WATER, 250)) {
            if (Utils.random.nextFloat() < ServerConfigs.SCROLL_RECYCLE_CHANCE.get()) {
                fluidInventory.drain(new FluidStack(Fluids.WATER, 250), true);
                fluidInventory.fill(new FluidStack(getInkFromScroll(itemStack).fluid(), 250), true);
            } else {
                success = false;
            }
            shouldMelt = true;
        }
        if (!shouldMelt) {
            for (FluidStack fluid : fluidInventory.fluids()) {
                BrewAlchemistCauldronRecipe.Input input = new BrewAlchemistCauldronRecipe.Input(fluid, itemStack);
                var brewRecipeOpt = serverLevel.getServer().getRecipeManager().getRecipeFor(RecipeRegistry.ALCHEMIST_CAULDRON_BREW_TYPE.get(), input, serverLevel).map(RecipeHolder::value);
                if (brewRecipeOpt.isPresent()) {
                    var recipe = brewRecipeOpt.get();
                    int totalNewFluid = recipe.results().stream().mapToInt(FluidStack::getAmount).sum();
                    if (fluidInventory.canFit(totalNewFluid - recipe.fluidIn().getAmount()) && fluidInventory.contains(recipe.fluidIn(), recipe.fluidIn().getAmount())) {
                        shouldMelt = true; // marks reagent item for consumption
                        fluidInventory.drain(recipe.fluidIn(), true);
                        recipe.results().forEach(result ->
                                fluidInventory.fill(result, true)
                        );
                        byproduct = recipe.byproduct();
                    }
                }
            }
        }
        // Vanilla potion mixing was removed from the 26.3 API; modded cauldron recipes remain active.
        if (shouldMelt) {
            itemStack.shrink(1);
            if (byproduct.isPresent()) {
                for (int i = 0; i < inputItems.size(); i++) {
                    var stack = inputItems.get(i);
                    if (stack.isEmpty()) {
                        var input = byproduct.get().split(1);
                        inputItems.set(i, input);
                        break;
                    }
                }
                // should be impossible, but no space: drop item
                Vec3 pos = Vec3.upFromBottomCenterOf(this.getBlockPos(), 1);
                Containers.dropItemStack(level, pos.x, pos.y, pos.z, byproduct.get().split(1));
            }
            setChanged();
            if (success) {
                level.playSound(null, this.getBlockPos(), SoundEvents.BREWING_STAND_BREW, SoundSource.MASTER, 1, 1);
                level.markAndNotifyBlock(this.getBlockPos(), this.level.getChunkAt(this.getBlockPos()), this.getBlockState(), this.getBlockState(), 1, 1);
            } else {
                level.playSound(null, this.getBlockPos(), SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.MASTER, 1, 1);
            }
        }
    }

    /************************************************************
     Cauldron Helpers
     ***********************************************************/
    public boolean isValidInput(ItemStack itemStack) {
        return itemStack.is(ItemRegistry.SCROLL.get()) || isBrewable(itemStack) ||
                (this.level instanceof ServerLevel serverLevel && serverLevel.getServer().getRecipeManager().getRecipes().stream().anyMatch(holder -> holder.value() instanceof BrewAlchemistCauldronRecipe brew && brew.reagent().test(itemStack)));
    }

    boolean insertOneInput(ItemStack stack) {
        for (int i = 0; i < inputItems.size(); i++) {
            if (inputItems.get(i).isEmpty()) {
                inputItems.set(i, stack.split(1));
                return true;
            }
        }
        return false;
    }

    public boolean isBrewable(ItemStack itemStack) {
        return false;
    }

    public static InkItem getInkFromScroll(ItemStack scrollStack) {
        var spellContainer = ISpellContainer.get(scrollStack);
        var spellData = spellContainer.getSpellAtIndex(0);

        SpellRarity rarity = spellData.getSpell().getRarity(spellData.getLevel());
        return InkItem.getInkForRarity(rarity);
    }

    /************************************************************
     Tile Entity Handling
     ***********************************************************/
    @Override
    public void setChanged() {
        super.setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public boolean stillValid(Player pPlayer) {
        return false;
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        var items = input.listOrEmpty("Items", ItemStack.OPTIONAL_CODEC);
        int index = 0;
        for (ItemStack stack : items) if (index < this.inputItems.size()) this.inputItems.set(index++, stack);
        fluidInventory.load("Results", input);
        super.loadAdditional(input);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        var items = output.list("Items", ItemStack.OPTIONAL_CODEC);
        for (ItemStack stack : this.inputItems) items.add(stack);
        fluidInventory.save("Results", output);
        super.saveAdditional(output);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        var packet = ClientboundBlockEntityDataPacket.create(this);
        //irons_spellbooks.LOGGER.debug("getUpdatePacket: packet.getTag:{}", packet.getTag());
        return packet;
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithFullMetadata(registries);
    }

    public void drops() {
        SimpleContainer simpleContainer = new SimpleContainer(inputItems.size());
        for (int i = 0; i < inputItems.size(); i++) {
            simpleContainer.setItem(i, inputItems.get(i));
        }
        if (level != null) {
            Containers.dropContents(this.level, this.worldPosition, simpleContainer);
        }
    }

    /************************************************************
     Wordly Container Implementation
     ***********************************************************/
    @Override
    public int[] getSlotsForFace(Direction pSide) {
        //any side has access to all four input items
        return new int[]{0, 1, 2, 3};
    }

    @Override
    public boolean canPlaceItemThroughFace(int pIndex, ItemStack pItemStack, @Nullable Direction pDirection) {
        return isValidInput(pItemStack) && getItem(pIndex).isEmpty();
    }

    @Override
    public boolean canTakeItemThroughFace(int pIndex, ItemStack pStack, Direction pDirection) {
        return true;
    }

    @Override
    public void clearContent() {
        inputItems.clear();
        fluidInventory.clear();
    }

    @Override
    public int getContainerSize() {
        return INPUT_SIZE;
    }

    @Override
    public int getMaxStackSize() {
        // each slot holds one recipe input; pipes would fill it with a whole stack
        return 1;
    }

    @Override
    public boolean isEmpty() {
        return inputItems.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public ItemStack getItem(int pSlot) {
        return pSlot >= 0 && pSlot <= inputItems.size() ? inputItems.get(pSlot) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int pSlot, int pAmount) {
        return ContainerHelper.removeItem(inputItems, pSlot, pAmount);
    }

    @Override
    public ItemStack removeItemNoUpdate(int pSlot) {
        return pSlot >= 0 && pSlot <= inputItems.size() ? inputItems.remove(pSlot) : ItemStack.EMPTY;
    }

    @Override
    public void setItem(int pSlot, ItemStack pStack) {
        if (pSlot >= 0 && pSlot <= inputItems.size()) {
            inputItems.set(pSlot, pStack);
        }
    }

    public boolean isBoiling(BlockState blockState) {
        return getFluidAmount() >= 1;
    }

    public int getFluidAmount() {
        return this.fluidInventory.fluidAmount();
    }

    public float getLiquidSurfaceHeight() {
        return Mth.lerp(getFluidAmount() / 1000f, .25f, .9f);
    }

    public int getAverageWaterColor() {
        if (level == null) {
            return 0xFFFFFFFF;
        }
        var fluids = fluidInventory.fluids();
        int totalAmount = getFluidAmount();
        if (fluids.isEmpty() || totalAmount == 0) {
            return 0xFFFFFFFF;
        }
        long red = 0;
        long green = 0;
        long blue = 0;
        for (FluidStack fluid : fluids) {
            int tint = getFluidTintColor(fluid);
            int weight = fluid.getAmount();
            red += ((tint >> 16) & 0xFF) * weight;
            green += ((tint >> 8) & 0xFF) * weight;
            blue += (tint & 0xFF) * weight;
        }
        return 0xFF000000
                | ((int) (red / totalAmount) << 16)
                | ((int) (green / totalAmount) << 8)
                | (int) (blue / totalAmount);
    }

    private int getFluidTintColor(FluidStack fluid) {
        if (fluid.is(FluidRegistry.BLOOD.get())) return 0xFF570001;
        if (fluid.is(FluidRegistry.COMMON_INK.get())) return 0xFF222222;
        if (fluid.is(FluidRegistry.UNCOMMON_INK.get())) return 0xFF124300;
        if (fluid.is(FluidRegistry.RARE_INK.get())) return 0xFF0F3844;
        if (fluid.is(FluidRegistry.EPIC_INK.get())) return 0xFFA52EA0;
        if (fluid.is(FluidRegistry.LEGENDARY_INK.get())) return 0xFFFCaf1c;
        var potionContents = fluid.get(DataComponents.POTION_CONTENTS);
        return (potionContents != null ? potionContents.getColor() : new net.minecraft.world.item.alchemy.PotionContents(Potions.WATER).getColor()) | 0xFF000000;
    }
}
