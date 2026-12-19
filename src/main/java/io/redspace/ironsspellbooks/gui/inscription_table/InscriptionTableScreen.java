package io.redspace.ironsspellbooks.gui.inscription_table;

import net.minecraft.client.renderer.RenderPipelines;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.gui.overlays.ScreenEffectsOverlay;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.api.spells.SpellData;
import io.redspace.ironsspellbooks.api.spells.SpellSlot;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.item.Scroll;
import io.redspace.ironsspellbooks.item.SpellBook;
import io.redspace.ironsspellbooks.player.ClientRenderCache;
import io.redspace.ironsspellbooks.util.TooltipsUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec2;

import java.util.ArrayList;

public class InscriptionTableScreen extends AbstractContainerScreen<InscriptionTableMenu> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(IronsSpellbooks.MODID, "textures/gui/inscription_table.png");
    //button locations
    private static final int INSCRIBE_BUTTON_X = 43;
    private static final int INSCRIBE_BUTTON_Y = 35;
    private static final int EXTRACT_BUTTON_X = 188;
    private static final int EXTRACT_BUTTON_Y = 137;
    //slot indexes (vanilla inventory has 36 slots)
    private static final int SPELLBOOK_SLOT = 36 + 0;
    private static final int SCROLL_SLOT = 36 + 1;
    private static final int EXTRACTION_SLOT = 36 + 2;
    //locations to draw spell icons
    private static final int SPELL_BG_X = 67;
    private static final int SPELL_BG_Y = 15;
    private static final int SPELL_BG_WIDTH = 95;
    private static final int SPELL_BG_HEIGHT = 57;

    private static final int LORE_PAGE_X = 176;
    private static final int LORE_PAGE_WIDTH = 80;
    private boolean isDirty;
    protected Button inscribeButton;
    //protected Button extractButton;
    private ItemStack lastSpellBookItem = ItemStack.EMPTY;
    protected ArrayList<SpellSlotInfo> spellSlots;
    private int selectedSpellIndex = -1;
    private int inscriptionErrorCode = 0;

    public InscriptionTableScreen(InscriptionTableMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 256, 166);

    }

    @Override
    protected void init() {
        ScreenEffectsOverlay.inscriptionTableOpen = true;
        super.init();
        inscribeButton = this.addWidget(
                Button.builder(CommonComponents.GUI_DONE, (p_169820_) -> this.onInscription()).bounds(0, 0, 14, 14).build()
        );
        //extractButton = this.addWidget(new Button(0, 0, 14, 14, CommonComponents.GUI_DONE, (p_169820_) -> this.removeSpell()));
        spellSlots = new ArrayList<>();
        //Ironsspellbooks.logger.debug("InscriptionTableScreen: init");
        generateSpellSlots();
    }

    @Override
    public void onClose() {
        ScreenEffectsOverlay.inscriptionTableOpen = false;
        super.onClose();
        resetSelectedSpell();
    }

@Override
    public void extractBackground(GuiGraphicsExtractor guiHelper, int mouseX, int mouseY, float partialTick) {
        guiHelper.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight, 256, 256);
    }

