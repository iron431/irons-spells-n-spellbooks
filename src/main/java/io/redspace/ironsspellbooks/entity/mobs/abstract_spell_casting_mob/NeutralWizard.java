package io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob;

import com.mojang.serialization.Codec;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import it.unimi.dsi.fastutil.objects.Object2IntArrayMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class NeutralWizard extends AbstractSpellCastingMob implements NeutralMob {
    protected NeutralWizard(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
    }

    private static final UniformInt PERSISTENT_ANGER_TIME = TimeUtil.rangeOfSeconds(20, 39);
    private long persistentAngerEndTime = NeutralMob.NO_ANGER_END_TIME;
    private @Nullable EntityReference<LivingEntity> persistentAngerTarget;
    private int lastAngerLevelUpdate;

    /** Per-player anger levels allow a graduated response before hostility begins. */
    private final Object2IntArrayMap<UUID> angerLevels = new Object2IntArrayMap<>();

    @Override
    public long getPersistentAngerEndTime() { return persistentAngerEndTime; }

    @Override
    public void setPersistentAngerEndTime(long endTime) { this.persistentAngerEndTime = endTime; }

    @Override
    public void startPersistentAngerTimer() {
        this.setTimeToRemainAngry(PERSISTENT_ANGER_TIME.sample(this.getRandom()));
    }

    @Override
    public @Nullable EntityReference<LivingEntity> getPersistentAngerTarget() { return persistentAngerTarget; }

    @Override
    public void setPersistentAngerTarget(@Nullable EntityReference<LivingEntity> target) { this.persistentAngerTarget = target; }

    public void setRemainingPersistentAngerTime(int time) { this.setTimeToRemainAngry(time); }

    public int getRemainingPersistentAngerTime() {
        return (int)Math.max(0L, this.persistentAngerEndTime - this.level().getGameTime());
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        this.addPersistentAngerSaveData(output);
        Map<String, Integer> savedAnger = new HashMap<>();
        angerLevels.object2IntEntrySet().forEach(entry -> savedAnger.put(entry.getKey().toString(), entry.getIntValue()));
        output.store("angerLevels", Codec.unboundedMap(Codec.STRING, Codec.INT), savedAnger);
        super.addAdditionalSaveData(output);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        this.readPersistentAngerSaveData(this.level(), input);
        input.read("angerLevels", Codec.unboundedMap(Codec.STRING, Codec.INT)).ifPresent(savedAnger -> {
            angerLevels.clear();
            savedAnger.forEach((key, value) -> {
                try { angerLevels.put(UUID.fromString(key), value); } catch (IllegalArgumentException ignored) {}
            });
        });
        super.readAdditionalSaveData(input);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide()) {
            this.updatePersistentAnger((ServerLevel)this.level(), true);
        }
        if (!angerLevels.isEmpty() && lastAngerLevelUpdate + 20 * 20 < tickCount) {
            ObjectIterator<Object2IntMap.Entry<UUID>> iterator = angerLevels.object2IntEntrySet().iterator();
            while (iterator.hasNext()) {
                Object2IntMap.Entry<UUID> entry = iterator.next();
                int newLevel = entry.getIntValue() - 1;
                if (newLevel <= 0) iterator.remove();
                else entry.setValue(newLevel);
            }
            lastAngerLevelUpdate = tickCount;
        }
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        if (source.getEntity() instanceof Player player && !player.isCreative()) {
            increaseAngerLevel(player, (int)Math.ceil(amount), !isHostileTowards(player));
        }
        return super.hurtServer(serverLevel, source, amount);
    }

    public void increaseAngerLevel(Player angryAt, int levels, boolean showParticles) {
        if (level().isClientSide()) return;
        int anger = Math.min(angerLevels.getOrDefault(angryAt.getUUID(), 0) + levels, 10);
        angerLevels.put(angryAt.getUUID(), anger);
        lastAngerLevelUpdate = tickCount;
        if (anger < getAngerThreshold() && showParticles) {
            MagicManager.spawnParticles(level(), ParticleTypes.ANGRY_VILLAGER, getX(), getY() + 1.25, getZ(), 15, .3, .2, .3, 0, false);
            getAngerSound().ifPresent(sound -> playSound(sound, getSoundVolume(), getVoicePitch()));
        }
        if (anger >= getAngerThreshold()) {
            setPersistentAngerTarget(EntityReference.of(angryAt));
        }
    }

    @Deprecated
    public void increaseAngerLevel(int levels, boolean showParticles) {
        IronsSpellbooks.LOGGER.warn("Warning! Use of deprecated NeutralWizard#increaseAngerLevel");
        ObjectIterator<Object2IntMap.Entry<UUID>> iterator = angerLevels.object2IntEntrySet().iterator();
        while (iterator.hasNext()) iterator.next().setValue(levels);
    }

    public Optional<SoundEvent> getAngerSound() { return Optional.empty(); }

    /** Amount of anger triggers required before the wizard becomes hostile. */
    public int getAngerThreshold() { return 2; }

    public boolean isHostileTowards(LivingEntity entity) {
        if (entity instanceof Player player && angerLevels.getOrDefault(player.getUUID(), 0) >= getAngerThreshold()) return true;
        return this.level() instanceof ServerLevel serverLevel && NeutralMob.super.isAngryAt(entity, serverLevel);
    }

    @Override
    public boolean isAngryAt(LivingEntity target, ServerLevel serverLevel) {
        return target instanceof Player player && angerLevels.getOrDefault(player.getUUID(), 0) >= getAngerThreshold()
                || NeutralMob.super.isAngryAt(target, serverLevel);
    }

    public boolean guardsBlocks() { return true; }

    @Override
    public void playerDied(ServerLevel serverLevel, Player player) {
        NeutralMob.super.playerDied(serverLevel, player);
        if (serverLevel.getGameRules().get(GameRules.FORGIVE_DEAD_PLAYERS)) {
            angerLevels.removeInt(player.getUUID());
        }
    }
}
