package io.redspace.ironsspellbooks.entity.armor;

import net.minecraft.client.Minecraft;
import net.minecraft.world.item.Item;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.DyedItemColor;
import com.geckolib.animatable.GeoItem;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoArmorRenderer;

/** Uses the 26.3 render-state armor hook to apply the item's dye color. */
public class DyeableArmorRenderer<T extends Item & GeoItem> extends GenericCustomArmorRenderer<T> {
    public DyeableArmorRenderer(GeoModel<T> model) {
        super(model);
    }

    @Override
    public int getRenderColor(T animatable, GeoArmorRenderer.RenderData renderData, float partialTick) {
        return renderData.itemStack().getOrDefault(DataComponents.DYED_COLOR, new DyedItemColor(DyedItemColor.LEATHER_COLOR)).rgb() | 0xFF000000;
    }
}