@Override
    public void extractContents(GuiGraphicsExtractor guiHelper, int mouseX, int mouseY, float partialTick) {
        //setTexture(TEXTURE);


        // Preserve vanilla container slots, item stacks, labels, and tooltips in 26.3.
        super.extractContents(guiHelper, mouseX, mouseY, partialTick);

        inscribeButton.active = isValidInscription() && inscriptionErrorCode == 0;
        //extractButton.active = isValidExtraction();
        renderButtons(guiHelper, mouseX, mouseY);

        if (menu.slots.get(SPELLBOOK_SLOT).getItem() != lastSpellBookItem) {
            onSpellBookSlotChanged();
            lastSpellBookItem = menu.slots.get(SPELLBOOK_SLOT).getItem();
        }


        renderSpells(guiHelper, mouseX, mouseY);
        renderLorePage(guiHelper, partialTick, mouseX, mouseY);

        //Error Message
        if (menu.slots.get(SPELLBOOK_SLOT).hasItem())
            inscriptionErrorCode = getErrorCode();
        else
            inscriptionErrorCode = 0;

        if (inscriptionErrorCode > 0) {
            //X over arrow
            guiHelper.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, leftPos + 35, topPos + 51, 0, 213, 28, 22, 256, 256);
            if (isHovering(leftPos + 35, topPos + 51, 28, 22, mouseX, mouseY)) {
                guiHelper.setTooltipForNextFrame(font, getErrorMessage(inscriptionErrorCode), mouseX, mouseY);
            }
        }
    }

    // Minecraft 26.3 still schedules an item tooltip even when its component list is empty.
    // Skip scheduling it altogether for Scroll items in this screen, regardless of slot.
    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (hoveredSlot != null && hoveredSlot.hasItem()
                && hoveredSlot.getItem().getItem() instanceof Scroll) {
            return;
        }
        super.extractTooltip(graphics, mouseX, mouseY);
    }
    private int getErrorCode() {
//        if (menu.getSpellBookSlot().getItem().getItem() instanceof SpellBook spellbook && menu.getScrollSlot().getItem().getItem() instanceof Scroll scroll) {
//            var scrollContainer = ISpellContainer.get(menu.getScrollSlot().getItem());
//            var spellSlot = scrollContainer.getSpellAtIndex(0);
//            if (spellbook.getRarity().compareRarity(spellSlot.getSpell().getRarity(spellSlot.getLevel())) < 0)
//                return 1;
//        }
        return 0;
    }

    private Component getErrorMessage(int code) {
        if (code == 1)
            return Component.translatable("ui.irons_spellbooks.inscription_table_rarity_error");
        else
            return Component.empty();
    }

    private void renderSpells(GuiGraphicsExtractor guiHelper, int mouseX, int mouseY) {
        if (isDirty) {
            generateSpellSlots();
        }
        Vec2 center = new Vec2(SPELL_BG_X + leftPos + SPELL_BG_WIDTH / 2, SPELL_BG_Y + topPos + SPELL_BG_HEIGHT / 2);

        for (int i = 0; i < spellSlots.size(); i++) {
            var spellSlot = spellSlots.get(i).button;
            var pos = spellSlots.get(i).relativePosition.add(center);
            spellSlot.setX((int) pos.x);
            spellSlot.setY((int) pos.y);
            renderSpellSlot(guiHelper, pos, mouseX, mouseY, i, spellSlots.get(i));
            //spellSlot.render(poseStack,mouseX,mouseY,1f);
        }

    }

    private void renderButtons(GuiGraphicsExtractor guiHelper, int mouseX, int mouseY) {
        //
        //  Rendering inscription Button
        //
        inscribeButton.setX(leftPos + INSCRIBE_BUTTON_X);
        inscribeButton.setY(topPos + INSCRIBE_BUTTON_Y);
        if (inscribeButton.active) {
            if (isHovering(inscribeButton.getX(), inscribeButton.getY(), 14, 14, mouseX, mouseY)) {
                //highlighted
                guiHelper.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, inscribeButton.getX(), inscribeButton.getY(), 28, 185, 14, 14, 256, 256);
            } else {
                //regular
                guiHelper.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, inscribeButton.getX(), inscribeButton.getY(), 14, 185, 14, 14, 256, 256);
            }
        } else {
            //disabled
            guiHelper.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, inscribeButton.getX(), inscribeButton.getY(), 0, 185, 14, 14, 256, 256);
        }

    }

    private void renderSpellSlot(GuiGraphicsExtractor guiHelper, Vec2 pos, int mouseX, int mouseY, int index, SpellSlotInfo slot) {
        //setTexture(TEXTURE);
        boolean hovering = isHovering((int) pos.x, (int) pos.y, 19, 19, mouseX, mouseY);
        int iconToDraw = hovering ? 38 : slot.hasSpell() ? 19 : 0;
        guiHelper.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, (int) pos.x, (int) pos.y, iconToDraw, 166, 19, 19, 256, 256);
        if (slot.hasSpell()) {
            drawSpellIcon(guiHelper, pos, slot);
            if (hovering && !slot.spellSlot.spellData().canRemove())
                guiHelper.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, (int) pos.x, (int) pos.y, 76, 166, 19, 19, 256, 256);
        }
        if (index == selectedSpellIndex)
            guiHelper.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, (int) pos.x, (int) pos.y, 57, 166, 19, 19, 256, 256);
    }

    private void drawSpellIcon(GuiGraphicsExtractor guiHelper, Vec2 pos, SpellSlotInfo slot) {
        //setTexture(slot.containedSpell.getSpellType().getIdentifier());
        guiHelper.blit(RenderPipelines.GUI_TEXTURED, slot.spellSlot.getSpell().getSpellIconResource(), (int) pos.x + 2, (int) pos.y + 2, 0, 0, 15, 15, 16, 16);
    }

    private void renderLorePage(GuiGraphicsExtractor guiHelper, float partialTick, int mouseX, int mouseY) {
        int x = leftPos + LORE_PAGE_X;
        int y = topPos;
        int margin = 2;
        var textColor = Style.EMPTY.withColor(0x322c2a);
        var poseStack = guiHelper.pose();
        //
        // Title
        //
        // Show the spell details page for the spell currently under the cursor.
        int hoveredSpellIndex = -1;
        for (int i = 0; i < spellSlots.size(); i++) {
            Button spellButton = spellSlots.get(i).button;
            if (spellSlots.get(i).hasSpell() && isHovering(spellButton.getX(), spellButton.getY(), 19, 19, mouseX, mouseY)) {
                hoveredSpellIndex = i;
                break;
            }
        }
        int displayedSpellIndex = hoveredSpellIndex >= 0 ? hoveredSpellIndex : selectedSpellIndex;
        boolean spellSelected = displayedSpellIndex >= 0 && displayedSpellIndex < spellSlots.size() && spellSlots.get(displayedSpellIndex).hasSpell();
        ItemStack scrollStack = menu.getScrollSlot().hasItem() ? menu.getScrollSlot().getItem() : menu.getResultSlot().getItem();
        boolean scrollSelected = !spellSelected && scrollStack.getItem() instanceof Scroll && ISpellContainer.isSpellContainer(scrollStack)
                && !ISpellContainer.get(scrollStack).isEmpty();
        SpellData scrollData = scrollSelected ? ISpellContainer.get(scrollStack).getSpellAtIndex(0) : SpellData.EMPTY;
        var title = spellSelected
                ? spellSlots.get(displayedSpellIndex).spellSlot.getSpell().getDisplayName(Minecraft.getInstance().player)
                : scrollSelected ? scrollData.getSpell().getDisplayName(Minecraft.getInstance().player)
                : selectedSpellIndex < 0 ? Component.translatable("ui.irons_spellbooks.no_selection")
                : Component.translatable("ui.irons_spellbooks.empty_slot");
        //font.textWithWordWrap(title.withStyle(ChatFormatting.UNDERLINE).withStyle(textColor), titleX, titleY, LORE_PAGE_WIDTH, 0xFFFFFF);

        var titleLines = font.split(title.withStyle(ChatFormatting.UNDERLINE).withStyle(textColor), LORE_PAGE_WIDTH);
        int titleY = topPos + 23;

        for (FormattedCharSequence line : titleLines) {
            int titleWidth = font.width(line);
            int titleX = x + (LORE_PAGE_WIDTH - titleWidth) / 2;
            guiHelper.text(font, line, titleX, titleY, 0xFF322C2A, false);

            //increment y for next line
            titleY += font.lineHeight;
        }
        var titleHeight = font.wordWrapHeight(title.withStyle(ChatFormatting.UNDERLINE).withStyle(textColor), LORE_PAGE_WIDTH);
        int descLine = /*y + titleHeight + font.lineHeight*/titleY + 4;

        if (!spellSelected && !scrollSelected) {
            return;
        }
        //good orange color: 0xe2701b
        //okay green color: 0x30bf30
        //good mana color:0x448fff)
        //var colorLevel = Style.EMPTY.withColor(ChatFormatting.LIGHT_PURPLE);
        var spell = spellSelected ? spellSlots.get(displayedSpellIndex).spellSlot.getSpell() : scrollData.getSpell();
        float textScale = 0.85f;

        // Keep the spell icon inside the parchment page instead of showing a floating tooltip.
        guiHelper.blit(RenderPipelines.GUI_TEXTURED, spell.getSpellIconResource(), x + (LORE_PAGE_WIDTH - 16) / 2, topPos + 4, 0, 0, 16, 16, 16, 16);
        int descriptionWidth = (int) Math.ceil((LORE_PAGE_WIDTH - margin * 2) / textScale);
        poseStack.pushMatrix();
        poseStack.translate(x + margin, descLine);
        poseStack.scale(new org.joml.Vector2f(textScale, textScale));
        // The Inscription Table page is a spell reference: icon, name and full guide.
        // Do not append stat rows after the guide, because long descriptions fill this page.
        var localPlayer = Minecraft.getInstance().player;
        if (localPlayer == null || !spell.obfuscateStats(localPlayer)) {
            Component description = Component.translatable(spell.getComponentId() + ".guide");
            guiHelper.textWithWordWrap(font, description, 0, 0,
                    descriptionWidth, 0xFF4B4038, false);
        }
        poseStack.popMatrix();
        return;


        //
    }

    private void drawTextWithShadow(Font font, GuiGraphicsExtractor guiHelper, Component text, int x, int y, int color, float scale) {
        x /= scale;
        y /= scale;
        guiHelper.text(font, text, x, y, color | 0xFF000000);
    }

    private int drawText(Font font, GuiGraphicsExtractor guiHelper, Component text, int x, int y, int color, float scale) {
        x /= scale;
        y /= scale;
        guiHelper.textWithWordWrap(font, text, x, y, LORE_PAGE_WIDTH, color | 0xFF000000);
        return font.wordWrapHeight(text, LORE_PAGE_WIDTH);

    }

    private int drawStatText(Font font, GuiGraphicsExtractor guiHelper, int x, int y, String translationKey, Style textStyle, MutableComponent stat, Style statStyle, float scale) {
//        x /= scale;
//        y /= scale;
        return drawText(font, guiHelper, Component.translatable(translationKey, stat.withStyle(statStyle)).withStyle(textStyle), x, y, 0xFFFFFF, scale);
    }

    private void generateSpellSlots() {
        /*
         Reset Per-Book info
         */
        for (SpellSlotInfo s : spellSlots)
            removeWidget(s.button);
        spellSlots.clear();
        if (!isSpellBookSlotted())
            return;

        var spellBookSlot = menu.slots.get(SPELLBOOK_SLOT);
        var spellBookItemStack = spellBookSlot.getItem();

        var spellBookContainer = ISpellContainer.get(spellBookItemStack);
        if (spellBookContainer == null) {
            return;
        }

        var storedSpells = spellBookContainer.getAllSpells();
        int spellCount = spellBookContainer.getMaxSpellCount();
        if (spellCount > 15) {
            spellCount = 15;
        }
        if (spellCount <= 0) {
            return;
        }
        /*
         Calculate and save spell slot positions on the screen
         */
        int boxSize = 19;
        int[] rowCounts = ClientRenderCache.getRowCounts(spellCount);
        int[] row1 = new int[rowCounts[0]];
        int[] row2 = new int[rowCounts[1]];
        int[] row3 = new int[rowCounts[2]];

        int[] rowWidth = {
                boxSize * row1.length,
                boxSize * row2.length,
                boxSize * row3.length
        };
        int[] rowHeight = {
                row1.length > 0 ? boxSize : 0,
                row2.length > 0 ? boxSize : 0,
                row3.length > 0 ? boxSize : 0
        };

        int overallHeight = rowHeight[0] + rowHeight[1] + rowHeight[2];


        int[][] display = {row1, row2, row3};
        int index = 0;
        for (int row = 0; row < display.length; row++) {
            for (int column = 0; column < display[row].length; column++) {
                int offset = -rowWidth[row] / 2;
                Vec2 location = new Vec2(offset + column * boxSize, (row) * boxSize - (overallHeight / 2));
                location.add(-9);
                int temp_index = index;
                spellSlots.add(new SpellSlotInfo(storedSpells[index],
                        location,
                        this.addWidget(
                                Button.builder(Component.translatable(temp_index + ""), (p_169820_) -> this.setSelectedIndex(temp_index)).pos((int) location.x, (int) location.y).size(boxSize, boxSize).build()
                        )
                ));
                index++;
            }
        }
        /*
         Unflag as Dirty
         */
        isDirty = false;
    }

    private void onSpellBookSlotChanged() {
        isDirty = true;
        var spellBookStack = menu.slots.get(SPELLBOOK_SLOT).getItem();
        if (spellBookStack.getItem() instanceof SpellBook) {
            var spellBookContainer = ISpellContainer.get(spellBookStack);
            if (spellBookContainer.getMaxSpellCount() <= selectedSpellIndex) {
                resetSelectedSpell();
            }
        } else {
            resetSelectedSpell();
        }
    }

    private void onInscription() {
        //
        //  Called when inscription button clicked
        //

        if (menu.getSpellBookSlot().getItem().getItem() instanceof SpellBook spellBook && menu.getScrollSlot().getItem().getItem() instanceof Scroll scroll) {

            //  Is the spell book bricked?
            if (spellSlots.isEmpty())
                return;

            var scrollContainer = ISpellContainer.get(menu.getScrollSlot().getItem());
            var scrollSlot = scrollContainer.getSpellAtIndex(0);

            //  Quick inscribe
            if (selectedSpellIndex < 0 || spellSlots.get(selectedSpellIndex).hasSpell()) {
                for (int i = selectedSpellIndex + 1; i < spellSlots.size(); i++) {
                    if (!spellSlots.get(i).hasSpell()) {
                        setSelectedIndex(i);
                        break;
                    }
                }
            }

            //sanitize
            setSelectedIndex(Mth.clamp(selectedSpellIndex, 0, spellSlots.size() - 1));

            //  Is this slot already taken?
            if (spellSlots.get(selectedSpellIndex).hasSpell()) {
                return;
            }

            //
            //  Good to inscribe
            //

            isDirty = true;
//            Messages.sendToServer(new ServerboundInscribeSpell(menu.blockEntity.getBlockPos(), selectedSpellIndex));
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, 1.0F));
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, -1);
        }


    }

    private void setSelectedIndex(int index) {
        selectedSpellIndex = index;
        this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, index);

