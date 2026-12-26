package io.redspace.ironsspellbooks.spells;

import com.google.common.util.concurrent.AtomicDouble;
import com.mojang.serialization.Codec;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.config.ServerConfigs;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.StringRepresentable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public enum SpellRarity implements StringRepresentable {
    COMMON(0),
    UNCOMMON(1),
    RARE(2),
    EPIC(3),
    LEGENDARY(4)/*,
    MYTHIC(5),
    ANCIENT(6)*/;

    private final int value;
    public static final Codec<SpellRarity> CODEC = StringRepresentable.fromEnum(SpellRarity::values);

    SpellRarity(final int newValue) {
        value = newValue;
    }

    public int getValue() {
        return this.value;
    }

    public MutableComponent getDisplayName() {
        return DISPLAYS[getValue()];
    }

    private static List<Double> rawRarityConfig;
    private static List<Double> rarityConfig = null;

    public static List<Double> getRawRarityConfig() {
        if (rarityConfig == null) {
            rawRarityConfig = SpellRarity.getRawRarityConfigInternal();
        }
        return rawRarityConfig;
    }

    private static List<Double> getRawRarityConfigInternal() {
        var fromConfig = (List<Double>) ServerConfigs.RARITY_CONFIG.get();

        if (fromConfig.size() != 5) {
            var configDefault = (List<Double>) ServerConfigs.RARITY_CONFIG.getDefault();
            IronsSpellbooks.LOGGER.info("INVALID RARITY CONFIG FOUND (Size != 5): {} FALLING BACK TO DEFAULT: {}", fromConfig, configDefault);
            return configDefault;
        }

        if (fromConfig.stream().mapToDouble(a -> a).sum() != 1) {
            var configDefault = (List<Double>) ServerConfigs.RARITY_CONFIG.getDefault();
            IronsSpellbooks.LOGGER.info("INVALID RARITY CONFIG FOUND (Values must add up to 1): {} FALLING BACK TO DEFAULT: {}", fromConfig, configDefault);
            return configDefault;
        }

        return fromConfig;
    }

    public static List<Double> getRarityConfig() {
        if (rarityConfig == null) {
            var counter = new AtomicDouble();
            rarityConfig = new ArrayList<>();
            getRawRarityConfig().forEach(item -> {
                rarityConfig.add(counter.addAndGet(item));
            });
        }

        return rarityConfig;
    }

    /**
     * @return Returns positive if the other is less rare, negative if it is more rare, and zero if they are equal
     */
    public int compareRarity(SpellRarity other) {
        return Integer.compare(this.getValue(), other.getValue());
    }

    public ChatFormatting getChatFormatting() {
        return switch (this) {
            case COMMON -> ChatFormatting.GRAY;
            case UNCOMMON -> ChatFormatting.GREEN;
            case RARE -> ChatFormatting.AQUA;
            case EPIC -> ChatFormatting.LIGHT_PURPLE;
            case LEGENDARY -> ChatFormatting.GOLD;
        };
    }

    private final MutableComponent[] DISPLAYS = {
            Component.translatable("rarity.irons_spellbooks.common").withStyle(ChatFormatting.GRAY),
            Component.translatable("rarity.irons_spellbooks.uncommon").withStyle(ChatFormatting.GREEN),
            Component.translatable("rarity.irons_spellbooks.rare").withStyle(ChatFormatting.AQUA),
            Component.translatable("rarity.irons_spellbooks.epic").withStyle(ChatFormatting.LIGHT_PURPLE),
            Component.translatable("rarity.irons_spellbooks.legendary").withStyle(ChatFormatting.GOLD),
            Component.translatable("rarity.irons_spellbooks.mythic").withStyle(ChatFormatting.GOLD),
            Component.translatable("rarity.irons_spellbooks.ancient").withStyle(ChatFormatting.GOLD),
    };

    @Override
    public String getSerializedName() {
        return this.name().toLowerCase(Locale.ROOT);
    }
}
