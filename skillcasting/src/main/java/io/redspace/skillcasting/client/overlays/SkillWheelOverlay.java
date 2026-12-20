package io.redspace.skillcasting.client.overlays;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.redspace.skillcasting.Skillcasting;
import io.redspace.skillcasting.config.SkillcastingClientConfig;
import io.redspace.skillcasting.data.AbstractSkill;
import io.redspace.skillcasting.data.CastContext;
import io.redspace.skillcasting.data.SkillcastingData;
import io.redspace.skillcasting.data.cast.CasterRef;
import io.redspace.skillcasting.data.selection.SkillSelectionManager;
import io.redspace.skillcasting.data.skill.SkillData;
import io.redspace.skillcasting.data.skill.SkillWheelInfo;
import io.redspace.skillcasting.lifecycle.SkillcastingManager;
import io.redspace.skillcasting.registry.SkillRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec2;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.jetbrains.annotations.Nullable;

public final class SkillWheelOverlay implements LayeredDraw.Layer {
    public static SkillWheelOverlay instance = new SkillWheelOverlay();

    public static final ResourceLocation TEXTURE = Skillcasting.id("textures/gui/icons.png");

    private final Vector4f lineColor = new Vector4f(1f, .85f, .7f, 1f);
    private final Vector4f radialButtonColor = new Vector4f(.04f, .03f, .01f, .6f);
    private final Vector4f highlightColor = new Vector4f(.8f, .7f, .55f, .7f);

    private final float ringInnerEdge = 20;
    private float ringOuterEdge = 80;
    private final float ringOuterEdgeMax = 80;
    private final float ringOuterEdgeMin = 65;

    public boolean active;
    private int wheelSelection;
    @Nullable
    private SkillSelectionManager.SelectionOption infoOption;
    @Nullable
    private SkillWheelInfo info;

    public void open() {
        if (SkillcastingData.get(Minecraft.getInstance().player).selectionManager().isEmpty()) {
            return;
        }
        active = true;
        wheelSelection = -1;
        infoOption = null;
        info = null;
        Minecraft.getInstance().mouseHandler.releaseMouse();
    }

    public void close() {
        active = false;

        Player player = Minecraft.getInstance().player;
        if (player != null && wheelSelection >= 0) {
            SkillcastingData.get(player).selectionManager().makeSelection(wheelSelection);
        }

        Minecraft.getInstance().mouseHandler.grabMouse();
    }

