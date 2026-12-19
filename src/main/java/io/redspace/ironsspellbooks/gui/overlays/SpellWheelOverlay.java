package io.redspace.ironsspellbooks.gui.overlays;

import net.minecraft.client.renderer.RenderPipelines;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.config.ClientConfigs;
import io.redspace.ironsspellbooks.player.ClientMagicData;
import io.redspace.ironsspellbooks.util.TooltipsUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.neoforged.neoforge.client.gui.GuiLayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec2;
import org.joml.Vector4f;

public class SpellWheelOverlay implements GuiLayer {
    public static SpellWheelOverlay instance = new SpellWheelOverlay();

    public final static Identifier TEXTURE = Identifier.fromNamespaceAndPath(IronsSpellbooks.MODID, "textures/gui/icons.png");

    private final Vector4f lineColor = new Vector4f(1f, .85f, .7f, 1f);
    private final Vector4f radialButtonColor = new Vector4f(.04f, .03f, .01f, .6f);
    private final Vector4f highlightColor = new Vector4f(.8f, .7f, .55f, .7f);

    private final float ringInnerEdge = 20;
    private float ringOuterEdge = 80;
    private final float ringOuterEdgeMax = 80;
    private final float ringOuterEdgeMin = 65;

    public boolean active;
    private int wheelSelection;

    public void open() {
        if (ClientMagicData.getSpellSelectionManager().getAllSpells().isEmpty()) {
            return;
        }
        active = true;
        wheelSelection = -1;
        Minecraft.getInstance().mouseHandler.releaseMouse();

    }

    public void close() {
        active = false;

        if (wheelSelection >= 0) {
            ClientMagicData.getSpellSelectionManager().makeSelection(wheelSelection);
        }

        Minecraft.getInstance().mouseHandler.grabMouse();
    }

