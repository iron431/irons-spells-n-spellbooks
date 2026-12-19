package io.redspace.ironsspellbooks.util;

import io.redspace.ironsspellbooks.entity.spells.portal.PortalPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

public class NBT {
//    public static GlobalPos readGlobalPos(CompoundTag compoundTag) {
//        var resourcelocation = Identifier.fromNamespaceAndPath(compoundTag.getStringOr("res", ""));
//        var posTag = (CompoundTag) compoundTag.get("pos");
//        var blockPos = NbtUtils.readBlockPos(posTag);
//        var resourceKey = ResourceKey.create(Registries.DIMENSION, resourcelocation);
//        return GlobalPos.of(resourceKey, blockPos);
//    }

//    public static CompoundTag writeGlobalPos(GlobalPos globalPos) {
//        var tag = new CompoundTag();
//        tag.putString("res", globalPos.dimension().identifier().toString());
//
//        var posTag = NbtUtils.writeBlockPos(globalPos.pos());
//        tag.put("pos", posTag);
//
//        return tag;
//    }

    public static CompoundTag writePortalPos(PortalPos globalPos) {
        var tag = new CompoundTag();
        tag.putString("res", globalPos.dimension().identifier().toString());

        var posTag = writeVec3Pos(globalPos.pos());
        tag.put("pos", posTag);

        tag.putFloat("rot", globalPos.rotation());

        return tag;
    }

    public static PortalPos readPortalPos(CompoundTag compoundTag) {
        var resourcelocation = Identifier.parse(compoundTag.getStringOr("res", ""));
        var posTag = (CompoundTag) compoundTag.get("pos");
        var pos = readVec3(posTag);
        var resourceKey = ResourceKey.create(Registries.DIMENSION, resourcelocation);
        var rotation = compoundTag.getFloatOr("rot", 0f);
        return PortalPos.of(resourceKey, pos, rotation);
    }

    public static Vec3 readVec3(CompoundTag pTag) {
        return new Vec3(pTag.getDoubleOr("X", 0d), pTag.getDoubleOr("Y", 0d), pTag.getDoubleOr("Z", 0d));
    }

    public static CompoundTag writeVec3Pos(Vec3 pPos) {
        CompoundTag compoundtag = new CompoundTag();
        compoundtag.putDouble("X", pPos.x);
        compoundtag.putDouble("Y", pPos.y);
        compoundtag.putDouble("Z", pPos.z);
        return compoundtag;
    }
}
