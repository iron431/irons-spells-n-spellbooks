package io.redspace.skillcasting.summon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.redspace.skillcasting.data.cast.CasterRef;
import io.redspace.skillcasting.data.recast.RecastInstance;
import io.redspace.skillcasting.data.recast.RecastResult;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class SummonedEntitiesCastData {
    public static final Codec<UUID> UUID_CODEC = Codec.STRING.xmap(UUID::fromString, UUID::toString);
    public static final Codec<SummonedEntitiesCastData> CODEC = RecordCodecBuilder.create(builder -> builder.group(
            Codec.list(UUID_CODEC).fieldOf("summons").forGetter(d -> new ArrayList<>(d.summons)),
            Codec.FLOAT.fieldOf("maxHealthPool").forGetter(d -> d.maxHealthPool)
    ).apply(builder, (summons, maxHealthPool) -> {
        SummonedEntitiesCastData data = new SummonedEntitiesCastData();
        data.summons = new HashSet<>(summons);
        data.maxHealthPool = maxHealthPool;
        return data;
    }));
    public static final StreamCodec<RegistryFriendlyByteBuf, SummonedEntitiesCastData> SUMMONED_ENTITIES_CAST_DATA = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC.apply(ByteBufCodecs.list()), data -> new ArrayList<>(data.summons),
            ByteBufCodecs.FLOAT, data -> data.maxHealthPool,
            (summons, maxHealthPool) -> {
                SummonedEntitiesCastData data = new SummonedEntitiesCastData();
                data.summons = new HashSet<>(summons);
                data.maxHealthPool = maxHealthPool;
                return data;
            });

    protected Set<UUID> summons;
    protected float maxHealthPool;

    public SummonedEntitiesCastData() {
        this.summons = new HashSet<>();
    }

    public void add(Entity entity) {
        summons.add(entity.getUUID());
        if (entity instanceof LivingEntity livingEntity) {
            maxHealthPool += livingEntity.getMaxHealth();
        }
    }

    public void handleRemove(UUID uuid, CasterRef casterRef, RecastInstance recastInstance) {
        summons.remove(uuid);
        if (summons.isEmpty()) {
            casterRef.skillcastingData().recasts().removeRecast(casterRef, recastInstance.skill(), RecastResult.USED_ALL_RECASTS);
        }
    }

    public float getMaxHealthPool() {
        return maxHealthPool;
    }

    public Set<UUID> getSummons() {
        return summons;
    }
}
