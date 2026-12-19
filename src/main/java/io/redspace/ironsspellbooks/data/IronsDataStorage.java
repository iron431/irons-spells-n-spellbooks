package io.redspace.ironsspellbooks.data;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.capabilities.magic.PocketDimensionManager;
import io.redspace.ironsspellbooks.capabilities.magic.PortalManager;
import io.redspace.ironsspellbooks.capabilities.magic.SummonManager;
import io.redspace.ironsspellbooks.effect.guiding_bolt.GuidingBoltManager;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.SavedDataStorage;

public class IronsDataStorage extends SavedData {
    public static IronsDataStorage INSTANCE;

    private static HolderLookup.Provider provider(DynamicOps<?> ops) {
        return RegistryAccess.EMPTY;
    }

    public static final Codec<IronsDataStorage> CODEC = new Codec<>() {
        @Override
        public <T> DataResult<Pair<IronsDataStorage, T>> decode(DynamicOps<T> ops, T input) {
            return CompoundTag.CODEC.decode(ops, input)
                    .map(pair -> Pair.of(load(pair.getFirst(), provider(ops)), pair.getSecond()));
        }

        @Override
        public <T> DataResult<T> encode(IronsDataStorage value, DynamicOps<T> ops, T prefix) {
            return CompoundTag.CODEC.encode(value.save(provider(ops)), ops, prefix);
        }
    };

    public static final SavedDataType<IronsDataStorage> TYPE = new SavedDataType<>(
            IronsSpellbooks.id("irons_spellbooks_data"), IronsDataStorage::new, CODEC, DataFixTypes.LEVEL);

    public static void init(SavedDataStorage storage) {
        if (storage != null) {
            INSTANCE = storage.computeIfAbsent(TYPE);
        }
    }

    private CompoundTag save(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.put("GuidingBoltManager", GuidingBoltManager.INSTANCE.serializeNBT(registries));
        tag.put("PortalManager", PortalManager.INSTANCE.serializeNBT(registries));
        tag.put("PocketDimensionIdManager", PocketDimensionManager.INSTANCE.serializeNBT(registries));
        tag.put("SummonManager", SummonManager.INSTANCE.serializeNBT(registries));
        return tag;
    }

    public static IronsDataStorage load(CompoundTag tag, HolderLookup.Provider registries) {
        if (tag.contains("GuidingBoltManager")) {
            GuidingBoltManager.INSTANCE.deserializeNBT(registries, tag.getCompoundOrEmpty("GuidingBoltManager"));
        }
        if (tag.contains("PortalManager")) {
            PortalManager.INSTANCE.deserializeNBT(registries, tag.getCompoundOrEmpty("PortalManager"));
        }
        if (tag.contains("PocketDimensionIdManager")) {
            PocketDimensionManager.INSTANCE.deserializeNBT(registries, tag.getCompoundOrEmpty("PocketDimensionIdManager"));
        }
        if (tag.contains("SummonManager")) {
            SummonManager.INSTANCE.deserializeNBT(registries, tag.getCompoundOrEmpty("SummonManager"));
        }
        return new IronsDataStorage();
    }
}