package io.redspace.ironsspellbooks.datagen;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import top.theillusivec4.curios.api.CuriosDataProvider;

import java.util.concurrent.CompletableFuture;

public class IronCuriosProvider extends CuriosDataProvider {
    public IronCuriosProvider(PackOutput output, ExistingFileHelper helper, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(IronsSpellbooks.MODID, output, helper, lookupProvider);
    }

    @Override
    public void generate(HolderLookup.Provider registries, ExistingFileHelper helper) {
        createSlot("spellbook")
                .replace(false)
                .size(1)
                .order(500)
                .icon(ResourceLocation.fromNamespaceAndPath("curios", "slot/spellbook_slot"));
        createSlot("ring").size(2);
        createSlot("necklace").size(1);
        createEntities("iss_entities")
                .addPlayer()
                .addSlots("spellbook", "ring", "necklace");
    }
}
