package io.redspace.ironsspellbooks.entity.armor;

import com.geckolib.animatable.GeoItem;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoArmorRenderer;
import io.redspace.ironsspellbooks.entity.mobs.HumanoidGeoRenderState;
import net.minecraft.world.item.Item;

/**
 * GeckoLib 5.5 armor renderer for the 26.3 render-state pipeline.
 * The renderer keeps the original geo model and delegates standard armor
 * segment placement to GeckoLib's new equipment submit pipeline.
 */
public class GenericCustomArmorRenderer<T extends Item & GeoItem> extends GeoArmorRenderer<T, HumanoidGeoRenderState> {
    public GenericCustomArmorRenderer(GeoModel<T> model) {
        super(model);
    }
}