    @Override
    public void render(GuiGraphics guiHelper, DeltaTracker deltaTracker) {
        if (Minecraft.getInstance().options.hideGui || Minecraft.getInstance().player.isSpectator()) {
            return;
        }
        var screenWidth = guiHelper.guiWidth();
        var screenHeight = guiHelper.guiHeight();
        if (!active) {
            return;
        }

        var minecraft = Minecraft.getInstance();
        Player player = minecraft.player;

        if (player == null || minecraft.screen != null || minecraft.mouseHandler.isMouseGrabbed()) {
            close();
            return;
        }

        SkillcastingData data = SkillcastingData.get(player);
        SkillSelectionManager manager = data.selectionManager();
        int totalSkillsAvailable = manager.getSkillCount();

        if (totalSkillsAvailable <= 0) {
            close();
            return;
        }
        PoseStack poseStack = guiHelper.pose();
        poseStack.pushPose();
        float guiScale = 1f;
        if (SkillcastingClientConfig.SKILL_WHEEL_IGNORE_GUI_SCALE.get()) {
            float invertedGuiScaleFactor = (float) (1 / minecraft.getWindow().getGuiScale());
            float physicalScaleFactor = Math.min(minecraft.getWindow().getScreenWidth() / 1920f, minecraft.getWindow().getScreenHeight() / 1080f);
            guiScale = invertedGuiScaleFactor * physicalScaleFactor * 3 * SkillcastingClientConfig.SKILL_WHEEL_SCALE.get().floatValue();
        }
        poseStack.translate(screenWidth / 2f, screenHeight / 2f, 0);
        poseStack.scale(guiScale, guiScale, 1);
        int centerX = 0;
        int centerY = 0;

        Vec2 screenCenter = new Vec2(minecraft.getWindow().getScreenWidth() * .5f, minecraft.getWindow().getScreenHeight() * .5f);
        Vec2 mousePos = new Vec2((float) minecraft.mouseHandler.xpos(), (float) minecraft.mouseHandler.ypos());
        double radiansPerSkill = Math.toRadians(360 / (float) totalSkillsAvailable);

        float mouseRotation = (getAngle(mousePos, screenCenter) + 1.570f + (float) radiansPerSkill * .5f) % 6.283f;

        wheelSelection = (int) Mth.clamp(mouseRotation / radiansPerSkill, 0, totalSkillsAvailable - 1);
        if (mousePos.distanceToSqr(screenCenter) < ringOuterEdgeMin * ringOuterEdgeMin) {
            // do not make selection from interior of wheel
            wheelSelection = Math.max(0, manager.getSelectionIndex());
        }

        guiHelper.fill(0, 0, screenWidth, screenHeight, 0);
        drawRadialBackgrounds(guiHelper, centerX, centerY, totalSkillsAvailable, wheelSelection);
        drawDividingLines(guiHelper, centerX, centerY, totalSkillsAvailable);

        //Text Tooltip and Background
        SkillSelectionManager.SelectionOption selectionOption = manager.getOptionAt(wheelSelection);
        AbstractSkill selectedSkill = selectionOption == null ? null : selectionOption.getSkill();
        if (selectedSkill != null) {
            if (!selectionOption.equals(infoOption)) {
                CastContext castContext = SkillcastingManager.buildCastContext(CasterRef.entity(player),
                        SkillRegistry.holder(selectedSkill),
                        selectionOption.getLevel(),
                        selectionOption.castSource());
                info = selectedSkill.buildSkillWheelInfo(castContext, selectionOption);
                infoOption = selectionOption;
            }
            Font font = Minecraft.getInstance().font;
            int textHeight = Math.max(2, Math.max(info.leftText().size(), info.rightText().size())) * font.lineHeight + 5;
            int textCenterMargin = 5;
            int textTitleMargin = 5;
            MutableComponent title = selectedSkill.getDisplayName(player).withStyle(ChatFormatting.UNDERLINE);

            drawTextBackground(guiHelper, centerX, centerY, ringOuterEdge + textHeight - textTitleMargin - font.lineHeight, textCenterMargin, textHeight);
            guiHelper.drawString(font, title, centerX - font.width(title) / 2, (int) (centerY - (ringOuterEdge + textHeight)), 0xFFFFFF, true);
            for (int i = 0; i < info.leftText().size(); i++) {
                var line = info.leftText().get(i);
                guiHelper.drawString(font, line, centerX - font.width(line) - textCenterMargin, (int) (centerY - (ringOuterEdgeMax + textHeight) + font.lineHeight * (i + 1) + textTitleMargin), 0xFFFFFF, true);
            }
            for (int i = 0; i < info.rightText().size(); i++) {
                var line = info.rightText().get(i);
                guiHelper.drawString(font, line, centerX + textCenterMargin, (int) (centerY - (ringOuterEdgeMax + textHeight) + font.lineHeight * (i + 1) + textTitleMargin), 0xFFFFFF, true);
            }
        }

        // Skill Icons
        float scale = Mth.lerp(totalSkillsAvailable / 15f, 2, 1.25f) * .65f;
        double radius = 3 / scale * (ringInnerEdge + ringInnerEdge) * .5 * (.85f + .25f * (totalSkillsAvailable / 15f));
        Vec2[] locations = new Vec2[totalSkillsAvailable];
        for (int i = 0; i < locations.length; i++) {
            locations[i] = new Vec2((float) (Math.sin(radiansPerSkill * i) * radius), (float) (-Math.cos(radiansPerSkill * i) * radius));
        }
        for (int i = 0; i < locations.length; i++) {
            SkillData skillData = manager.getSkillData(i);
            AbstractSkill skill = skillData == null ? null : skillData.getSkill();
            if (skill != null) {
                var texture = skill.getIconLocation();
                poseStack.pushPose();
                poseStack.translate(centerX, centerY, 0);
                poseStack.scale(scale, scale, scale);

                int iconWidth = 16 / 2;
                int borderWidth = 32 / 2;
                int cdWidth = 16 / 2;
                guiHelper.blit(texture, (int) locations[i].x - iconWidth, (int) locations[i].y - iconWidth, 0, 0, 16, 16, 16, 16);
                guiHelper.blit(TEXTURE, (int) locations[i].x - borderWidth, (int) locations[i].y - borderWidth, manager.getSelectionIndex() == i ? 32 : 0, 106, 32, 32);
                float f = data.cooldowns().getCooldownPercent(skill);
                if (f > 0) {
                    RenderSystem.enableBlend();
                    int pixels = (int) (16 * f + 1f);
                    guiHelper.blit(TEXTURE, (int) locations[i].x - cdWidth, (int) locations[i].y + cdWidth - pixels, 47, 87, 16, pixels);
                }
                poseStack.popPose();
            }
        }


        poseStack.popPose();
    }

