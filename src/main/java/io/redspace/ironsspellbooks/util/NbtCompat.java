package io.redspace.ironsspellbooks.util;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.Optional;
import java.util.UUID;

public final class NbtCompat {
    private NbtCompat() {}

    public static void putUUID(CompoundTag tag, String key, UUID uuid) {
        if (uuid != null) tag.putString(key, uuid.toString());
    }

    public static void putUUID(CompoundTag tag, String key, Optional<UUID> uuid) {
        uuid.ifPresent(value -> putUUID(tag, key, value));
    }

    public static void putUUID(ValueOutput output, String key, UUID uuid) { if (uuid != null) output.putString(key, uuid.toString()); }
    public static void putUUID(ValueOutput output, String key, Optional<UUID> uuid) { uuid.ifPresent(value -> putUUID(output, key, value)); }
    public static UUID getUUID(ValueInput input, String key) { return input.getString(key).map(value -> { try { return UUID.fromString(value); } catch (IllegalArgumentException ignored) { return null; } }).orElse(null); }

    public static UUID getUUID(CompoundTag tag, String key) {
        return tag.getString(key).map(value -> {
            try { return UUID.fromString(value); } catch (IllegalArgumentException ignored) { return null; }
        }).orElse(null);
    }

    public static StringTag createUUID(UUID uuid) {
        return StringTag.valueOf(uuid.toString());
    }

    public static UUID loadUUID(Tag tag) {
        if (tag instanceof StringTag stringTag) {
            try { return UUID.fromString(stringTag.value()); } catch (IllegalArgumentException ignored) { return null; }
        }
        return null;
    }
}
