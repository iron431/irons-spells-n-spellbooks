package io.redspace.ironsspellbooks.gui.overlays;

import net.minecraft.client.renderer.RenderPipelines;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.config.ClientConfigs;
import io.redspace.ironsspellbooks.player.ClientMagicData;
import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.neoforged.neoforge.client.gui.GuiLayer;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;
import org.joml.Vector3f;

@EventBusSubscriber(Dist.CLIENT)
public class RecastOverlay implements GuiLayer {
    public static RecastOverlay instance = new RecastOverlay();

    public final static Identifier TEXTURE = Identifier.fromNamespaceAndPath(IronsSpellbooks.MODID, "textures/gui/icons.png");
    static final int IMAGE_WIDTH = 54;
    static final int COMPLETION_BAR_WIDTH = 44;
    static final int IMAGE_HEIGHT = 21;

    static final int CONNECTOR_WIDTH = 6;
    static final int ORB_WIDTH = 10;
    static final int ORB_TEXTURE_OFFSET_X = 99;
    static final int ORB_TEXTURE_OFFSET_Y = 5;
    static final int CONNECTOR_TEXTURE_OFFSET_X = 109;
    static final int CONNECTOR_TEXTURE_OFFSET_Y = 8;
    static final int EDGE_MARGIN = 6;
    static final int ICON_LEFT_OVERHANG = 20;
    static final int ICON_TOP_OVERHANG = 4;
    static final int ICON_BOTTOM_OVERHANG = 14;

    public enum Anchor {
        Center(0.5f, 0.5f),
        TopCenter(0.5f, 0),
        TopLeft(0, 0),
        TopRight(1, 0),
        BottomLeft(0, 1),
        BottomRight(1, 1);
        final float m1, m2;

        Anchor(float mx, float my) {
            this.m1 = mx;
            this.m2 = my;
        }
    }

    int bossbarOffset;

    public void render(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker) {
        if (ScreenEffectsOverlay.inscriptionTableOpen) return;
        if (Minecraft.getInstance().player == null || Minecraft.getInstance().player.isSpectator()) {
            return;
        }
        var screenWidth = guiGraphics.guiWidth();
        var screenHeight = guiGraphics.guiHeight();
        if (!ClientMagicData.getRecasts().hasRecastsActive())
            return;
        int totalHeightPerBar = 18;
        int screenTopBuffer = 6;
        var activeRecasts = ClientMagicData.getRecasts().getActiveRecasts();

        Anchor anchor = ClientConfigs.RECAST_ANCHOR.get();
        for (int castIndex = 0; castIndex < activeRecasts.size(); castIndex++) {
            var recastInstance = activeRecasts.get(castIndex);
            var spell = SpellRegistry.getSpell(recastInstance.getSpellId());
            int total = recastInstance.getTotalRecasts();
            int remaining = recastInstance.getRemainingRecasts();
            int totalWidth = total * ORB_WIDTH + (total - 1) * CONNECTOR_WIDTH;
            String time = formatTime(recastInstance.getTicksRemaining(), recastInstance.getTicksToLive());
            int barX = (int) (screenWidth * anchor.m1);
            int barY = (int) (screenHeight * anchor.m2);
            if (anchor.m1 == 0) {
                barX += EDGE_MARGIN + ICON_LEFT_OVERHANG;
            } else if (anchor.m1 == 1) {
                barX -= EDGE_MARGIN + (ORB_WIDTH + CONNECTOR_WIDTH) * total + Minecraft.getInstance().font.width(time);
            } else {
                barX -= totalWidth / 2;
            }
            int rowOffset = totalHeightPerBar * castIndex;
            if (anchor == Anchor.TopCenter) {
                barY += screenTopBuffer + bossbarOffset + rowOffset;
            } else if (anchor.m2 == 0) {
                barY += EDGE_MARGIN + ICON_TOP_OVERHANG + rowOffset;
            } else if (anchor.m2 == 1) {
                barY -= EDGE_MARGIN + ICON_BOTTOM_OVERHANG + rowOffset;
            } else {
                barY += rowOffset;
            }
            barX += ClientConfigs.RECAST_X_OFFSET.get();
            barY += ClientConfigs.RECAST_Y_OFFSET.get();

            var poseStack = guiGraphics.pose();
            poseStack.pushMatrix();
            poseStack.translate(barX - 18, barY - 2);
            poseStack.scale(new org.joml.Vector2f(0.85f, 0.85f));
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, spell.getSpellIconResource(), 0, 0, 0, 0, 16, 16, 16, 16);
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, -2, -2, 116, 0, 20, 20, 256, 256);
            poseStack.popMatrix();

