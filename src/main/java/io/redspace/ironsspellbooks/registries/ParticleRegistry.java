package io.redspace.ironsspellbooks.registries;

import com.mojang.serialization.MapCodec;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.particle.BlastwaveParticleOptions;
import io.redspace.ironsspellbooks.particle.CauldronParticleOptions;
import io.redspace.ironsspellbooks.particle.EnderSlashParticleOptions;
import io.redspace.ironsspellbooks.particle.FallingBlockParticleOption;
import io.redspace.ironsspellbooks.particle.FlameStrikeParticleOptions;
import io.redspace.ironsspellbooks.particle.FogParticleOptions;
import io.redspace.ironsspellbooks.particle.RayOfFrostRayParticleOptions;
import io.redspace.ironsspellbooks.particle.ShockwaveParticleOptions;
import io.redspace.ironsspellbooks.particle.SoulfireRayParticleOptions;
import io.redspace.ironsspellbooks.particle.SparkParticleOptions;
import io.redspace.ironsspellbooks.particle.SwirlingParticleOptions;
import io.redspace.ironsspellbooks.particle.TraceParticleOptions;
import io.redspace.ironsspellbooks.particle.ZapParticleOption;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;


public class ParticleRegistry {
    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES = DeferredRegister.create(Registries.PARTICLE_TYPE, IronsSpellbooks.MODID);

    public static void register(IEventBus eventBus) {
        PARTICLE_TYPES.register(eventBus);
    }

    /*
    To Create Particle:
    - textures + json
    - particle class
    - register it here
    - add it to particle helper
    - register it in client setup
     */

