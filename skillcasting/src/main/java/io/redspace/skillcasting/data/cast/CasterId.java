package io.redspace.skillcasting.data.cast;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.redspace.skillcasting.lifecycle.VirtualCasterManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.UUID;

public sealed interface CasterId permits CasterId.Entity, CasterId.Block, CasterId.Virtual {

    @Nullable
    CasterRef resolve(Level level);

    static Entity entity(@NotNull net.minecraft.world.entity.Entity entity) {
        return new Entity(entity.getId(), entity.getUUID());
    }

    static Block block(@NotNull BlockEntity blockEntity) {
        return new Block(Objects.requireNonNull(blockEntity.getLevel(), "Cannot ID a block entity outside of a level").dimension(), blockEntity.getBlockPos());
    }


    record Entity(int entityId, UUID uuid) implements CasterId {
        static final MapCodec<Entity> CODEC = UUIDUtil.CODEC.fieldOf("uuid").xmap(uuid -> new Entity(-1, uuid), Entity::uuid);

        @Override
        public @Nullable CasterRef resolve(Level level) {
            var entity = level instanceof ServerLevel serverLevel ? serverLevel.getEntity(this.uuid) : level.getEntity(this.entityId);
            return entity == null ? null : CasterRef.entity(entity);
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof Entity entity && this.uuid.equals(entity.uuid);
        }

        @Override
        public int hashCode() {
            return this.uuid.hashCode();
        }
    }

    record Block(ResourceKey<Level> dimension, BlockPos pos) implements CasterId {
        static final MapCodec<Block> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                ResourceKey.codec(Registries.DIMENSION).fieldOf("dimension").forGetter(Block::dimension),
                BlockPos.CODEC.fieldOf("pos").forGetter(Block::pos)
        ).apply(instance, Block::new));

        @Override
        public @Nullable CasterRef resolve(Level level) {
            if (!level.dimension().equals(this.dimension)) {
                return null;
            }
            var blockEntity = level.getBlockEntity(this.pos);
            return blockEntity == null ? null : CasterRef.block(blockEntity);
        }
    }

    record Virtual(ResourceKey<Level> dimension, UUID id) implements CasterId {
        static final MapCodec<Virtual> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                ResourceKey.codec(Registries.DIMENSION).fieldOf("dimension").forGetter(Virtual::dimension),
                UUIDUtil.CODEC.fieldOf("id").forGetter(Virtual::id)
        ).apply(instance, Virtual::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, Virtual> STREAM_CODEC = StreamCodec.composite(
                ResourceKey.streamCodec(Registries.DIMENSION), Virtual::dimension,
                UUIDUtil.STREAM_CODEC, Virtual::id,
                Virtual::new);

        @Override
        public @Nullable CasterRef resolve(Level level) {
            if (!level.dimension().equals(this.dimension)) {
                return null;
            }
            VirtualCaster caster = VirtualCasterManager.get(level, this.id);
            return caster == null ? null : new VirtualCasterRef(caster);
        }
    }

    Codec<CasterId> CODEC = Codec.STRING
            .partialDispatch("type", id -> DataResult.success(typeName(id)), CasterId::codecFor);

    private static String typeName(CasterId id) {
        return switch (id) {
            case Entity e -> "entity";
            case Block b -> "block";
            case Virtual v -> "virtual";
        };
    }

    private static DataResult<MapCodec<? extends CasterId>> codecFor(String type) {
        return switch (type) {
            case "entity" -> DataResult.success(Entity.CODEC);
            case "block" -> DataResult.success(Block.CODEC);
            case "virtual" -> DataResult.success(Virtual.CODEC);
            default -> DataResult.error(() -> "Unknown caster id type: " + type);
        };
    }

    StreamCodec<RegistryFriendlyByteBuf, CasterId> STREAM_CODEC = StreamCodec.of(
            (buf, id) -> {
                switch (id) {
                    case Entity e -> {
                        buf.writeByte(0);
                        buf.writeInt(e.entityId);
                        buf.writeUUID(e.uuid);
                    }
                    case Block b -> {
                        buf.writeByte(1);
                        buf.writeResourceKey(b.dimension);
                        buf.writeBlockPos(b.pos);
                    }
                    case Virtual v -> {
                        buf.writeByte(2);
                        Virtual.STREAM_CODEC.encode(buf, v);
                    }
                }
            },
            buf -> switch (buf.readByte()) {
                case 0 -> new Entity(buf.readInt(), buf.readUUID());
                case 1 -> new Block(buf.readResourceKey(Registries.DIMENSION), buf.readBlockPos());
                case 2 -> Virtual.STREAM_CODEC.decode(buf);
                default -> throw new IllegalStateException("Unknown caster id kind");
            });
}
