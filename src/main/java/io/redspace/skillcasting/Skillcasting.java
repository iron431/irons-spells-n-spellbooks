package io.redspace.skillcasting;

import com.mojang.logging.LogUtils;
import io.redspace.skillcasting.client.SkillcastingClient;
import io.redspace.skillcasting.config.SkillcastingClientConfig;
import io.redspace.skillcasting.config.SkillcastingServerConfig;
import io.redspace.skillcasting.lifecycle.SkillcastingEvents;
import io.redspace.skillcasting.network.SkillcastingPayloads;
import io.redspace.skillcasting.registry.SkillcastingAttachments;
import io.redspace.skillcasting.registry.SkillcastingAttributes;
import io.redspace.skillcasting.registry.SkillcastingComponentTypes;
import io.redspace.skillcasting.registry.SkillcastingDataComponents;
import io.redspace.skillcasting.registry.SkillcastingRegistries;
import io.redspace.skillcasting.registry.SkillcastingResolverTypes;
import io.redspace.skillcasting.summon.SummonManager;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

public final class Skillcasting {
    public static final String NAMESPACE = "skillcasting";
    /**
     * Reserved for when skillcasting ships as its own loadable mod (its own {@code [[mods]]} entry in
     * {@code neoforge.mods.toml}). Not yet usable as an {@code @EventBusSubscriber(modid = ...)} target —
     * see {@link io.redspace.skillcasting.registry.SkillcastingAttributes}.
     */
    public static final String MODID = NAMESPACE;
    public static final Logger LOGGER = LogUtils.getLogger();

    private Skillcasting() {
    }


    public static void init(IEventBus modEventBus, ModContainer modContainer) {
        SkillcastingResolverTypes.register(modEventBus);
        SkillcastingComponentTypes.register(modEventBus);
        SkillcastingDataComponents.register(modEventBus);
        SkillcastingAttachments.register(modEventBus);
        SkillcastingAttributes.register(modEventBus);

        modEventBus.addListener(SkillcastingRegistries::registerRegistries);
        modEventBus.addListener(SkillcastingPayloads::register);

        modContainer.registerConfig(ModConfig.Type.CLIENT, SkillcastingClientConfig.SPEC, "skillcasting-client.toml");
        modContainer.registerConfig(ModConfig.Type.SERVER, SkillcastingServerConfig.SPEC, "skillcasting-server.toml");

        NeoForge.EVENT_BUS.register(SkillcastingEvents.class);
        SummonManager.registerListeners(NeoForge.EVENT_BUS);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            SkillcastingClient.register(modEventBus, NeoForge.EVENT_BUS);
        }

        LOGGER.debug("Skillcasting API initialized");
    }

    public static ResourceLocation id(@NotNull String path) {
        return ResourceLocation.fromNamespaceAndPath(NAMESPACE, path);
    }
}
