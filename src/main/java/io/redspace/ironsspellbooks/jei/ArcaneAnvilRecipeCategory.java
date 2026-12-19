package io.redspace.ironsspellbooks.jei;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.item.Scroll;
import io.redspace.ironsspellbooks.registries.BlockRegistry;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Optional;

public class ArcaneAnvilRecipeCategory implements IRecipeCategory<ArcaneAnvilJeiRecipe> {
    public static final IRecipeType<ArcaneAnvilJeiRecipe> ARCANE_ANVIL_RECIPE_RECIPE_TYPE = IRecipeType.create(IronsSpellbooks.MODID, "arcane_anvil", ArcaneAnvilJeiRecipe.class);

    private final IDrawable background;
    private final IDrawable icon;
    private final String leftSlotName = "leftSlot";
    private final String rightSlotName = "rightSlot";
    private final String outputSlotName = "outputSlot";
    private final int paddingBottom = 15;

    public ArcaneAnvilRecipeCategory(IGuiHelper guiHelper) {
        background = guiHelper.drawableBuilder(JeiPlugin.RECIPE_GUI_VANILLA, 0, 168, 125, 18)
                .addPadding(0, paddingBottom, 0, 0)
                .build();
        icon = guiHelper.createDrawableItemStack(new ItemStack(BlockRegistry.ARCANE_ANVIL_BLOCK.get()));
    }

    @Override
    public IRecipeType<ArcaneAnvilJeiRecipe> getRecipeType() {
        return ARCANE_ANVIL_RECIPE_RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return BlockRegistry.ARCANE_ANVIL_BLOCK.get().getName();
    }

    @Override
    public int getWidth() {
        return background.getWidth();
    }

    @Override
    public int getHeight() {
        return background.getHeight();
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, ArcaneAnvilJeiRecipe recipe, IFocusGroup focuses) {
        var recipeitems = recipe.getRecipeItems();
        List<ItemStack> leftInputs = recipeitems.a();
        List<ItemStack> rightInputs = recipeitems.b();
        List<ItemStack> outputs = recipeitems.c();

        IRecipeSlotBuilder leftInputSlot = builder.addSlot(RecipeIngredientRole.INPUT, 1, 1)
                .addItemStacks(leftInputs)
                .setSlotName(leftSlotName);

        IRecipeSlotBuilder rightInputSlot = builder.addSlot(RecipeIngredientRole.INPUT, 50, 1)
                .addItemStacks(rightInputs)
                .setSlotName(rightSlotName);

        IRecipeSlotBuilder outputSlot = builder.addSlot(RecipeIngredientRole.OUTPUT, 108, 1)
                .addItemStacks(outputs)
                .setSlotName(outputSlotName);

        if (leftInputs.size() == rightInputs.size()) {
            if (leftInputs.size() == outputs.size()) {
                builder.createFocusLink(leftInputSlot, rightInputSlot, outputSlot);
            }
        } else if (leftInputs.size() == outputs.size() && rightInputs.size() == 1) {
            builder.createFocusLink(leftInputSlot, outputSlot);
        } else if (rightInputs.size() == outputs.size() && leftInputs.size() == 1) {
            builder.createFocusLink(rightInputSlot, outputSlot);
        }
    }

    @Override
    public void draw(ArcaneAnvilJeiRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphicsExtractor guiGraphics, double mouseX, double mouseY) {
        background.draw(guiGraphics, 0, 0);
        Optional<ItemStack> leftStack = recipeSlotsView.findSlotByName(leftSlotName)
                .flatMap(IRecipeSlotView::getDisplayedItemStack);

        Optional<ItemStack> rightStack = recipeSlotsView.findSlotByName(rightSlotName)
                .flatMap(IRecipeSlotView::getDisplayedItemStack);

        Optional<ItemStack> outputStack = recipeSlotsView.findSlotByName(outputSlotName)
                .flatMap(IRecipeSlotView::getDisplayedItemStack);

        if (leftStack.isEmpty() || rightStack.isEmpty() || outputStack.isEmpty()) {
            return;
        }

        if (leftStack.get().getItem() instanceof Scroll leftScroll
                && rightStack.get().getItem() instanceof Scroll rightScroll
                && outputStack.get().getItem() instanceof Scroll outputScroll) {
            var minecraft = Minecraft.getInstance();
            drawScrollInfo(minecraft,
                    guiGraphics,
                    ISpellContainer.get(leftStack.get()),
                    ISpellContainer.get(outputStack.get()));
        }
    }

    private void drawScrollInfo(Minecraft minecraft, GuiGraphicsExtractor guiGraphics, ISpellContainer leftScroll, ISpellContainer outputScroll) {

        var inputSpellData = leftScroll.getSpellAtIndex(0);
        var inputText = String.format("L%d", inputSpellData.getLevel());
        var inputColor = inputSpellData.getSpell().getRarity(inputSpellData.getLevel()).getDisplayName().getStyle().getColor().getValue();

        var outputSpellData = outputScroll.getSpellAtIndex(0);
        var outputText = String.format("L%d", outputSpellData.getLevel());
        var outputColor = outputSpellData.getSpell().getRarity(outputSpellData.getLevel()).getDisplayName().getStyle().getColor().getValue();

        int y = (getHeight() / 2) + (paddingBottom / 2) + (minecraft.font.lineHeight / 2) - 4;

        //Left Item
        int x = 3;
        guiGraphics.text(minecraft.font, inputText, x, y, inputColor);

        //Right Item
        x += 50;
        guiGraphics.text(minecraft.font, inputText, x, y, inputColor);

        //Output Item
        int outputWidth = minecraft.font.width(outputText);
        guiGraphics.text(minecraft.font, outputText, getWidth() - (outputWidth + 3), y, outputColor);
    }
}
