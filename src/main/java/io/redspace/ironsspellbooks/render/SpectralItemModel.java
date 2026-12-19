package io.redspace.ironsspellbooks.render;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

public class SpectralItemModel implements ItemModel {
    private static final Field LAYERS = field(ItemStackRenderState.class, "layers");
    private static final Field ACTIVE_LAYER_COUNT = field(ItemStackRenderState.class, "activeLayerCount");
    private static final Field QUADS = field(ItemStackRenderState.LayerRenderState.class, "quads");
    private static volatile boolean reflectionWarningLogged;
    private final ItemModel original;

    public SpectralItemModel(ItemModel original) {
        this.original = original;
    }

    @Override
    public void update(ItemStackRenderState output, ItemStack item, ItemModelResolver resolver,
                       ItemDisplayContext displayContext, @Nullable ClientLevel level,
                       @Nullable ItemOwner owner, int seed) {
        original.update(output, item, resolver, displayContext, level, owner, seed);
        if (LAYERS == null || ACTIVE_LAYER_COUNT == null || QUADS == null) {
            warnReflectionFailure(null);
            return;
        }
        try {
            Object[] layers = (Object[])LAYERS.get(output);
            int count = ACTIVE_LAYER_COUNT.getInt(output);
            for (int i = 0; i < count; i++) {
                ItemStackRenderState.LayerRenderState layer = (ItemStackRenderState.LayerRenderState)layers[i];
                ItemQuads quads = (ItemQuads)QUADS.get(layer);
                if (quads != null && !quads.isEmpty()) {
                    QUADS.set(layer, spectralQuads(quads));
                }
            }
        } catch (ReflectiveOperationException exception) {
            warnReflectionFailure(exception);
        }
    }

    private static ItemQuads spectralQuads(ItemQuads original) {
        var spectralType = RenderTypes.energySwirl(TextureAtlas.LOCATION_BLOCKS, 0, 0);
        List<BakedQuad> converted = new ArrayList<>(original.all().size());
        for (BakedQuad quad : original.all()) {
            BakedQuad.MaterialInfo info = quad.materialInfo();
            BakedQuad.MaterialInfo spectralInfo = new BakedQuad.MaterialInfo(
                    info.sprite(), info.layer(), spectralType, info.itemGlintRenderType(),
                    info.itemGlintSpecialRenderType(), info.tintIndex(), info.shadeDirectionOverride(),
                    info.lightEmission(), info.ambientOcclusion());
            converted.add(new BakedQuad(quad.position0(), quad.position1(), quad.position2(), quad.position3(),
                    quad.packedUV0(), quad.packedUV1(), quad.packedUV2(), quad.packedUV3(), quad.direction(),
                    spectralInfo, quad.bakedNormals(), quad.bakedColors()));
        }
        return ItemQuads.split(converted);
    }

    private static Field field(Class<?> owner, String name) {
        try {
            Field field = owner.getDeclaredField(name);
            field.setAccessible(true);
            return field;
        } catch (ReflectiveOperationException | RuntimeException exception) {
            return null;
        }
    }

    private static void warnReflectionFailure(Exception exception) {
        if (!reflectionWarningLogged) {
            reflectionWarningLogged = true;
            IronsSpellbooks.LOGGER.warn("Could not apply the spectral item render type to the 26.3 item render state; using the original item model.", exception);
        }
    }
}
