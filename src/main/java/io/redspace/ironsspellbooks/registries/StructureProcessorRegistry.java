package io.redspace.ironsspellbooks.registries;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.worldgen.*;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class StructureProcessorRegistry {
    public static final DeferredRegister<MapCodec<? extends StructureProcessor>> PROCESSORS =
            DeferredRegister.create(Registries.STRUCTURE_PROCESSOR, IronsSpellbooks.MODID);

    public static void register(IEventBus eventBus) {
        PROCESSORS.register(eventBus);
    }

    public static final Supplier<MapCodec<WeatherCopperProcessor>> WEATHER_COPPER =
            PROCESSORS.register("weather_copper", () -> WeatherCopperProcessor.CODEC);
    public static final Supplier<MapCodec<DegradeSlabsStairsProcessor>> DEGRADE_SLABS_STAIRS =
            PROCESSORS.register("degrade_slabs_stairs", () -> DegradeSlabsStairsProcessor.CODEC);
    public static final Supplier<MapCodec<StructureFoundationProcessor>> STRUCTURE_FOUNDATION_PROCESSOR =
            PROCESSORS.register("foundation", () -> StructureFoundationProcessor.CODEC);
    public static final Supplier<MapCodec<HandleLitBlocksProcessor>> HANDLE_LIT_BLOCKS_PROCESSOR =
            PROCESSORS.register("handle_lit_blocks", () -> HandleLitBlocksProcessor.CODEC);
    public static final Supplier<MapCodec<ClearPortalFrameDataProcessor>> CLEAR_PORTAL_FRAME_DATA =
            PROCESSORS.register("clear_portal_frame_data", () -> ClearPortalFrameDataProcessor.CODEC);
    public static final Supplier<MapCodec<ClearVaultDataProcessor>> CLEAR_VAULT_DATA =
            PROCESSORS.register("clear_vault_data", () -> ClearVaultDataProcessor.CODEC);
}