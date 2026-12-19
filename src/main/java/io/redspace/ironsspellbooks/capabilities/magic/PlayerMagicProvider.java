package io.redspace.ironsspellbooks.capabilities.magic;

import io.redspace.ironsspellbooks.api.magic.MagicData;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;

public class PlayerMagicProvider implements IAttachmentSerializer<MagicData> {
    @Override
    public MagicData read(IAttachmentHolder holder, ValueInput input) {
        MagicData magicData = holder instanceof ServerPlayer player ? new MagicData(player) : new MagicData(true);
        HolderLookup.Provider registries = holder instanceof Entity entity ? entity.level().registryAccess() : RegistryAccess.EMPTY;
        magicData.setRegistryAccess(registries);
        input.read("magic_data", CompoundTag.CODEC).ifPresent(tag -> magicData.loadNBTData(tag, registries));
        return magicData;
    }

    @Override
    public boolean write(MagicData attachment, ValueOutput output) {
        CompoundTag tag = new CompoundTag();
        attachment.saveNBTData(tag, attachment.getRegistryAccess());
        output.store("magic_data", CompoundTag.CODEC, tag);
        return true;
    }
}