    public void render(GuiGraphicsExtractor guiHelper, DeltaTracker deltaTracker) {
        if (ScreenEffectsOverlay.inscriptionTableOpen) return;
        if (Minecraft.getInstance().player == null || Minecraft.getInstance().player.isSpectator() || !active) {
            return;
        }
        var screenWidth = guiHelper.guiWidth();
        var screenHeight = guiHelper.guiHeight();

        var minecraft = Minecraft.getInstance();
        Player player = minecraft.player;

        if (player == null || minecraft.mouseHandler.isMouseGrabbed()) {
            close();
            return;
        }

        var swsm = ClientMagicData.getSpellSelectionManager();
        int totalSpellsAvailable = swsm.getSpellCount();

        if (totalSpellsAvailable <= 0) {
            close();
            return;
        }
        var poseStack = guiHelper.pose();
        poseStack.pushMatrix();
        float guiScale = 1f;
        if (ClientConfigs.SPELL_WHEEL_CONSISTENT_SIZE.get()) {
            float invertedGuiScaleFactor = (float) (1 / minecraft.getWindow().getGuiScale());
            float physicalScaleFactor = Math.min(minecraft.getWindow().getScreenWidth() / 1920f, minecraft.getWindow().getScreenHeight() / 1080f);
            guiScale = invertedGuiScaleFactor * physicalScaleFactor * 3 * ClientConfigs.SPELL_WHEEL_SCALE.get().floatValue();
        }
        int centerX = screenWidth / 2;
        int centerY = screenHeight / 2;
        poseStack.translate(centerX, centerY);
        poseStack.scale(new org.joml.Vector2f(guiScale, guiScale));
        centerX = 0;
        centerY = 0;


        Vec2 screenCenter = new Vec2(minecraft.getWindow().getScreenWidth() * .5f, minecraft.getWindow().getScreenHeight() * .5f);
        Vec2 mousePos = new Vec2((float) minecraft.mouseHandler.xpos(), (float) minecraft.mouseHandler.ypos());
        double radiansPerSpell = Math.toRadians(360 / (float) totalSpellsAvailable);

        float mouseRotation = (Utils.getAngle(mousePos, screenCenter) + 1.570f + (float) radiansPerSpell * .5f) % 6.283f;

        wheelSelection = (int) Mth.clamp(mouseRotation / radiansPerSpell, 0, totalSpellsAvailable - 1);
        if (mousePos.distanceToSqr(screenCenter) < ringOuterEdgeMin * ringOuterEdgeMin) {
            wheelSelection = Math.max(0, swsm.getSelectionIndex());
        }

        guiHelper.fill(0, 0, screenWidth, screenHeight, 0);
        //RenderSystem.enableBlend();
        //RenderSystem.defaultBlendFunc();
        //final Tesselator tesselator = Tesselator.getInstance();
        //final BufferBuilder buffer = tesselator.getBuilder();
        //buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

        drawRadialBackgrounds(guiHelper, centerX, centerY, wheelSelection);
        drawDividingLines(guiHelper, centerX, centerY);

        //tesselator.end();
        //RenderSystem.disableBlend();

        //Text background
        var selectedSpell = swsm.getSpellData(wheelSelection);
        var spellLevel = selectedSpell.getSpell().getLevelFor(selectedSpell.getLevel(), player);
        var font = Minecraft.getInstance().font;
        var info = selectedSpell.getSpell().getUniqueInfo(spellLevel, minecraft.player);
        int textHeight = Math.max(3, info.size()) * font.lineHeight + 5;
        int textCenterMargin = 5;
        int textTitleMargin = 5;
        var spell = selectedSpell.getSpell();
        var title = spell.getDisplayName(minecraft.player).withStyle(Style.EMPTY.withUnderlined(true));
        var level = Component.translatable("ui.irons_spellbooks.level", TooltipsUtils.getLevelComponenet(selectedSpell, player).withStyle(spell.getRarity(spellLevel).getDisplayName().getStyle()));
        var mana = Component.translatable("ui.irons_spellbooks.mana_cost", selectedSpell.getSpell().getManaCost(spellLevel)).withStyle(ChatFormatting.AQUA);
        var cooldownTicks = MagicManager.getEffectiveSpellCooldown(spell, player, swsm.getSpellSlot(wheelSelection).getCastSource());
        var cooldownTime = Component.translatable("tooltip.irons_spellbooks.cooldown_length_seconds", Utils.timeFromTicks(cooldownTicks, 2)).withStyle(ChatFormatting.YELLOW);

        // Text background intentionally omitted: legacy 1.21 quad collapsed to a vertical artifact in 26.3.
        guiHelper.text(font, title, (int) (centerX - font.width(title) / 2), (int) (centerY - (ringOuterEdge + textHeight)), 0xFFFFFFFF, true);
        int infoHeight = (int) (centerY - (ringOuterEdge + textHeight) + font.lineHeight + textTitleMargin);
        guiHelper.text(font, level, (int) (centerX - font.width(level) - textCenterMargin), infoHeight, 0xFFFFFFFF, true);
        if (spell.getManaCost(spellLevel) > 0) {
            infoHeight += font.lineHeight;
            guiHelper.text(font, mana, (int) (centerX - font.width(mana) - textCenterMargin), infoHeight, 0xFFFFFFFF, true);
        }
        if (cooldownTicks > 0) {
            infoHeight += font.lineHeight;
            guiHelper.text(font, cooldownTime, (int) (centerX - font.width(cooldownTime) - textCenterMargin), infoHeight, 0xFFFFFFFF, true);
        }

        for (int i = 0; i < info.size(); i++) {
            var line = info.get(i);
            guiHelper.text(font, line, (int) (centerX + textCenterMargin), (int) (centerY - (ringOuterEdgeMax + textHeight) + font.lineHeight * (i + 1) + textTitleMargin), 0xFF3BE33B, true);
        }

        //Spell Icons
        float scale = Mth.lerp(totalSpellsAvailable / 15f, 2, 1.25f) * .65f;
        double radius = 3 / scale * (ringInnerEdge + ringInnerEdge) * .5 * (.85f + .25f * (totalSpellsAvailable / 15f));
        Vec2[] locations = new Vec2[totalSpellsAvailable];
        for (int i = 0; i < locations.length; i++) {
            locations[i] = new Vec2((float) (Math.sin(radiansPerSpell * i) * radius), (float) (-Math.cos(radiansPerSpell * i) * radius));
        }
        for (int i = 0; i < locations.length; i++) {
            var currentSpell = swsm.getSpellData(i);
            if (currentSpell != null) {
                var texture = currentSpell.getSpell().getSpellIconResource();
                poseStack.pushMatrix();
                poseStack.translate(centerX, centerY);
                poseStack.scale(new org.joml.Vector2f(scale, scale));

                //Icon
                int iconWidth = 16 / 2;
                int borderWidth = 32 / 2;
                int cdWidth = 16 / 2;
                guiHelper.blit(RenderPipelines.GUI_TEXTURED, texture, (int) locations[i].x - iconWidth, (int) locations[i].y - iconWidth, 0, 0, 16, 16, 16, 16);
                /*
                Border
                 */
                guiHelper.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, (int) locations[i].x - borderWidth, (int) locations[i].y - borderWidth, swsm.getSelectionIndex() == i ? 32 : 0, 106, 32, 32, 256, 256);
                /*
                Cooldown
                 */
                float f = ClientMagicData.getCooldownPercent(currentSpell.getSpell());
                if (f > 0) {
                    int pixels = (int) (16 * f + 1f);
                    guiHelper.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, (int) locations[i].x - cdWidth, (int) locations[i].y + cdWidth - pixels, 47, 87, 16, pixels, 256, 256);
                }
                poseStack.popMatrix();
            }
        }


        poseStack.popMatrix();
    }

    private void submitWheelQuad(GuiGraphicsExtractor gui, float[] xy, int[] colors) {
        var state = ((io.redspace.ironsspellbooks.mixin.GuiGraphicsExtractorAccessor) gui).irons_spellbooks$getGuiRenderState();
        state.addGuiElement(new SpellWheelQuadRenderState(gui.pose(), xy, colors));
    }

    private int wheelColor(Vector4f color, float alpha) {
        int a = Mth.clamp((int) (alpha * 255), 0, 255);
        int r = Mth.clamp((int) (color.x() * 255), 0, 255);
        int g = Mth.clamp((int) (color.y() * 255), 0, 255);
        int b = Mth.clamp((int) (color.z() * 255), 0, 255);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private void drawTextBackground(GuiGraphicsExtractor gui, float centerX, float centerY, float textYOffset, int textCenterMargin, int textHeight) {
        centerY = centerY - textYOffset - 2;
        int heightMax = textHeight / 2 + 4;
        int heightMin = 0;
        int widthMin = -1;
        int widthMax = 1;
        int opaque = wheelColor(radialButtonColor, radialButtonColor.w());
        int transparent = wheelColor(radialButtonColor, 0);
        submitWheelQuad(gui, new float[]{
                centerX + widthMin, centerY + heightMin + heightMax,
                centerX + widthMin, centerY + heightMax + heightMax,
                centerX + widthMax, centerY + heightMax + heightMax,
                centerX + widthMax, centerY + heightMin + heightMax
        }, new int[]{opaque, transparent, transparent, opaque});
        submitWheelQuad(gui, new float[]{
                centerX + widthMin, centerY + heightMin,
                centerX + widthMin, centerY + heightMax,
                centerX + widthMax, centerY + heightMax,
                centerX + widthMax, centerY + heightMin
        }, new int[]{transparent, opaque, opaque, transparent});
    }

    /** Original 1.21 wheel geometry, submitted as real per-vertex quads to the 26.3 GUI queue. */
    private void drawRadialBackgrounds(GuiGraphicsExtractor gui, float centerX, float centerY, int selectedSpellIndex) {
        float quarterCircle = Mth.HALF_PI;
        int totalSpellsAvailable = ClientMagicData.getSpellSelectionManager().getSpellCount();
        int segments = totalSpellsAvailable < 6
                ? (totalSpellsAvailable % 2 == 1 ? 15 : 12)
                : totalSpellsAvailable * 2;
        float radiansPerObject = 2 * Mth.PI / segments;
        float radiansPerSpell = 2 * Mth.PI / totalSpellsAvailable;
        ringOuterEdge = Math.max(ringOuterEdgeMin, ringOuterEdgeMax);

        for (int i = 0; i < segments; i++) {
            float begin = i * radiansPerObject - (quarterCircle + radiansPerSpell / 2);
            float end = (i + 1) * radiansPerObject - (quarterCircle + radiansPerSpell / 2);
            float x1Inner = Mth.cos(begin) * ringInnerEdge;
            float x2Inner = Mth.cos(end) * ringInnerEdge;
            float y1Inner = Mth.sin(begin) * ringInnerEdge;
            float y2Inner = Mth.sin(end) * ringInnerEdge;
            float x1Outer = Mth.cos(begin) * ringOuterEdge;
            float x2Outer = Mth.cos(end) * ringOuterEdge;
            float y1Outer = Mth.sin(begin) * ringOuterEdge;
            float y2Outer = Mth.sin(end) * ringOuterEdge;

            boolean highlighted = (i * totalSpellsAvailable) / segments == selectedSpellIndex;
            Vector4f fill = highlighted ? highlightColor : radialButtonColor;
            submitWheelQuad(gui, new float[]{
                    centerX + x1Inner, centerY + y1Inner,
                    centerX + x2Inner, centerY + y2Inner,
                    centerX + x2Outer, centerY + y2Outer,
                    centerX + x1Outer, centerY + y1Outer
            }, new int[]{
                    wheelColor(fill, fill.w()), wheelColor(fill, fill.w()),
                    wheelColor(fill, 0), wheelColor(fill, 0)
            });

            float categoryLineOuterEdge = ringInnerEdge + 2;
            float x1Line = Mth.cos(begin) * categoryLineOuterEdge;
            float x2Line = Mth.cos(end) * categoryLineOuterEdge;
            float y1Line = Mth.sin(begin) * categoryLineOuterEdge;
            float y2Line = Mth.sin(end) * categoryLineOuterEdge;
            int line = wheelColor(lineColor, lineColor.w());
            submitWheelQuad(gui, new float[]{
                    centerX + x1Inner, centerY + y1Inner,
                    centerX + x2Inner, centerY + y2Inner,
                    centerX + x2Line, centerY + y2Line,
                    centerX + x1Line, centerY + y1Line
            }, new int[]{line, line, line, line});
        }
    }

    private void drawDividingLines(GuiGraphicsExtractor gui, float centerX, float centerY) {
        int totalSpellsAvailable = ClientMagicData.getSpellSelectionManager().getSpellCount();
        if (totalSpellsAvailable <= 1) return;

        float quarterCircle = Mth.HALF_PI;
        float radiansPerSpell = 2 * Mth.PI / totalSpellsAvailable;
        ringOuterEdge = Math.max(ringOuterEdgeMin, ringOuterEdgeMax);
        for (int i = 0; i < totalSpellsAvailable; i++) {
            float closeWidth = 8 * Mth.DEG_TO_RAD;
            float farWidth = closeWidth / 4;
            float beginClose = i * radiansPerSpell - (quarterCircle + radiansPerSpell / 2) - (closeWidth / 4);
            float endClose = beginClose + closeWidth;
            float beginFar = i * radiansPerSpell - (quarterCircle + radiansPerSpell / 2) - (farWidth / 4);
            float endFar = beginClose + farWidth;

            float x1Inner = Mth.cos(beginClose) * ringInnerEdge;
            float x2Inner = Mth.cos(endClose) * ringInnerEdge;
            float y1Inner = Mth.sin(beginClose) * ringInnerEdge;
            float y2Inner = Mth.sin(endClose) * ringInnerEdge;
            float x1Outer = Mth.cos(beginFar) * ringOuterEdge * 1.4f;
            float x2Outer = Mth.cos(endFar) * ringOuterEdge * 1.4f;
            float y1Outer = Mth.sin(beginFar) * ringOuterEdge * 1.4f;
            float y2Outer = Mth.sin(endFar) * ringOuterEdge * 1.4f;
            int opaque = wheelColor(lineColor, lineColor.w());
            int transparent = wheelColor(lineColor, 0);
            submitWheelQuad(gui, new float[]{
                    centerX + x1Inner, centerY + y1Inner,
                    centerX + x2Inner, centerY + y2Inner,
                    centerX + x2Outer, centerY + y2Outer,
                    centerX + x1Outer, centerY + y1Outer
            }, new int[]{opaque, opaque, transparent, transparent});
        }
    }

private boolean inTriangle(final double x1, final double y1, final double x2, final double y2,
                               final double x3, final double y3, final double x, final double y) {
        final double ab = (x1 - x) * (y2 - y) - (x2 - x) * (y1 - y);
        final double bc = (x2 - x) * (y3 - y) - (x3 - x) * (y2 - y);
        final double ca = (x3 - x) * (y1 - y) - (x1 - x) * (y3 - y);
        return sign(ab) == sign(bc) && sign(bc) == sign(ca);
    }

    private int sign(final double n) {
        return n > 0 ? 1 : -1;
    }
}
