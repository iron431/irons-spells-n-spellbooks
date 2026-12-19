package io.redspace.ironsspellbooks.datagen.tags;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.registries.EntityRegistry;
import io.redspace.ironsspellbooks.util.ModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public class IronEntityTypeTagsProvider extends EntityTypeTagsProvider {
    public IronEntityTypeTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, IronsSpellbooks.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(@NotNull HolderLookup.Provider provider) {
        tag(Tags.EntityTypes.BOSSES)
            .add(
                EntityRegistry.DEAD_KING.get(),
                EntityRegistry.FIRE_BOSS.get()
            );

        tag(ModTags.ALWAYS_HEAL)
            .add(
                EntityType.IRON_GOLEM,
                EntityType.VILLAGER,
                EntityType.PIG,
                EntityType.SHEEP,
                EntityType.COW,
                EntityType.CHICKEN,
                EntityType.WOLF,
                EntityType.CAT,
                EntityType.WANDERING_TRADER
            )
            .addOptional(new ResourceLocation("guardvillagers", "guard"));

        tag(ModTags.CANT_PARRY).add(EntityRegistry.BLACK_HOLE.get());

        tag(ModTags.CANT_PRODUCE_BLOOD)
            .addOptional(new ResourceLocation("dummmmmmy", "target_dummy"));

        tag(ModTags.CANT_RICOCHET);

        tag(ModTags.CANT_ROOT).addTag(Tags.EntityTypes.BOSSES);

        tag(ModTags.CANT_USE_PORTAL)
            .add(
                EntityRegistry.PORTAL.get(),
                EntityRegistry.DEAD_KING_CORPSE.get()
            )
            .addTag(Tags.EntityTypes.BOSSES);

        tag(ModTags.GUIDING_BOLT_IMMUNE).add(EntityRegistry.FIERY_DAGGER_PROJECTILE.get());

        tag(ModTags.INFERNAL_ALLIES)
            .add(
                EntityRegistry.KEEPER.get(),
                EntityRegistry.FIRE_BOSS.get(),
                EntityRegistry.CURSED_ARMOR_STAND.get(),
                EntityRegistry.OMINOUS_FIRE_ORB.get()
            );

        tag(ModTags.SUMMONS)
            .add(
                EntityRegistry.SUMMONED_VEX.get(),
                EntityRegistry.SUMMONED_ZOMBIE.get(),
                EntityRegistry.SUMMONED_SKELETON.get(),
                EntityRegistry.SUMMONED_POLAR_BEAR.get(),
                EntityRegistry.SPECTRAL_STEED.get()
            );

        tag(ModTags.VILLAGE_ALLIES)
            .add(
                EntityType.IRON_GOLEM,
                EntityType.VILLAGER,
                EntityRegistry.PRIEST.get()
            )
            .addOptional(new ResourceLocation("guardvillagers", "guard"));

        tag(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("minecraft", "inverted_healing_and_harm"))).add(EntityRegistry.DEAD_KING.get());
    }
}