    private void drawTextBackground(GuiGraphics guiHelper, float centerX, float centerY, float textYOffset, int textCenterMargin, int textHeight) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        centerY = centerY - textYOffset - 2;
        int heightMax = textHeight / 2 + 4;
        int heightMin = 0;
        int widthMax = 70;
        int widthMin = 0;

        widthMin = -1;
        widthMax = 1;

        final VertexConsumer vertexConsumer = guiHelper.bufferSource().getBuffer(RenderType.gui());
        Matrix4f m = guiHelper.pose().last().pose();
        vertexConsumer.addVertex(m, centerX + widthMin, centerY + heightMin + heightMax, 0f).setColor(radialButtonColor.x(), radialButtonColor.y(), radialButtonColor.z(), radialButtonColor.w());
        vertexConsumer.addVertex(m, centerX + widthMin, centerY + heightMax + heightMax, 0f).setColor(radialButtonColor.x(), radialButtonColor.y(), radialButtonColor.z(), 0);
        vertexConsumer.addVertex(m, centerX + widthMax, centerY + heightMax + heightMax, 0f).setColor(radialButtonColor.x(), radialButtonColor.y(), radialButtonColor.z(), 0);
        vertexConsumer.addVertex(m, centerX + widthMax, centerY + heightMin + heightMax, 0f).setColor(radialButtonColor.x(), radialButtonColor.y(), radialButtonColor.z(), radialButtonColor.w());
        vertexConsumer.addVertex(m, centerX + widthMin, centerY + heightMin, 0f).setColor(radialButtonColor.x(), radialButtonColor.y(), radialButtonColor.z(), 0);
        vertexConsumer.addVertex(m, centerX + widthMin, centerY + heightMax, 0f).setColor(radialButtonColor.x(), radialButtonColor.y(), radialButtonColor.z(), radialButtonColor.w());
        vertexConsumer.addVertex(m, centerX + widthMax, centerY + heightMax, 0f).setColor(radialButtonColor.x(), radialButtonColor.y(), radialButtonColor.z(), radialButtonColor.w());
        vertexConsumer.addVertex(m, centerX + widthMax, centerY + heightMin, 0f).setColor(radialButtonColor.x(), radialButtonColor.y(), radialButtonColor.z(), 0);
        RenderSystem.disableBlend();
    }

    private void drawRadialBackgrounds(GuiGraphics guiGraphics, float centerX, float centerY, int skillsAvailable, int selectedSkillIndex) {
        float quarterCircle = Mth.HALF_PI;
        int segments;
        if (skillsAvailable < 6) {
            segments = skillsAvailable % 2 == 1 ? 15 : 12;
        } else {
            segments = skillsAvailable * 2;
        }
        float radiansPerObject = 2 * Mth.PI / segments;
        float radiansPerSkill = 2 * Mth.PI / skillsAvailable;
        ringOuterEdge = Math.max(ringOuterEdgeMin, ringOuterEdgeMax);
        for (int i = 0; i < segments; i++) {
            final float beginRadians = i * radiansPerObject - (quarterCircle + (radiansPerSkill / 2));
            final float endRadians = (i + 1) * radiansPerObject - (quarterCircle + (radiansPerSkill / 2));

            final float x1m1 = Mth.cos(beginRadians) * ringInnerEdge;
            final float x2m1 = Mth.cos(endRadians) * ringInnerEdge;
            final float y1m1 = Mth.sin(beginRadians) * ringInnerEdge;
            final float y2m1 = Mth.sin(endRadians) * ringInnerEdge;

            final float x1m2 = Mth.cos(beginRadians) * ringOuterEdge;
            final float x2m2 = Mth.cos(endRadians) * ringOuterEdge;
            final float y1m2 = Mth.sin(beginRadians) * ringOuterEdge;
            final float y2m2 = Mth.sin(endRadians) * ringOuterEdge;

            boolean isHighlighted = (i * skillsAvailable) / segments == selectedSkillIndex;

            Vector4f color = radialButtonColor;
            if (isHighlighted) color = highlightColor;

            final VertexConsumer vertexConsumer = guiGraphics.bufferSource().getBuffer(RenderType.gui());
            final Matrix4f m = guiGraphics.pose().last().pose();

            vertexConsumer.addVertex(m, centerX + x1m1, centerY + y1m1, 0).setColor(color.x(), color.y(), color.z(), color.w());
            vertexConsumer.addVertex(m, centerX + x2m1, centerY + y2m1, 0).setColor(color.x(), color.y(), color.z(), color.w());
            vertexConsumer.addVertex(m, centerX + x2m2, centerY + y2m2, 0).setColor(color.x(), color.y(), color.z(), 0);
            vertexConsumer.addVertex(m, centerX + x1m2, centerY + y1m2, 0).setColor(color.x(), color.y(), color.z(), 0);

            //Category line
            color = lineColor;
            float categoryLineWidth = 2;
            final float categoryLineOuterEdge = ringInnerEdge + categoryLineWidth;

            final float x1m3 = Mth.cos(beginRadians) * categoryLineOuterEdge;
            final float x2m3 = Mth.cos(endRadians) * categoryLineOuterEdge;
            final float y1m3 = Mth.sin(beginRadians) * categoryLineOuterEdge;
            final float y2m3 = Mth.sin(endRadians) * categoryLineOuterEdge;

            vertexConsumer.addVertex(m, centerX + x1m1, centerY + y1m1, 0).setColor(color.x(), color.y(), color.z(), color.w());
            vertexConsumer.addVertex(m, centerX + x2m1, centerY + y2m1, 0).setColor(color.x(), color.y(), color.z(), color.w());
            vertexConsumer.addVertex(m, centerX + x2m3, centerY + y2m3, 0).setColor(color.x(), color.y(), color.z(), color.w());
            vertexConsumer.addVertex(m, centerX + x1m3, centerY + y1m3, 0).setColor(color.x(), color.y(), color.z(), color.w());

        }
    }

    private void drawDividingLines(GuiGraphics guiHelper, float centerX, float centerY, int skillsAvailable) {
        if (skillsAvailable <= 1)
            return;

        float quarterCircle = Mth.HALF_PI;
        float radiansPerSkill = 2 * Mth.PI / skillsAvailable;
        ringOuterEdge = Math.max(ringOuterEdgeMin, ringOuterEdgeMax);

        for (int i = 0; i < skillsAvailable; i++) {
            final float closeWidth = 8 * Mth.DEG_TO_RAD;
            final float farWidth = closeWidth / 4;
            final float beginCloseRadians = i * radiansPerSkill - (quarterCircle + (radiansPerSkill / 2)) - (closeWidth / 4);
            final float endCloseRadians = beginCloseRadians + closeWidth;
            final float beginFarRadians = i * radiansPerSkill - (quarterCircle + (radiansPerSkill / 2)) - (farWidth / 4);
            final float endFarRadians = beginCloseRadians + farWidth;

            final float x1m1 = Mth.cos(beginCloseRadians) * ringInnerEdge;
            final float x2m1 = Mth.cos(endCloseRadians) * ringInnerEdge;
            final float y1m1 = Mth.sin(beginCloseRadians) * ringInnerEdge;
            final float y2m1 = Mth.sin(endCloseRadians) * ringInnerEdge;

            final float x1m2 = Mth.cos(beginFarRadians) * ringOuterEdge * 1.4f;
            final float x2m2 = Mth.cos(endFarRadians) * ringOuterEdge * 1.4f;
            final float y1m2 = Mth.sin(beginFarRadians) * ringOuterEdge * 1.4f;
            final float y2m2 = Mth.sin(endFarRadians) * ringOuterEdge * 1.4f;

            Vector4f color = lineColor;
            final VertexConsumer vertexConsumer = guiHelper.bufferSource().getBuffer(RenderType.gui());
            Matrix4f m = guiHelper.pose().last().pose();

            vertexConsumer.addVertex(m, centerX + x1m1, centerY + y1m1, 0).setColor(color.x(), color.y(), color.z(), color.w());
            vertexConsumer.addVertex(m, centerX + x2m1, centerY + y2m1, 0).setColor(color.x(), color.y(), color.z(), color.w());
            vertexConsumer.addVertex(m, centerX + x2m2, centerY + y2m2, 0).setColor(color.x(), color.y(), color.z(), 0);
            vertexConsumer.addVertex(m, centerX + x1m2, centerY + y1m2, 0).setColor(color.x(), color.y(), color.z(), 0);
        }
    }

    private static float getAngle(Vec2 a, Vec2 b) {
        return getAngle(a.x, a.y, b.x, b.y);
    }

    private static float getAngle(double ax, double ay, double bx, double by) {
        return (float) (Math.atan2(by - ay, bx - ax)) + 3.141f;// + (a.x > b.x ? Math.PI : 0));
    }
}
