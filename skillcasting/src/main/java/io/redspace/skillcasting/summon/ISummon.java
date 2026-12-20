package io.redspace.skillcasting.summon;

import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

public interface ISummon {
    void onUnsummon();

    default @Nullable Entity getSummoner() {
        return SummonHelper.getOwner((Entity) this);
    }
}
