package io.redspace.ironsspellbooks.registries;


import com.mojang.serialization.Codec;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.data.IHolderSensitiveData;
import io.redspace.ironsspellbooks.data.MagicData;
import io.redspace.ironsspellbooks.effect.EchoingStrikesData;
import io.redspace.ironsspellbooks.effect.EffectCredits;
import io.redspace.ironsspellbooks.effect.OakskinData;
import io.redspace.ironsspellbooks.item.armor.IArmorCapeProvider;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.Map;


public class DataAttachmentRegistry {
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, IronsSpellbooks.MODID);

    public static void register(IEventBus eventBus) {
        ATTACHMENT_TYPES.register(eventBus);
    }

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<MagicData>> MAGIC_DATA = ATTACHMENT_TYPES.register("magic_data",
            () -> AttachmentType.builder(MagicData::factory)
                    .serialize(IHolderSensitiveData.serializerFromCodec(MagicData.CODEC))
                    .sync(MagicData.STREAM_CODEC)
                    .copyOnDeath().copyHandler(MagicData::persistentCopy)
                    .build());
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<IArmorCapeProvider.CapeData>> CAPE_DATA = ATTACHMENT_TYPES.register("cape_data",
            () -> AttachmentType.builder((holder) -> new IArmorCapeProvider.CapeData()).build());
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<EchoingStrikesData>> ECHOING_STRIKES_DATA = ATTACHMENT_TYPES.register("echoing_strikes_data",
            () -> AttachmentType.builder(EchoingStrikesData::new).serialize(Codec.INT.xmap(EchoingStrikesData::new, EchoingStrikesData::getHitCount), EchoingStrikesData::hasHitsRemaining).build());
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<OakskinData>> OAKSKIN_FROM_ELIXIR = ATTACHMENT_TYPES.register("oakskin_data",
            () -> AttachmentType.builder(holder -> OakskinData.INSTANCE).serialize(OakskinData.CODEC).build());
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<EffectCredits>> EFFECT_CREDITS = ATTACHMENT_TYPES.register("effect_credits",
            () -> AttachmentType.builder(() -> new EffectCredits(Map.of())).serialize(EffectCredits.CODEC, credits -> !credits.stacks().isEmpty()).build());
}
