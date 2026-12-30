package io.redspace.ironsspellbooks.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.redspace.ironsspellbooks.registries.AttributeRegistry;
import io.redspace.ironsspellbooks.player.SpinAttackType;
import io.redspace.ironsspellbooks.registries.DataAttachmentRegistry;
import io.redspace.ironsspellbooks.events.ChangeManaEvent;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class MagicData implements IHolderSensitiveData {

    public static final Codec<MagicData> CODEC = RecordCodecBuilder.create(builder -> builder.group(
            LearnedSpellData.CODEC.optionalFieldOf("learnedSpells").forGetter(data -> Optional.of(data.getLearnedSpellData())),
            Codec.FLOAT.fieldOf("mana").forGetter(MagicData::getMana),
            Codec.FLOAT.optionalFieldOf("heartstop_damage", 0f).forGetter(MagicData::getHeartStopAccumulatedDamage)
    ).apply(builder, (learnedSpells, mana, heartStopDamage) -> new MagicData(learnedSpells.orElseGet(LearnedSpellData::new), mana, heartStopDamage, SpinAttackType.RIPTIDE)));

    public static final StreamCodec<RegistryFriendlyByteBuf, MagicData> STREAM_CODEC = StreamCodec.composite(
            LearnedSpellData.STREAM_CODEC, MagicData::getLearnedSpellData,
            ByteBufCodecs.FLOAT, MagicData::getMana,
            ByteBufCodecs.FLOAT, MagicData::getHeartStopAccumulatedDamage,
            SpinAttackType.STREAM_CODEC, MagicData::getSpinAttackType,
            MagicData::new
    );

    public MagicData persistentCopy(IAttachmentHolder holder, HolderLookup.Provider provider) {
        MagicData persisted = new MagicData(this.learnedSpellData, 0, 0, SpinAttackType.RIPTIDE);
        persisted.setHolder(holder);
        return persisted;
    }

    private MagicData(LearnedSpellData data, float mana, float heartStopAccumulatedDamage, SpinAttackType spinAttackType) {
        this.learnedSpellData = data;
        this.mana = mana;
        this.heartStopAccumulatedDamage = heartStopAccumulatedDamage;
        this.spinAttackType = spinAttackType;
    }

    public static MagicData factory(IAttachmentHolder attachmentHolder) {
        MagicData data = new MagicData(new LearnedSpellData(), 0, 0, SpinAttackType.RIPTIDE);
        data.setHolder(attachmentHolder);
        return data;
    }

    private @Nullable IAttachmentHolder holder;
    private SpinAttackType spinAttackType;
    private final LearnedSpellData learnedSpellData;
    private float heartStopAccumulatedDamage;
    private float mana;

    public float getHeartStopAccumulatedDamage() {
        return heartStopAccumulatedDamage;
    }

    public void setHeartStopAccumulatedDamage(float heartStopAccumulatedDamage) {
        this.heartStopAccumulatedDamage = heartStopAccumulatedDamage;
        if (holder instanceof ServerPlayer player) {
            player.syncData(DataAttachmentRegistry.MAGIC_DATA);
        }
    }

    public SpinAttackType getSpinAttackType() {
        return spinAttackType;
    }

    public void setSpinAttackType(SpinAttackType spinAttackType) {
        if (this.spinAttackType.equals(spinAttackType)) {
            return;
        }
        this.spinAttackType = spinAttackType;
        if (holder instanceof Entity entity) {
            entity.syncData(DataAttachmentRegistry.MAGIC_DATA);
        }
    }

    public LearnedSpellData getLearnedSpellData() {
        return learnedSpellData;
    }

    public float getMana() {
        return mana;
    }

    public void setMana(float mana) {
        if (!(this.holder instanceof LivingEntity livingEntity)) {
            this.mana = mana;
            return;
        }
        float maxMana = (float) livingEntity.getAttributeValue(AttributeRegistry.MAX_MANA);
        this.mana = Math.min(maxMana, mana);

    }

    public void addMana(float amount, ManaChangeSource source) {
        if (holder instanceof ServerPlayer player) {
            var event = NeoForge.EVENT_BUS.post(new ChangeManaEvent(player, source, amount));
            if (event.isCanceled()) {
                return;
            }
            amount = event.getAmount();
        }
        setMana(Math.max(0, mana + amount));
    }

    public static MagicData get(IAttachmentHolder holder) {
        return holder.getData(DataAttachmentRegistry.MAGIC_DATA);
    }

    public static boolean has(IAttachmentHolder holder) {
        return holder.hasData(DataAttachmentRegistry.MAGIC_DATA);
    }

    @Override
    public void setHolder(IAttachmentHolder holder) {
        this.holder = holder;
    }
}
