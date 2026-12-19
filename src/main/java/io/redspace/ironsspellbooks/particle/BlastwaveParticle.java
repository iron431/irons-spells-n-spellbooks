package io.redspace.ironsspellbooks.particle;

import io.redspace.ironsspellbooks.compat.particle.TextureSheetParticle;
import io.redspace.ironsspellbooks.compat.particle.ParticleRenderType;


import com.mojang.math.Axis;
import net.minecraft.util.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.util.ARGB;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.util.RandomSource;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.function.Consumer;

public class BlastwaveParticle extends TextureSheetParticle {
    private static final Vector3f ROTATION_VECTOR = Util.make(new Vector3f(0.5F, 0.5F, 0.5F), Vector3f::normalize);
    private static final Vector3f TRANSFORM_VECTOR = new Vector3f(-1.0F, -1.0F, 0.0F);
    private static final float DEGREES_90 = Mth.PI / 2f;
    private final float targetSize;
    private final SpriteSet sprites;

    BlastwaveParticle(ClientLevel pLevel, double pX, double pY, double pZ, SpriteSet spriteSet, double xd, double yd, double zd, BlastwaveParticleOptions options) {
        super(pLevel, pX, pY, pZ, 0, 0, 0);

        this.xd = xd;
        this.yd = yd;
        this.zd = zd;

        this.targetSize = options.getScale();
        this.quadSize = 1;
        this.lifetime = 8;
        this.gravity = .1f;
        sprites = spriteSet;

        float f = random.nextFloat() * 0.14F + 0.85F;
        this.rCol = options.getColor().x() * f;
        this.gCol = options.getColor().y() * f;
        this.bCol = options.getColor().z() * f;
        this.friction = 1;
    }

    @Override
    public float getQuadSize(float partialTick) {
        var f = (partialTick + this.age) / (float) this.lifetime;
        return this.quadSize * Mth.lerp(1 - (1 - f) * (1 - f), targetSize * .75f, targetSize);
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (this.age++ >= this.lifetime) {
            //IronsSpellbooks.LOGGER.debug("Removing shockwave particle {}/{} ({}/{})", age, lifetime, getQuadSize(0), targetSize);
            this.remove();
        } else {
            this.setSpriteFromAge(sprites);
            this.move(this.xd, this.yd, this.zd);
            this.yd *= .85f;
            this.xd *= .94f;
            this.zd *= .94f;
        }
    }
    public AABB getRenderBoundingBox(float partialTicks) {
        return AABB.INFINITE;
    }

    @Override
    public void extract(QuadParticleRenderState renderState, Camera camera, float partialTick) {
        Vec3 cameraPos = camera.position();
        float px = (float) (Mth.lerp(partialTick, this.xo, this.x) - cameraPos.x);
        float py = (float) (Mth.lerp(partialTick, this.yo, this.y) - cameraPos.y) + .08f;
        float pz = (float) (Mth.lerp(partialTick, this.zo, this.z) - cameraPos.z);
        float size = this.getQuadSize(partialTick);
        this.alpha = 1.0F - Mth.clamp((this.age + partialTick) / (float) this.lifetime, 0, 1F);
        int color = ARGB.colorFromFloat(this.alpha, this.rCol, this.gCol, this.bCol);
        Quaternionf first = new Quaternionf().rotationX(-DEGREES_90);
        Quaternionf second = new Quaternionf().rotationY(-Mth.PI).rotateX(DEGREES_90);
        renderState.add(SingleQuadParticle.Layer.TRANSLUCENT, px, py, pz,
                first.x, first.y, first.z, first.w, size, getU0(), getU1(), getV0(), getV1(), color, LightCoordsUtil.FULL_BRIGHT);
        renderState.add(SingleQuadParticle.Layer.TRANSLUCENT, px, py, pz,
                second.x, second.y, second.z, second.w, size, getU0(), getU1(), getV0(), getV1(), color, LightCoordsUtil.FULL_BRIGHT);
    }

    @NotNull
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

        protected int getLightCoords(float pPartialTick) {
        return LightCoordsUtil.FULL_BRIGHT;
    }
    public static class Provider implements ParticleProvider<BlastwaveParticleOptions> {
        private final SpriteSet sprite;

        public Provider(SpriteSet pSprite) {
            this.sprite = pSprite;
        }

        public Particle createParticle(@NotNull BlastwaveParticleOptions options, @NotNull ClientLevel pLevel, double pX, double pY, double pZ, double pXSpeed, double pYSpeed, double pZSpeed, RandomSource random) {
            BlastwaveParticle shriekparticle = new BlastwaveParticle(pLevel, pX, pY, pZ, sprite, pXSpeed, pYSpeed, pZSpeed, options);
            shriekparticle.setSpriteFromAge(this.sprite);
            shriekparticle.setAlpha(1.0F);
            return shriekparticle;
        }
    }

}
