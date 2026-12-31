package io.redspace.ironsspellbooks.entity.spells.eldritch_blast;

import io.redspace.ironsspellbooks.registries.EntityRegistry;
import io.redspace.ironsspellbooks.util.Utils;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec2;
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
        this(level, start, end, owner.getYRot(), owner.getXRot());
    }

    public EldritchBlastVisualEntity(Level level, Vec3 start, Vec3 end, float yRot, float xRot) {
        super(EntityRegistry.ELDRITCH_BLAST_VISUAL_ENTITY.get(), level);
        this.setPos(start);
        this.distance = Math.min((float) start.distanceTo(end), 128f);
        this.setRot(yRot, xRot);
    }

    public static EldritchBlastVisualEntity between(Level level, Vec3 beamStart, Vec3 beamEnd) {
        Vec2 rotation = Utils.rotationFromDirection(beamEnd.subtract(beamStart).normalize());
        // the beam renders through the center of the bounding box
        Vec3 centerOffset = new Vec3(0, EntityRegistry.ELDRITCH_BLAST_VISUAL_ENTITY.get().getHeight() * .5f, 0);
        return new EldritchBlastVisualEntity(level, beamStart.subtract(centerOffset), beamEnd.subtract(centerOffset), -rotation.y * Mth.RAD_TO_DEG, -rotation.x * Mth.RAD_TO_DEG);
    }

    @Override
    public void tick() {
        if (tickCount == 1) {
            if (level.isClientSide) {
                var forward = getForward();
                for (float i = 1; i < distance; i += .5f) {
                    Vec3 pos = position().add(forward.scale(i));
                    level.addParticle(ParticleTypes.SMOKE, false, pos.x, pos.y + .5, pos.z, 0, 0, 0);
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
    protected void readAdditionalSaveData(CompoundTag pCompound) {

    }

    @Override
    protected void addAdditionalSaveData(CompoundTag pCompound) {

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
