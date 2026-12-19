package io.redspace.ironsspellbooks.render;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Optional;

public abstract class NBTOverrideItemModel implements ItemModel {
    private final ItemModel original;
    private final Map<Identifier, ItemModel> availableModels;

    protected NBTOverrideItemModel(ItemModel original, Map<Identifier, ItemModel> availableModels) {
        this.original = original;
        this.availableModels = availableModels;
    }

    abstract Optional<Identifier> getModelFromStack(ItemStack itemStack);

    @Override
    public void update(ItemStackRenderState output, ItemStack item, ItemModelResolver resolver,
                       ItemDisplayContext displayContext, @Nullable ClientLevel level,
                       @Nullable ItemOwner owner, int seed) {
        Identifier key = getModelFromStack(item).orElse(null);
        ItemModel alternate = key == null ? null : this.availableModels.get(key);
        if (alternate == null && key != null) {
            String path = key.getPath();
            if (path.startsWith("item/")) {
                alternate = this.availableModels.get(Identifier.fromNamespaceAndPath(key.getNamespace(), path.substring(5)));
            } else {
                // 26.3 baking can expose item-definition models under either id form.
                alternate = this.availableModels.get(Identifier.fromNamespaceAndPath(key.getNamespace(), "item/" + path));
            }
        }
        (alternate != null ? alternate : original).update(output, item, resolver, displayContext, level, owner, seed);
    }
}
