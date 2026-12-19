package io.redspace.ironsspellbooks.fluids;

import net.minecraft.resources.Identifier;

public class SimpleTintedClientFluidType extends SimpleClientFluidType {
    final int color;

    public SimpleTintedClientFluidType(Identifier texture, int color) {
        super(texture);
        this.color = color | 0xFF000000; // force full opacity
    }


    public int getTintColor() {
        return color;
    }
}
