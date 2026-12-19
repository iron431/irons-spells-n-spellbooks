package io.redspace.ironsspellbooks.render;

import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import java.util.Map;
import java.util.Optional;

public class ScrollModel extends NBTOverrideItemModel {
    public ScrollModel(ItemModel original, Map<Identifier, ItemModel> availableModels) {
        super(original, availableModels);
    }

    @Override
    Optional<Identifier> getModelFromStack(ItemStack itemStack) {
        if (ISpellContainer.isSpellContainer(itemStack)) {
            var container = ISpellContainer.get(itemStack);
            if (container.getSpellAtIndex(0) != null && container.getSpellAtIndex(0).getSpell() != null) {
                SchoolType school = container.getSpellAtIndex(0).getSpell().getSchoolType();
                return Optional.of(getScrollModelLocation(school));
            }
        }
        return Optional.empty();
    }

    public static Identifier getScrollModelLocation(SchoolType schoolType) {
        return Identifier.fromNamespaceAndPath(schoolType.getId().getNamespace(),
                String.format("item/scroll_%s_model", schoolType.getId().getPath()));
    }
}
