package io.redspace.ironsspellbooks.item;
import net.minecraft.world.InteractionResult;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.config.ServerConfigs;
import io.redspace.ironsspellbooks.registries.ComponentRegistry;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

import java.util.List;
import java.util.Optional;

public class FurledMapItem extends Item {

    public FurledMapItem(Item.Properties properties) {
        super(properties);
    }

    @Deprecated
    public FurledMapItem() {
        this(new Item.Properties().stacksTo(1));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level instanceof ServerLevel serverlevel) {
            level.playSound(null, player, SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, player.getSoundSource(), 1.0F, 1.0F);
            ItemStack itemStack = player.getItemInHand(hand);
            player.getCooldowns().addCooldown(itemStack, 50);

            if (itemStack.has(ComponentRegistry.FURLED_MAP_COMPONENT)) {
                var furledMapData = itemStack.get(ComponentRegistry.FURLED_MAP_COMPONENT);
                ResourceKey<Structure> structureResourceKey = ResourceKey.create(Registries.STRUCTURE, furledMapData.destinationResource);
                var holder = serverlevel.registryAccess().lookupOrThrow(Registries.STRUCTURE).get(structureResourceKey.identifier()).map(HolderSet::direct);
                if (furledMapData.dimension().isPresent()) {
                    var dimensionRestriction = furledMapData.dimension().get();
                    if (!serverlevel.dimension().equals(dimensionRestriction)) {
                        ((ServerPlayer) player).connection.send(new ClientboundSetActionBarTextPacket(Component.translatable("item.irons_spellbooks.furled_map.dimension_fail").withStyle(ChatFormatting.RED)));
                        return InteractionResult.FAIL;
                    }
                }
                if (holder.isPresent()) {
                    Pair<BlockPos, Holder<Structure>> pair = serverlevel.getChunkSource().getGenerator().findNearestMapStructure(serverlevel, holder.get(), player.blockPosition(), 100, ServerConfigs.FURLED_MAPS_SKIP_CHUNKS.get());
                    if (pair != null) {
                        var blockpos = pair.getFirst();
                        ItemStack mapStack = MapItem.create(serverlevel, blockpos.getX(), blockpos.getZ(), (byte) 2, true, true);
                        MapItem.renderBiomePreviewMap(serverlevel, mapStack);
                        String targetMarker = structureResourceKey.identifier().equals(IronsSpellbooks.id("citadel"))
                                ? "irons_spellbooks_citadel_target" : "red_x";
                        MapItemSavedData.addTargetDecoration(mapStack, blockpos, targetMarker, MapDecorationTypes.RED_X);
                        furledMapData.descriptionOverride.ifPresent(component -> mapStack.set(DataComponents.CUSTOM_NAME, component));

                        replaceItem(player, mapStack, hand);
                        return (level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME);
                    }
                }
            }
            replaceItem(player, new ItemStack(Items.MAP), hand);
        }
        return super.use(level, player, hand);
    }

    private static void replaceItem(Player player, ItemStack itemStack, InteractionHand hand) {
        boolean flag = player.getAbilities().instabuild;
        if (!flag) {
            //dumb hardcode becuase create filled results isnt working :/
            player.setItemInHand(hand, itemStack);
        } else {
            player.getInventory().add(itemStack);
        }
    }

    public static final ResourceKey<Level> OVERWORLD = ResourceKey.create(Registries.DIMENSION, Identifier.withDefaultNamespace("overworld"));
    public static final ResourceKey<Level> NETHER = ResourceKey.create(Registries.DIMENSION, Identifier.withDefaultNamespace("the_nether"));

    public static ItemStack of(Identifier structure, MutableComponent descriptor) {
        ItemStack itemStack = new ItemStack(ItemRegistry.FURLED_MAP.get());
        FurledMapData.set(itemStack, new FurledMapData(structure, Optional.empty(), Optional.of(descriptor)));
        FurledMapData.setLoreHelper(itemStack, Component.translatable("item.irons_spellbooks.furled_map_descriptor_framing", descriptor).setStyle(Style.EMPTY.withColor(ChatFormatting.GOLD)));
        return itemStack;
    }

    public static ItemStack of(Identifier structure, ResourceKey<Level> exclusiveDimension, MutableComponent descriptor) {
        return of(structure, exclusiveDimension, descriptor, false);
    }

    public static ItemStack of(Identifier structure, ResourceKey<Level> exclusiveDimension, MutableComponent descriptor, boolean ancient) {
        ItemStack itemStack = new ItemStack(ancient ? ItemRegistry.ANCIENT_FURLED_MAP.get() : ItemRegistry.FURLED_MAP.get());
        FurledMapData.set(itemStack, new FurledMapData(structure, Optional.of(exclusiveDimension), Optional.of(descriptor)));
        FurledMapData.setLoreHelper(itemStack, Component.translatable("item.irons_spellbooks.furled_map_descriptor_framing", descriptor).setStyle(Style.EMPTY.withColor(ChatFormatting.GOLD)));
        return itemStack;
    }


    public record FurledMapData(Identifier destinationResource, Optional<ResourceKey<Level>> dimension,
                                Optional<Component> descriptionOverride) {
        public static final Codec<FurledMapData> CODEC = RecordCodecBuilder.create(builder -> builder.group(
                Identifier.CODEC.fieldOf("destination").forGetter(FurledMapData::destinationResource),
                ResourceKey.codec(Registries.DIMENSION).optionalFieldOf("dimension").forGetter(FurledMapData::dimension),
                ComponentSerialization.CODEC.optionalFieldOf("descriptionOverride").forGetter(FurledMapData::descriptionOverride)
        ).apply(builder, FurledMapData::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, Identifier> RESOURCELOCATION_STREAM_CODEC = StreamCodec.of((buf, loc) -> buf.writeUtf(loc.toString()), (buf) -> Identifier.parse(buf.readUtf()));
        public static final StreamCodec<RegistryFriendlyByteBuf, FurledMapData> STREAM_CODEC = StreamCodec.composite(
                RESOURCELOCATION_STREAM_CODEC,
                FurledMapData::destinationResource,
                ByteBufCodecs.optional(ResourceKey.streamCodec(Registries.DIMENSION)),
                FurledMapData::dimension,
                ByteBufCodecs.optional(ComponentSerialization.STREAM_CODEC),
                FurledMapData::descriptionOverride,
                FurledMapData::new);

        public static boolean has(ItemStack stack) {
            return stack.has(ComponentRegistry.FURLED_MAP_COMPONENT);
        }

        public static FurledMapData get(ItemStack stack) {
            return stack.get(ComponentRegistry.FURLED_MAP_COMPONENT);
        }

        public static void set(ItemStack stack, FurledMapData data) {
            stack.set(ComponentRegistry.FURLED_MAP_COMPONENT, data);
        }

        public static void setLoreHelper(ItemStack stack, Component line) {
            stack.set(DataComponents.LORE, new ItemLore(List.of(line)));
        }

        @Override
        public boolean equals(Object obj) {
            return obj == this || (obj instanceof FurledMapData data && data.destinationResource.equals(this.destinationResource) && data.descriptionOverride.equals(this.descriptionOverride));
        }

        @Override
        public int hashCode() {
            return this.destinationResource.hashCode() + this.descriptionOverride.hashCode() * 31;
        }
    }
}
