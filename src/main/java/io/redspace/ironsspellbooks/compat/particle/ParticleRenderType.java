package io.redspace.ironsspellbooks.compat.particle;

import io.redspace.ironsspellbooks.compat.particle.*;

public interface ParticleRenderType {
    boolean isTranslucent();

    ParticleRenderType PARTICLE_SHEET_OPAQUE = () -> false;
    ParticleRenderType PARTICLE_SHEET_TRANSLUCENT = () -> true;
    ParticleRenderType PARTICLE_SHEET_LIT = PARTICLE_SHEET_TRANSLUCENT;
    ParticleRenderType TERRAIN_SHEET = PARTICLE_SHEET_OPAQUE;
    ParticleRenderType CUSTOM = PARTICLE_SHEET_TRANSLUCENT;
    ParticleRenderType NO_RENDER = PARTICLE_SHEET_TRANSLUCENT;
}