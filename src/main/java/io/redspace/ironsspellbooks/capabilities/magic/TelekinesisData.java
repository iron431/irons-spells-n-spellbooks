package io.redspace.ironsspellbooks.capabilities.magic;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.UUID;

public class TelekinesisData {
    private float distance;
    private final int minDistance;
    private final UUID targetUUID;

    public TelekinesisData(float distance, LivingEntity target, int minDistance) {
        this.targetUUID = target.getUUID();

        this.distance = distance;
        this.minDistance = minDistance;
    }

    @Nullable
    public LivingEntity getTarget(ServerLevel level) {
        return (LivingEntity) level.getEntity(targetUUID);
    }

    public UUID getTargetUUID() {
        return targetUUID;
    }

    @Nullable
    public Vec3 getTargetPosition(ServerLevel level) {
        var target = getTarget(level);
        return target == null ? null : target.position();
    }
    public float getDistance() {
        return Math.max(distance, minDistance);
    }

    public void setDistance(float distance) {
        this.distance = distance;
    }
}