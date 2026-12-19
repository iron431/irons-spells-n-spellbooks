package io.redspace.ironsspellbooks.api.network;

import net.minecraft.core.HolderLookup;

/** Internal NBT serialization contract retained for Iron's Spells data objects. */
public interface INBTSerializable<T> {
    T serializeNBT(HolderLookup.Provider provider);
    void deserializeNBT(HolderLookup.Provider provider, T tag);
}