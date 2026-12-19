package io.redspace.ironsspellbooks.api.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@EventBusSubscriber(Dist.CLIENT)

public class BossbarManager {
    public record BossbarSprite(Identifier spriteLocation, int width, int height, int buffer, int yBarOffset) {
    }

    private static final Map<UUID, BossbarSprite> CUSTOM_BARS = new HashMap<>();

    public static void startTracking(UUID uuid, BossbarSprite sprite) {
        CUSTOM_BARS.put(uuid, sprite);
    }

    public static void stopTracking(UUID uuid) {
        CUSTOM_BARS.remove(uuid);
    }

    @SubscribeEvent
    public static void renderCustomBossbar(CustomizeGuiOverlayEvent.BossEventProgress event) {
        BossbarSprite customSprite = CUSTOM_BARS.get(event.getBossEvent().getId());
        if (customSprite != null) {
            var guiGraphics = event.getGuiGraphics();
            int y = event.getY() + customSprite.yBarOffset;
            int x = (guiGraphics.guiWidth() - customSprite.width) / 2;

            guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, customSprite.spriteLocation, customSprite.width, customSprite.height * 2, 0, 0, x, y, customSprite.width, customSprite.height);
            int progress = Mth.lerpDiscrete(event.getBossEvent().getProgress(), 0, customSprite.width - customSprite.buffer * 2) + customSprite.buffer;
            if (progress > 0) {
                guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, customSprite.spriteLocation, customSprite.width, customSprite.height * 2, 0, customSprite.height, x, y, progress, customSprite.height);
            }

            Component component = event.getBossEvent().getName();
            int l = Minecraft.getInstance().font.width(component);
            int i1 = guiGraphics.guiWidth() / 2 - l / 2;
            int j1 = y - 9 - customSprite.yBarOffset;
            event.setIncrement(event.getIncrement() - 5 + customSprite.height + customSprite.yBarOffset); // 5 is default height
            // GuiGraphicsExtractor batches GUI render states by pipeline; put the title in a
            // higher stratum so the text is guaranteed to appear above the custom bar texture.
            guiGraphics.nextStratum();
            guiGraphics.text(Minecraft.getInstance().font, component, i1, j1, 0xFFFFFFFF, true);
            event.setCanceled(true);
        }
    }
}
