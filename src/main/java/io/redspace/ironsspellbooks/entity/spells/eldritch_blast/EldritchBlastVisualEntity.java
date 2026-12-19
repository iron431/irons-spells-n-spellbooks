package io.redspace.ironsspellbooks.entity.spells.eldritch_blast;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import io.redspace.ironsspellbooks.registries.EntityRegistry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.IEntityWithComplexSpawn;


public class EldritchBlastVisualEntity extends Entity implements IEntityWithComplexSpawn {
    public static final int lifetime = 8;

    public EldritchBlastVisualEntity(EntityType<?> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder pBuilder) {

    }

    public float distance;

    public EldritchBlastVisualEntity(Level level, Vec3 start, Vec3 end, LivingEntity owner) {
        super(EntityRegistry.ELDRITCH_BLAST_VISUAL_ENTITY.get(), level);
        this.setPos(start);
        this.distance = Math.min((float) start.distanceTo(end), 128f);
        this.setRot(owner.getYRot(), owner.getXRot());
    }

    @Override
    public boolean hurtServer(net.minecraft.server.level.ServerLevel level, net.minecraft.world.damagesource.DamageSource source, float amount) {
        return false;
    }

    @Override
    public void tick() {
        if (tickCount == 1) {
            if (level.isClientSide()) {
                var forward = getForward();
                for (float i = 1; i < distance; i += .5f) {
                    Vec3 pos = position().add(forward.scale(i));
                    level.addParticle(ParticleTypes.SMOKE, false, false, pos.x, pos.y + .5, pos.z, 0, 0, 0);
                }
            }
        } else if (tickCount > lifetime) {
            this.discard();
        }
    }

    @Override
    public boolean shouldRender(double pX, double pY, double pZ) {
        return true;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput pCompound) {

    }

    @Override
    protected void addAdditionalSaveData(ValueOutput pCompound) {

    }


    @Override
    public void writeSpawnData(RegistryFriendlyByteBuf buffer) {
        buffer.writeInt((int) (distance * 10));
    }

    @Override
    public void readSpawnData(RegistryFriendlyByteBuf additionalData) {
        this.distance = additionalData.readInt() / 10f;
    }
}
