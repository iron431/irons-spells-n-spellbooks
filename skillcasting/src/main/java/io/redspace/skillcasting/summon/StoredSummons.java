package io.redspace.skillcasting.summon;

import com.mojang.serialization.Codec;
import net.minecraft.nbt.CompoundTag;

import java.util.ArrayList;
import java.util.List;

public final class StoredSummons {
    public static final Codec<StoredSummons> CODEC = CompoundTag.CODEC.listOf()
            .xmap(StoredSummons::new, stored -> stored.tags);

    private final List<CompoundTag> tags;

    public StoredSummons() {
        this(new ArrayList<>());
    }

    private StoredSummons(List<CompoundTag> tags) {
        this.tags = new ArrayList<>(tags);
    }

    public void add(CompoundTag tag) {
        tags.add(tag);
    }

    public List<CompoundTag> takeAll() {
        List<CompoundTag> taken = new ArrayList<>(tags);
        tags.clear();
        return taken;
    }

    public boolean isEmpty() {
        return tags.isEmpty();
    }
}