    public static final Supplier<SimpleParticleType> BLOOD_PARTICLE = PARTICLE_TYPES.register("blood", () -> new SimpleParticleType(false));
    public static final Supplier<SimpleParticleType> WISP_PARTICLE = PARTICLE_TYPES.register("wisp", () -> new SimpleParticleType(false));
    public static final Supplier<SimpleParticleType> BLOOD_GROUND_PARTICLE = PARTICLE_TYPES.register("blood_ground", () -> new SimpleParticleType(false));
    public static final Supplier<SimpleParticleType> GUST_PARTICLE = PARTICLE_TYPES.register("gust", () -> new SimpleParticleType(false));
    public static final Supplier<SimpleParticleType> SNOWFLAKE_PARTICLE = PARTICLE_TYPES.register("snowflake", () -> new SimpleParticleType(false));
    public static final Supplier<SimpleParticleType> ELECTRICITY_PARTICLE = PARTICLE_TYPES.register("electricity", () -> new SimpleParticleType(false));
    public static final Supplier<SimpleParticleType> UNSTABLE_ENDER_PARTICLE = PARTICLE_TYPES.register("unstable_ender", () -> new SimpleParticleType(false));
    public static final Supplier<SimpleParticleType> DRAGON_FIRE_PARTICLE = PARTICLE_TYPES.register("dragon_fire", () -> new SimpleParticleType(false));
    public static final Supplier<SimpleParticleType> FIRE_PARTICLE = PARTICLE_TYPES.register("fire", () -> new SimpleParticleType(false));
    public static final Supplier<SimpleParticleType> EMBER_PARTICLE = PARTICLE_TYPES.register("embers", () -> new SimpleParticleType(false));
    public static final Supplier<SimpleParticleType> SIPHON_PARTICLE = PARTICLE_TYPES.register("spell", () -> new SimpleParticleType(false));
    public static final Supplier<SimpleParticleType> ACID_PARTICLE = PARTICLE_TYPES.register("acid", () -> new SimpleParticleType(false));
    public static final Supplier<SimpleParticleType> ACID_BUBBLE_PARTICLE = PARTICLE_TYPES.register("acid_bubble", () -> new SimpleParticleType(false));
    public static final Supplier<SimpleParticleType> SNOW_DUST = PARTICLE_TYPES.register("snow_dust", () -> new SimpleParticleType(false));
    public static final Supplier<SimpleParticleType> RING_SMOKE_PARTICLE = PARTICLE_TYPES.register("ring_smoke", () -> new SimpleParticleType(false));
    public static final Supplier<ParticleType<FogParticleOptions>> FOG_PARTICLE = PARTICLE_TYPES.register("fog", () -> new ParticleType<>(true) {
        public MapCodec<FogParticleOptions> codec() {
            return FogParticleOptions.MAP_CODEC;
        }

        public StreamCodec<? super RegistryFriendlyByteBuf, FogParticleOptions> streamCodec() {
            return FogParticleOptions.STREAM_CODEC;
        }
    });
    public static final Supplier<ParticleType<ShockwaveParticleOptions>> SHOCKWAVE_PARTICLE = PARTICLE_TYPES.register("shockwave", () -> new ParticleType<>(false) {
        public MapCodec<ShockwaveParticleOptions> codec() {
            return ShockwaveParticleOptions.CODEC;
        }

        public StreamCodec<? super RegistryFriendlyByteBuf, ShockwaveParticleOptions> streamCodec() {
            return ShockwaveParticleOptions.STREAM_CODEC;
        }
    });
    public static final Supplier<ParticleType<ZapParticleOption>> ZAP_PARTICLE = PARTICLE_TYPES.register("zap", () -> new ParticleType<>(false) {
        public MapCodec<ZapParticleOption> codec() {
            return ZapParticleOption.MAP_CODEC;
        }

        public StreamCodec<? super RegistryFriendlyByteBuf, ZapParticleOption> streamCodec() {
            return ZapParticleOption.STREAM_CODEC;
        }
    });
    public static final Supplier<SimpleParticleType> FIREFLY_PARTICLE = PARTICLE_TYPES.register("firefly", () -> new SimpleParticleType(false));
    public static final Supplier<SimpleParticleType> PORTAL_FRAME_PARTICLE = PARTICLE_TYPES.register("portal_frame", () -> new SimpleParticleType(false));
    public static final Supplier<ParticleType<BlastwaveParticleOptions>> BLASTWAVE_PARTICLE = PARTICLE_TYPES.register("blastwave", () -> new ParticleType<>(true) {
        public MapCodec<BlastwaveParticleOptions> codec() {
            return BlastwaveParticleOptions.MAP_CODEC;
        }

        public StreamCodec<? super RegistryFriendlyByteBuf, BlastwaveParticleOptions> streamCodec() {
            return BlastwaveParticleOptions.STREAM_CODEC;
        }
    });
    public static final Supplier<ParticleType<SparkParticleOptions>> SPARK_PARTICLE = PARTICLE_TYPES.register("spark", () -> new ParticleType<>(true) {
        public MapCodec<SparkParticleOptions> codec() {
            return SparkParticleOptions.MAP_CODEC;
        }

        public StreamCodec<? super RegistryFriendlyByteBuf, SparkParticleOptions> streamCodec() {
            return SparkParticleOptions.STREAM_CODEC;
        }
    });
    public static final Supplier<SimpleParticleType> CLEANSE_PARTICLE = PARTICLE_TYPES.register("cleanse", () -> new SimpleParticleType(false));
    public static final Supplier<ParticleType<FlameStrikeParticleOptions>> FLAME_STRIKE_PARTICLE = PARTICLE_TYPES.register("flame_strike", () -> new ParticleType<>(true) {
        public MapCodec<FlameStrikeParticleOptions> codec() {
            return FlameStrikeParticleOptions.MAP_CODEC;
        }

        public StreamCodec<? super RegistryFriendlyByteBuf, FlameStrikeParticleOptions> streamCodec() {
            return FlameStrikeParticleOptions.STREAM_CODEC;
        }
    });
    public static final Supplier<SimpleParticleType> EMBEROUS_ASH_PARTICLE = PARTICLE_TYPES.register("emberous_ash", () -> new SimpleParticleType(false));
    public static final Supplier<SimpleParticleType> FIERY_SMOKE_PARTICLE = PARTICLE_TYPES.register("fiery_smoke", () -> new SimpleParticleType(true));
    public static final Supplier<ParticleType<EnderSlashParticleOptions>> ENDER_SLASH_PARTICLE = PARTICLE_TYPES.register("ender_slash", () -> new ParticleType<>(true) {
        public MapCodec<EnderSlashParticleOptions> codec() {
            return EnderSlashParticleOptions.MAP_CODEC;
        }

        public StreamCodec<? super RegistryFriendlyByteBuf, EnderSlashParticleOptions> streamCodec() {
            return EnderSlashParticleOptions.STREAM_CODEC;
        }
    });

    public static final Supplier<ParticleType<TraceParticleOptions>> TRACE_PARTICLE = PARTICLE_TYPES.register("trace", () -> new ParticleType<>(true) {
        public MapCodec<TraceParticleOptions> codec() {
            return TraceParticleOptions.MAP_CODEC;
        }

        public StreamCodec<? super RegistryFriendlyByteBuf, TraceParticleOptions> streamCodec() {
            return TraceParticleOptions.STREAM_CODEC;
        }

    });
    public static final Supplier<SimpleParticleType> FALLING_SPARKLE_PARTICLE = PARTICLE_TYPES.register("falling_sparkle", () -> new SimpleParticleType(true));

