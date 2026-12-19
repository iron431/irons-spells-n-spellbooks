package io.redspace.ironsspellbooks.compat.particle;

import io.redspace.ironsspellbooks.compat.particle.*;

import org.joml.Quaternionf;
import net.minecraft.client.particle.SingleQuadParticle;

public interface FacingCameraMode extends SingleQuadParticle.FacingCameraMode {
    FacingCameraMode LOOKAT_XYZ = (target, camera, partialTickTime) -> SingleQuadParticle.FacingCameraMode.LOOKAT_XYZ.setRotation(target, camera, partialTickTime);
    FacingCameraMode LOOKAT_Y = (target, camera, partialTickTime) -> SingleQuadParticle.FacingCameraMode.LOOKAT_Y.setRotation(target, camera, partialTickTime);
}