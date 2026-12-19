package io.redspace.ironsspellbooks.gui.overlays;


import net.minecraft.client.renderer.RenderPipelines;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.registries.EntityRegistry;
import io.redspace.ironsspellbooks.registries.MobEffectRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.neoforged.neoforge.client.gui.GuiLayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;


public class ScreenEffectsOverlay implements GuiLayer {
    public static final ScreenEffectsOverlay instance = new ScreenEffectsOverlay();
    public static boolean inscriptionTableOpen = false;

    public final static Identifier MAGIC_AURA_TEXTURE = Identifier.fromNamespaceAndPath(IronsSpellbooks.MODID, "textures/gui/overlays/enchanted_ward_vignette.png");
    public final static Identifier HEARTSTOP_TEXTURE = Identifier.fromNamespaceAndPath(IronsSpellbooks.MODID, "textures/gui/overlays/heartstop.png");
    public final static Identifier ICE_BLOCK_TEXTURE = Identifier.withDefaultNamespace("textures/block/ice.png");

    public void render(GuiGraphicsExtractor guiHelper, DeltaTracker deltaTracker) {
        if (inscriptionTableOpen) return;
        Player player = Minecraft.getInstance().player;
        if (player == null || player.isSpectator()) {
            return;
        }
        var screenWidth = guiHelper.guiWidth();
        var screenHeight = guiHelper.guiHeight();

//        if(!FMLLoader.isProduction()){
//            guiHelper.text(Minecraft.getInstance().font, String.format("ice:   %s", Minecraft.getInstance().player.getAttributeValue(AttributeRegistry.ICE_SPELL_POWER)), 10, 10, 0xFFFFFF);
//            guiHelper.text(Minecraft.getInstance().font, String.format("blood: %s", Minecraft.getInstance().player.getAttributeValue(AttributeRegistry.BLOOD_SPELL_POWER)), 10, 20, 0xFFFFFF);
//        }


        if (player.hasEffect(MobEffectRegistry.HEARTSTOP) && Minecraft.getInstance().gui.screen() == null) {
            renderOverlayAdditive(guiHelper, HEARTSTOP_TEXTURE, 0.25f, 0, 0, .25f, screenWidth, screenHeight, 256, 256);
        }
        if (Minecraft.getInstance().options.getCameraType().isFirstPerson() && player.getRootVehicle().getType().equals(EntityRegistry.ICE_TOMB.get())) {
            renderOverlay(guiHelper, ICE_BLOCK_TEXTURE, 1f, 1f, 1f, .5f, screenWidth, screenHeight, 16, 16);
        }
    }

    private static int toArgb(float r, float g, float b, float a) {
        return (Math.round(a * 255) << 24) | (Math.round(r * 255) << 16) | (Math.round(g * 255) << 8) | Math.round(b * 255);
    }

    private static void renderOverlayAdditive(GuiGraphicsExtractor gui, Identifier texture, float r, float g, float b, float a, int screenWidth, int screenHeight, int textureWidth, int textureHeight) {
        gui.blit(RenderPipelines.GUI_TEXTURED, texture, 0, 0, 0.0F, 0.0F, screenWidth, screenHeight, textureWidth, textureHeight, toArgb(r, g, b, a));
    }

    private static void renderOverlay(GuiGraphicsExtractor gui, Identifier texture, float r, float g, float b, float a, int screenWidth, int screenHeight, int textureWidth, int textureHeight) {
        gui.blit(RenderPipelines.GUI_TEXTURED, texture, 0, 0, 0.0F, 0.0F, screenWidth, screenHeight, textureWidth, textureHeight, toArgb(r, g, b, a));
    }


}
