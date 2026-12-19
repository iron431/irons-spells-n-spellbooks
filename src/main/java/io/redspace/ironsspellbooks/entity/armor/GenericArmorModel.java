package io.redspace.ironsspellbooks.entity.armor;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.item.armor.ExtendedArmorItem;
import io.redspace.ironsspellbooks.registries.ComponentRegistry;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;
import com.geckolib.cache.GeckoLibResources;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.world.item.ItemStack;
import com.geckolib.model.DefaultedItemGeoModel;
import com.geckolib.renderer.GeoArmorRenderer;

import java.util.HashMap;
import java.util.Map;

public class GenericArmorModel<T extends ExtendedArmorItem> extends DefaultedItemGeoModel<T> {
    record ModelVariantResult(Identifier location, boolean validated) {
    }

    private final Identifier model; //(IronsSpellbooks.MODID, "geo/shadowwalker_armor");

    private final Identifier texture; //(IronsSpellbooks.MODID, "textures/models/armor/shadowwalker.png");

    private static final DataTicket<ItemStack> ITEM_STACK = DataTicket.create("irons_spellbooks:armor_item_stack", ItemStack.class);
    private static final Identifier ANIMATION = Identifier.fromNamespaceAndPath(IronsSpellbooks.MODID, "wizard_armor_animation");
    private final Map<String, ModelVariantResult> modelVariants;

    public GenericArmorModel(String modid, String name) {
        super(Identifier.fromNamespaceAndPath(IronsSpellbooks.MODID, ""));
        this.model = Identifier.fromNamespaceAndPath(modid, String.format("geo/%s_armor", name));
        this.texture = Identifier.fromNamespaceAndPath(modid, String.format("textures/models/armor/%s.png", name));
        this.modelVariants = new HashMap<>();
    }

    public GenericArmorModel(String name) {
        this(IronsSpellbooks.MODID, name);
    }

    public GenericArmorModel<T> variants(Map<String, Identifier> modelVariants) {
        modelVariants.forEach((string, location) -> this.modelVariants.put(string, new ModelVariantResult(location, false)));
        return this;
    }

    @Override
    public void addAdditionalStateData(T animatable, Object instance, GeoRenderState renderState) {
        if (instance instanceof GeoArmorRenderer.RenderData data) {
            renderState.addGeckolibData(ITEM_STACK, data.itemStack());
        }
    }

    @Override
    public Identifier getModelResource(GeoRenderState state) {
        ItemStack stack = state.getOrDefaultGeckolibData(ITEM_STACK, ItemStack.EMPTY);
        if (!stack.isEmpty()) {
            String transmogVariant = stack.get(ComponentRegistry.CLOTHING_VARIANT);
            if (transmogVariant != null) {
                var result = modelVariants.get(transmogVariant);
                if (result != null) {
                    if (validateModelLocation(result, transmogVariant)) {
                        return result.location;
                    }
                }
            }
        }
        return model;
    }

    private boolean validateModelLocation(ModelVariantResult result, String transmogVariant) {
        if (result.validated) {
            return true;
        } else {
            if (GeckoLibResources.getBakedModels().cache().containsKey(result.location)) {
                modelVariants.put(transmogVariant, new ModelVariantResult(result.location, true));
                return true;
            } else {
                modelVariants.remove(transmogVariant);
                IronsSpellbooks.LOGGER.error("Could not find model variant location \"{}\", ignoring for the future!", result.location);
            }
        }
        return false;
    }

    @Override
    public Identifier getTextureResource(GeoRenderState state) {
        return texture;
    }

    @Override
    public Identifier getAnimationResource(T animatable) {
        return ANIMATION;
    }
}