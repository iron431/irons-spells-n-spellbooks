package io.redspace.ironsspellbooks.compat.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import io.redspace.ironsspellbooks.compat.particle.FacingCameraMode;
import io.redspace.ironsspellbooks.compat.particle.ParticleRenderType;
import net.minecraft.client.multiplayer.ClientLevel;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;

import net.minecraft.client.Camera;
import com.mojang.blaze3d.vertex.VertexConsumer;

/**
 * Compatibility bridge for the pre-26.3 particle API. The new engine renders
 * this through SingleQuadParticle; legacy custom render methods are retained
 * only so old particle classes continue to compile while their quads migrate.
 */
public abstract class TextureSheetParticle extends SingleQuadParticle {
    protected TextureSheetParticle(ClientLevel level, double x, double y, double z) {
        super(level, x, y, z, fallbackSprite());
    }

    protected TextureSheetParticle(ClientLevel level, double x, double y, double z, double xd, double yd, double zd) {
        super(level, x, y, z, xd, yd, zd, fallbackSprite());
    }

    private static TextureAtlasSprite fallbackSprite() {
        return Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(Identifier.withDefaultNamespace("particles")).missingSprite();
    }

    public void pickSprite(SpriteSet sprites) {
        setSprite(sprites.get(this.random));
    }

    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    protected SingleQuadParticle.Layer getLayer() {
        return getRenderType() == ParticleRenderType.PARTICLE_SHEET_OPAQUE
                ? SingleQuadParticle.Layer.OPAQUE
                : SingleQuadParticle.Layer.TRANSLUCENT;
    }

    @Override
    public FacingCameraMode getFacingCameraMode() {
        return FacingCameraMode.LOOKAT_XYZ;
    }

    /** Legacy hook; the 26.3 engine uses SingleQuadParticle.extract instead. */
    public void render(VertexConsumer buffer, Camera camera, float partialTick) {
    }
}