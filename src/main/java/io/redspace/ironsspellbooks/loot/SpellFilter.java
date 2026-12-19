package io.redspace.ironsspellbooks.loot;


import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;

public class SpellFilter {
    SchoolType schoolType = null;
    List<AbstractSpell> spells = new ArrayList<>();
    final boolean force;

    static final Map<SchoolType, List<AbstractSpell>> SPELLS_FOR_SCHOOL = new HashMap<>();
    static final Map<SchoolType, List<AbstractSpell>> SPELLS_FOR_SCHOOL_FORCED = new HashMap<>();

    public SpellFilter(boolean force, SchoolType schoolType) {
        this.force = force;
        this.schoolType = schoolType;
    }

    public SpellFilter(SchoolType type) {
        this(false, type);
    }

    public SpellFilter(boolean force, List<AbstractSpell> spells) {
        this.force = force;
        this.spells = spells;
    }

    public SpellFilter(List<AbstractSpell> spells) {
        this(false, spells);
    }

    public SpellFilter() {
        this.force = false;
    }

//    private static final Codec<SpellFilter> SCHOOL_CODEC = RecordCodecBuilder.create(builder -> builder.group(
//                    Codec.BOOL.optionalFieldOf("force", false).forGetter(f -> f.force),
//                    SchoolRegistry.REGISTRY.byNameCodec().fieldOf("school").forGetter(f -> f.schoolType)).apply(builder, SpellFilter::new));
//    private static final Codec<SpellFilter> SPELLS_CODEC = RecordCodecBuilder.create(builder -> builder.group(
//                    Codec.BOOL.optionalFieldOf("force", false).forGetter(f -> f.force),
//                    Codec.list(SpellRegistry.REGISTRY.byNameCodec()).fieldOf("spells").forGetter(f -> f.spells)).apply(builder, SpellFilter::new));
//
//    private static final Codec<SpellFilter> NO_FILTER_CODEC = Codec.unit(new SpellFilter());
//    public static final Codec<SpellFilter> CODEC = CodecHelper.withAlternative(SCHOOL_CODEC, SPELLS_CODEC);

    @Override
    public boolean equals(Object other) {
        return other instanceof SpellFilter filter && force == filter.force && Objects.equals(schoolType, filter.schoolType) && spells.equals(filter.spells);
    }

    @Override
    public int hashCode() {
        return Objects.hash(force, schoolType, spells);
    }

    private boolean isSpellAllowed(AbstractSpell spell) {
        return spell.isEnabled() && (force || spell.allowLooting());
    }

    public List<AbstractSpell> getApplicableSpells() {
        if (!spells.isEmpty()) {
            return spells.stream().filter(AbstractSpell::isEnabled).toList();
        } else if (schoolType != null) {
            if (force) {
                return SPELLS_FOR_SCHOOL_FORCED.computeIfAbsent(this.schoolType,
                        school -> SpellRegistry.getSpellsForSchool(school).stream().filter(AbstractSpell::isEnabled).toList()
                );
            } else {
                return SPELLS_FOR_SCHOOL.computeIfAbsent(this.schoolType,
                        school -> SpellRegistry.getSpellsForSchool(school).stream().filter(this::isSpellAllowed).toList()
                );
            }
        } else {
            return SpellRegistry.getEnabledSpells().stream().filter(this::isSpellAllowed).toList();
        }
    }

    public AbstractSpell getRandomSpell(RandomSource random, Predicate<AbstractSpell> filter) {
        var spells = getApplicableSpells().stream().filter(filter).toList();
        if (spells.isEmpty()) {
            return SpellRegistry.none();
        }
        return spells.get(random.nextInt(spells.size()));
    }

    public AbstractSpell getRandomSpell(RandomSource randomSource) {
        return getRandomSpell(randomSource, (spell -> spell.isEnabled() && spell != SpellRegistry.none() && spell.allowLooting()));
    }

    private static SpellFilter deserializeActualObject(JsonObject json) {
        boolean force = GsonHelper.isValidNode(json, "force") && GsonHelper.getAsBoolean(json, "force");
        if (GsonHelper.isValidNode(json, "school")) {
            var schoolType = GsonHelper.getAsString(json, "school");
            return new SpellFilter(force, SchoolRegistry.getSchool(ResourceLocation.parse(schoolType)));
        } else if (GsonHelper.isArrayNode(json, "spells")) {
            var spellsFromJson = GsonHelper.getAsJsonArray(json, "spells");
            List<AbstractSpell> applicableSpellList = new ArrayList<>();
            for (JsonElement element : spellsFromJson) {
                String spellId = element.getAsString();

                var spell = SpellRegistry.getSpell(spellId);

                if (spell != SpellRegistry.none()) {
                    applicableSpellList.add(spell);
                }
            }
            return new SpellFilter(force, applicableSpellList);
        } else {
            return new SpellFilter();
        }
    }

    public static SpellFilter deserializeSpellFilter(JsonObject json) {
        if (json.has("spell_filter")) {
            return deserializeActualObject(json.getAsJsonObject("spell_filter"));
        } else {
            // legacy compat
            return deserializeActualObject(json);
        }
    }

    public void serialize(final JsonObject json) {
        JsonObject filter = new JsonObject();
        if (schoolType != null) {
            filter.addProperty("school", schoolType.getId().toString());
        } else if (!spells.isEmpty()) {
            JsonArray elements = new JsonArray();

            for (AbstractSpell spell : spells) {
                elements.add(spell.getSpellId());
            }

            filter.add("spells", elements);
        }
        if (force) {
            filter.addProperty("force", true);
        }
        if (filter.size() > 0) {
            json.add("spell_filter", filter);
        }
    }
}