package io.redspace.ironsspellbooks.gui.overlays;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.neoforged.neoforge.client.gui.GuiLayer;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTextTooltip;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import org.joml.Vector2ic;
import org.joml.Vector4i;

import java.util.List;
import java.util.Optional;


public class ScreenTooltipOverlay implements GuiLayer {
    public static final ScreenTooltipOverlay instance = new ScreenTooltipOverlay();

    private record RenderInfo(List<Component> tooltip, ClientTooltipPositioner positioner, Optional<Vector4i> colors) {
    }

    RenderInfo toRender = null;

    public void render(GuiGraphicsExtractor guiHelper, DeltaTracker deltaTracker) {
        // This overlay is only for world-space cauldron tooltips. Never draw it over any GUI screen.
        if (Minecraft.getInstance().gui.screen() != null || ScreenEffectsOverlay.inscriptionTableOpen) {
            toRender = null;
            return;
        }
        if (toRender == null) {
            return;
        }
        var font = Minecraft.getInstance().font;
        var visualOrder = Language.getInstance().getVisualOrder(toRender.tooltip.stream().map(ScreenTooltipOverlay::cast).toList());
        guiHelper.setTooltipForNextFrame(font, visualOrder, toRender.positioner, 0, 0, false);
        toRender = null;
    }

    private static FormattedText cast(Component component) {
        return component;
    }

    public static void renderTooltip(List<Component> tooltip, ClientTooltipPositioner positioner) {
        instance.toRender = new RenderInfo(tooltip, positioner, Optional.empty());
    }

    /**
     * Color in order of bgColor1
     * bgColor2
     * edgeColor1
     * edgeColor2
     */
    public static void renderTooltip(List<Component> tooltip, ClientTooltipPositioner positioner, Vector4i colors) {
        instance.toRender = new RenderInfo(tooltip, positioner, Optional.of(colors));
    }
}