//        Messages.sendToServer(new ServerboundInscriptionTableSelectSpell(this.menu.blockEntity.getBlockPos(), selectedSpellIndex));
    }

    private void resetSelectedSpell() {
        setSelectedIndex(-1);
    }

    private boolean isValidInscription() {
        return isSpellBookSlotted() && isScrollSlotted();
    }

    private boolean isValidExtraction() {
        return selectedSpellIndex >= 0 && spellSlots.get(selectedSpellIndex).hasSpell() && !menu.slots.get(EXTRACTION_SLOT).hasItem();
    }

    private boolean isSpellBookSlotted() {
        return menu.slots.get(SPELLBOOK_SLOT).getItem().getItem() instanceof SpellBook;
    }

    private boolean isScrollSlotted() {
        //is "hasItem" necessary? at what point does null break this?
        return menu.slots.get(SCROLL_SLOT).hasItem() && menu.slots.get(SCROLL_SLOT).getItem().getItem() instanceof Scroll;
    }

    private boolean isHovering(int x, int y, int width, int height, int mouseX, int mouseY) {
        return mouseX >= x && mouseY >= y && mouseX < x + width && mouseY < y + height;
    }

    private final int[][] LAYOUT = ClientRenderCache.SPELL_LAYOUT;

    private static class SpellSlotInfo {
        public SpellSlot spellSlot;
        public Vec2 relativePosition;
        public Button button;

        SpellSlotInfo(SpellSlot spellSlot, Vec2 relativePosition, Button button) {
            this.spellSlot = spellSlot;
            this.relativePosition = relativePosition;
            this.button = button;
        }

        public boolean hasSpell() {
            return spellSlot != null && !spellSlot.spellData().equals(SpellData.EMPTY);
        }
    }

}