    public static final Supplier<ParticleType<FallingBlockParticleOption>> FALLING_BLOCK_PARTICLE = PARTICLE_TYPES.register("falling_block", () -> new ParticleType<>(true) {
        public MapCodec<FallingBlockParticleOption> codec() {
            return FallingBlockParticleOption.codec((ParticleType<FallingBlockParticleOption>) this);
        }

        public StreamCodec<? super RegistryFriendlyByteBuf, FallingBlockParticleOption> streamCodec() {
            return FallingBlockParticleOption.streamCodec((ParticleType<FallingBlockParticleOption>) this);
        }
    });

    public static final Supplier<ParticleType<SwirlingParticleOptions>> SWIRLING_PARTICLE = PARTICLE_TYPES.register("swirling_particle", () -> new ParticleType<>(false) {
        public MapCodec<SwirlingParticleOptions> codec() {
            return SwirlingParticleOptions.MAP_CODEC;
        }

        public StreamCodec<? super RegistryFriendlyByteBuf, SwirlingParticleOptions> streamCodec() {
            return SwirlingParticleOptions.STREAM_CODEC;
        }
    });

    public static final Supplier<ParticleType<SoulfireRayParticleOptions>> SOULFIRE_RAY_PARTICLE = PARTICLE_TYPES.register("soulfire_ray", () -> new ParticleType<>(false) {
        public MapCodec<SoulfireRayParticleOptions> codec() {
            return SoulfireRayParticleOptions.MAP_CODEC;
        }

        public StreamCodec<? super RegistryFriendlyByteBuf, SoulfireRayParticleOptions> streamCodec() {
            return SoulfireRayParticleOptions.STREAM_CODEC;
        }
    });
    public static final Supplier<ParticleType<RayOfFrostRayParticleOptions>> RAY_OF_FROST_OUTER_PARTICLE = PARTICLE_TYPES.register("ray_of_frost_outer", () -> new ParticleType<>(false) {
        public MapCodec<RayOfFrostRayParticleOptions> codec() {
            return RayOfFrostRayParticleOptions.codec((ParticleType<RayOfFrostRayParticleOptions>) this);
        }

        public StreamCodec<? super RegistryFriendlyByteBuf, RayOfFrostRayParticleOptions> streamCodec() {
            return RayOfFrostRayParticleOptions.streamCodec((ParticleType<RayOfFrostRayParticleOptions>) this);
        }
    });
    public static final Supplier<ParticleType<RayOfFrostRayParticleOptions>> RAY_OF_FROST_INNER_PARTICLE = PARTICLE_TYPES.register("ray_of_frost_inner", () -> new ParticleType<>(false) {
        public MapCodec<RayOfFrostRayParticleOptions> codec() {
            return RayOfFrostRayParticleOptions.codec((ParticleType<RayOfFrostRayParticleOptions>) this);
        }

        public StreamCodec<? super RegistryFriendlyByteBuf, RayOfFrostRayParticleOptions> streamCodec() {
            return RayOfFrostRayParticleOptions.streamCodec((ParticleType<RayOfFrostRayParticleOptions>) this);
        }
    });
    public static final Supplier<SimpleParticleType> SOUL_FIRE_PARTICLE = PARTICLE_TYPES.register("soul_fire", () -> new SimpleParticleType(false));
    public static final Supplier<ParticleType<CauldronParticleOptions>> TINTED_BUBBLE_POP_PARTICLE = PARTICLE_TYPES.register("tinted_bubble_pop", () -> new ParticleType<>(false) {
        public MapCodec<CauldronParticleOptions> codec() {
            return CauldronParticleOptions.codec((ParticleType<CauldronParticleOptions>) this);
        }

        public StreamCodec<? super RegistryFriendlyByteBuf, CauldronParticleOptions> streamCodec() {
            return CauldronParticleOptions.streamCodec((ParticleType<CauldronParticleOptions>) this);
        }
    });
    public static final Supplier<ParticleType<CauldronParticleOptions>> TINTED_SPLASH_PARTICLE = PARTICLE_TYPES.register("tinted_splash", () -> new ParticleType<>(false) {
        public MapCodec<CauldronParticleOptions> codec() {
            return CauldronParticleOptions.codec((ParticleType<CauldronParticleOptions>) this);
        }

        public StreamCodec<? super RegistryFriendlyByteBuf, CauldronParticleOptions> streamCodec() {
            return CauldronParticleOptions.streamCodec((ParticleType<CauldronParticleOptions>) this);
        }
    });
}
