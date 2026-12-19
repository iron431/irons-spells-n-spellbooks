package io.redspace.ironsspellbooks.effect;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.registries.MobEffectRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.fog.environment.AtmosphericFogEnvironment;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;

@EventBusSubscriber(modid = IronsSpellbooks.MODID, value = Dist.CLIENT)
public final class PlanarSightFogHandler {
    private PlanarSightFogHandler() {}

    @SubscribeEvent
    public static void onRenderFog(ViewportEvent.RenderFog event) {
        var player = Minecraft.getInstance().player;
        if (player == null || !player.hasEffect(MobEffectRegistry.PLANAR_SIGHT)) {
            return;
        }
        if (event.getEnvironment() instanceof AtmosphericFogEnvironment) {
            event.setNearPlaneDistance(0.0F);
            event.setFarPlaneDistance(40.0F);
        } else {
            event.setNearPlaneDistance(-80.0F);
            event.setFarPlaneDistance(160.0F);
        }
    }
}