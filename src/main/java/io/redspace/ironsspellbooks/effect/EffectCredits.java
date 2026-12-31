package io.redspace.ironsspellbooks.effect;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.redspace.ironsspellbooks.registries.DataAttachmentRegistry;
import io.redspace.skillcasting.cast.CasterId;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.SequencedMap;

public record EffectCredits(Map<Holder<MobEffect>, SequencedMap<CasterId, Integer>> stacks) {
    // a CasterId cannot be an NBT map key
    private static final Codec<SequencedMap<CasterId, Integer>> CASTER_STACKS_CODEC = RecordCodecBuilder.<Map.Entry<CasterId, Integer>>create(instance -> instance.group(
            CasterId.CODEC.fieldOf("caster").forGetter(Map.Entry::getKey),
            Codec.INT.fieldOf("stacks").forGetter(Map.Entry::getValue)
    ).apply(instance, Map::entry)).listOf().xmap(EffectCredits::toCasterStacks, casterStacks -> List.copyOf(casterStacks.entrySet()));

    public static final Codec<EffectCredits> CODEC = Codec.unboundedMap(BuiltInRegistries.MOB_EFFECT.holderByNameCodec(), CASTER_STACKS_CODEC)
            .xmap(EffectCredits::new, EffectCredits::stacks);

    public EffectCredits {
        stacks = Map.copyOf(stacks);
    }

    public static void addStacks(LivingEntity victim, MobEffectInstance instance, CasterId caster, int stacks) {
        victim.addEffect(instance);
        Holder<MobEffect> effect = instance.getEffect();
        if (!victim.hasEffect(effect)) {
            return;
        }
        LinkedHashMap<CasterId, Integer> casterStacks = new LinkedHashMap<>(getStacks(victim, effect));
        Integer previous = casterStacks.remove(caster);
        casterStacks.put(caster, previous == null ? stacks : previous + stacks);
        Map<Holder<MobEffect>, SequencedMap<CasterId, Integer>> credits = new HashMap<>(victim.getData(DataAttachmentRegistry.EFFECT_CREDITS).stacks());
        credits.put(effect, Collections.unmodifiableSequencedMap(casterStacks));
        victim.setData(DataAttachmentRegistry.EFFECT_CREDITS, new EffectCredits(credits));
    }

    public static SequencedMap<CasterId, Integer> getStacks(LivingEntity victim, Holder<MobEffect> effect) {
        SequencedMap<CasterId, Integer> casterStacks = victim.getExistingData(DataAttachmentRegistry.EFFECT_CREDITS)
                .map(credits -> credits.stacks().get(effect))
                .orElse(null);
        return casterStacks != null ? casterStacks : Collections.unmodifiableSequencedMap(new LinkedHashMap<>());
    }

    public static void clear(LivingEntity victim, Holder<MobEffect> effect) {
        victim.getExistingData(DataAttachmentRegistry.EFFECT_CREDITS).ifPresent(current -> {
            Map<Holder<MobEffect>, SequencedMap<CasterId, Integer>> credits = new HashMap<>(current.stacks());
            credits.remove(effect);
            if (credits.isEmpty()) {
                victim.removeData(DataAttachmentRegistry.EFFECT_CREDITS);
            } else {
                victim.setData(DataAttachmentRegistry.EFFECT_CREDITS, new EffectCredits(credits));
            }
        });
    }

    private static SequencedMap<CasterId, Integer> toCasterStacks(List<Map.Entry<CasterId, Integer>> entries) {
        LinkedHashMap<CasterId, Integer> casterStacks = new LinkedHashMap<>();
        entries.forEach(entry -> casterStacks.put(entry.getKey(), entry.getValue()));
        return Collections.unmodifiableSequencedMap(casterStacks);
    }
}
