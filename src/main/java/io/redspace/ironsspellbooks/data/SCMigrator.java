package io.redspace.ironsspellbooks.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.registries.SpellRegistry;
import io.redspace.skillcasting.data.AbstractSkill;
import io.redspace.skillcasting.data.skill.ISkillContainer;
import io.redspace.skillcasting.data.skill.SkillContainer;
import io.redspace.skillcasting.data.skill.SkillData;
import io.redspace.skillcasting.data.skill.SkillSlot;
import net.minecraft.resources.ResourceLocation;

import java.util.Optional;

// todo(legacy-data): between MC versions; codecs for the legacy ISB_Spells NBT layout. Remove with SPELL_CONTAINER at the 26.x port
public class SCMigrator {
    //Container Root
    public static final String SPELL_SLOT_CONTAINER = "ISB_Spells";
    public static final String SPELL_DATA = "data";
    public static final String MAX_SLOTS = "maxSpells";
    public static final String MUST_EQUIP = "mustEquip";
    public static final String IMPROVED = "improved";
    public static final String SPELL_WHEEL = "spellWheel";

    //Slot Data
    public static final String SLOT_INDEX = "index";
    public static final String SPELL_ID = "id";
    public static final String SPELL_LEVEL = "level";
    public static final String SPELL_LOCKED = "locked";

    private static final Codec<AbstractSkill> SPELL_CODEC = ResourceLocation.CODEC.comapFlatMap(
            id -> Optional.<AbstractSkill>ofNullable(SpellRegistry.getSpell(id))
                    .map(DataResult::success)
                    .orElseGet(() -> DataResult.error(() -> "Unknown spell id: " + id)),
            AbstractSkill::getSkillId);

    public static final Codec<SkillSlot> SPELL_SLOT_CODEC = RecordCodecBuilder.create(builder -> builder.group(
            SPELL_CODEC.fieldOf(SPELL_ID).forGetter(SkillSlot::getSkill),
            Codec.INT.fieldOf(SLOT_INDEX).forGetter(SkillSlot::index),
            Codec.INT.fieldOf(SPELL_LEVEL).forGetter(SkillSlot::getLevel),
            Codec.BOOL.optionalFieldOf(SPELL_LOCKED, false).forGetter(SkillSlot::isLocked)
    ).apply(builder, (spell, index, lvl, lock) -> SkillSlot.of(new SkillData(spell, lvl, lock), index)));

    public static final Codec<ISkillContainer> CODEC = RecordCodecBuilder.create(builder -> builder.group(
            Codec.intRange(0, ISkillContainer.MAX_SIZE).fieldOf(MAX_SLOTS).forGetter(ISkillContainer::getMaxSkillCount),
            Codec.BOOL.fieldOf(SPELL_WHEEL).forGetter(ISkillContainer::isSkillWheel),
            Codec.BOOL.fieldOf(MUST_EQUIP).forGetter(ISkillContainer::mustEquip),
            Codec.list(SPELL_SLOT_CODEC).promotePartial(error -> IronsSpellbooks.LOGGER.warn("Dropped unreadable legacy spell slots: {}", error)).fieldOf(SPELL_DATA).forGetter(ISkillContainer::getActiveSkills)
    ).apply(builder, (count, wheel, equip, slots) -> SkillContainer.fromSerialized(count, wheel, equip,
            slots.stream().filter(slot -> slot.index() >= 0 && slot.index() < count).toList())));
}
