package io.redspace.ironsspellbooks.entity.spells.ender_chain;

import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.entity.mobs.AntiMagicSusceptible;
import io.redspace.ironsspellbooks.util.ParticleHelper;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.scores.Team;
import net.neoforged.neoforge.entity.PartEntity;
import org.jetbrains.annotations.NotNull;

public class EnderChainPart extends PartEntity<EnderChain> implements AntiMagicSusceptible {
    public final EnderChain parentChain;
    private final EntityDimensions size;

    public EnderChainPart(EnderChain parent, float width, float height) {
        super(parent);
        this.parentChain = parent;
        this.size = EntityDimensions.scalable(width, height);
        this.refreshDimensions();
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean hurtServer(net.minecraft.server.level.ServerLevel serverLevel, @NotNull DamageSource source, float amount) {
        if (!level.isClientSide()) {
            MagicManager.spawnParticles(level, ParticleHelper.ENDER_SPARKS, getBoundingBox().getCenter().x, getBoundingBox().getCenter().y, getBoundingBox().getCenter().z, 3, 0, 0, 0, 0.15, false);
        }
        return parentChain.hurtServer(serverLevel, source, amount);
    }

    @Override
    public @NotNull EntityDimensions getDimensions(@NotNull Pose pose) {
        return this.size;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.@NotNull Builder builder) {
    }

    @Override
    protected void readAdditionalSaveData(@NotNull ValueInput tag) {
    }

    @Override
    protected void addAdditionalSaveData(@NotNull ValueOutput tag) {
    }

@Override
    public boolean isAlliedTo(@NotNull Team team) {
        return parentChain.isAlliedTo(team);
    }

    @Override
    public void onAntiMagic(MagicData playerMagicData) {
        parentChain.onAntiMagic(playerMagicData);
    }
}