            for (int i = 0; i < total; i++) {
                int orbX = barX + (ORB_WIDTH + CONNECTOR_WIDTH) * i;
                int connectorX = orbX + ORB_WIDTH;
                if (i + 1 < total) {
                    // connector
                    guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, connectorX, barY + 3, CONNECTOR_TEXTURE_OFFSET_X, CONNECTOR_TEXTURE_OFFSET_Y, 6, 4, 256, 256);
                }
                //orb filling
                boolean charged = i < remaining;
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, orbX, barY, ORB_TEXTURE_OFFSET_X + (charged ? 0 : 10), ORB_TEXTURE_OFFSET_Y + 21, ORB_WIDTH, ORB_WIDTH, 256, 256);
                if (charged) {
//                    RenderSystem.setShader(GameRenderer::getRendertypeEyesShader);
//                    Vector3f color = SpellRegistry.getSpell(recastInstance.getKey()).getSchoolType().getTargetingColor();
//                    guiGraphics.setColor(color.x(), color.y(), color.z(), 1f);
//                    blit(poseStack, orbX, barY, ORB_TEXTURE_OFFSET_X + 10, ORB_TEXTURE_OFFSET_Y + 21, ORB_WIDTH, ORB_WIDTH, 256, 256);
//                    RenderSystem.setShader(GameRenderer::getPositionTexShader);
//                    guiGraphics.setColor(1f, 1f, 1f, 1f);
                    Vector3f color = spell.getSchoolType().getTargetingColor();
                    int tint = 0xFF000000 | (Math.round(color.x() * 255) << 16) | (Math.round(color.y() * 255) << 8) | Math.round(color.z() * 255);
                    guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, orbX, barY, ORB_TEXTURE_OFFSET_X + (charged ? 0 : 10), ORB_TEXTURE_OFFSET_Y + 21, ORB_WIDTH, ORB_WIDTH, 256, 256, tint);
                    //int color = SpellRegistry.getSpell(recastInstance.getSpellId()).getSchoolType().getDisplayName().getStyle().getColor().getValue();
                    //fillGradient(poseStack, orbX + 3, barY + 3, orbX + 7, barY + 7, color, color, 0);
                }
                //orb
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, orbX, barY, ORB_TEXTURE_OFFSET_X, ORB_TEXTURE_OFFSET_Y, ORB_WIDTH, ORB_WIDTH, 256, 256);
            }

            int textX = (barX + (ORB_WIDTH + CONNECTOR_WIDTH) * total);
            guiGraphics.text(Minecraft.getInstance().font, time, textX, barY + (ORB_WIDTH - Minecraft.getInstance().font.lineHeight) / 2, 0xFFFFFF);
        }

        bossbarOffset = 0; // reset for next render frame
    }

    private static String formatTime(int ticksRemaining, int totalTicks) {
        var totalSeconds = totalTicks / 20;
        var remainingSeconds = ticksRemaining / 20;
        String time = "";
        if (totalSeconds > 60) {
            time += String.format("%s:", remainingSeconds / 60);
            remainingSeconds %= 60;
        }
        if (totalSeconds >= 10) {
            time += remainingSeconds / 10;
        }
        time += remainingSeconds % 10;
        return time + "s";
    }

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void countBossBars(CustomizeGuiOverlayEvent.BossEventProgress event) {
        // called every render frame by every boss bar rendered. we keep running tally
        RecastOverlay.instance.bossbarOffset += event.getIncrement();
    }
}
