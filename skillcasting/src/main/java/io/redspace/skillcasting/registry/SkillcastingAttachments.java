package io.redspace.skillcasting.registry;

import io.redspace.skillcasting.Skillcasting;
import io.redspace.skillcasting.data.SkillcastingData;
import io.redspace.skillcasting.summon.StoredSummons;
import io.redspace.skillcasting.summon.SummonData;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class SkillcastingAttachments {
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, Skillcasting.NAMESPACE);

    private SkillcastingAttachments() {
    }

    public static void register(IEventBus eventBus) {
        ATTACHMENT_TYPES.register(eventBus);
    }

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<SkillcastingData>> SKILLCASTING_DATA =
            ATTACHMENT_TYPES.register("skillcasting_data", () -> AttachmentType
                    .builder(holder -> new SkillcastingData())
                    .serialize(SkillcastingData.CODEC, SkillcastingData::requiresPersistence)
                    .copyOnDeath()
                    .build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<SummonData>> SUMMON_DATA =
            ATTACHMENT_TYPES.register("summon_data", () -> AttachmentType
                    .<SummonData>builder(() -> {
                        throw new IllegalStateException("Summon data has no default; check hasData first");
                    })
                    .serialize(SummonData.CODEC)
                    .build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<StoredSummons>> STORED_SUMMONS =
            ATTACHMENT_TYPES.register("stored_summons", () -> AttachmentType
                    .builder(StoredSummons::new)
                    .serialize(StoredSummons.CODEC, stored -> !stored.isEmpty())
                    .copyOnDeath()
                    .build());
}
