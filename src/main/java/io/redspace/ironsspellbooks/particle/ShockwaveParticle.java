package io.redspace.ironsspellbooks.particle;

import io.redspace.ironsspellbooks.compat.particle.TextureSheetParticle;
import io.redspace.ironsspellbooks.compat.particle.ParticleRenderType;


import com.mojang.math.Axis;
import net.minecraft.util.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.LightLayer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.util.RandomSource;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.function.Consumer;

public class ShockwaveParticle extends TextureSheetParticle {
    private static final Vector3f ROTATION_VECTOR = Util.make(new Vector3f(0.5F, 0.5F, 0.5F), Vector3f::normalize);
    private static final Vector3f TRANSFORM_VECTOR = new Vector3f(-1.0F, -1.0F, 0.0F);
    private static final float DEGREES_90 = Mth.PI / 2f;
    private final float targetSize;
    private final boolean isFullbright;

    ShockwaveParticle(ClientLevel pLevel, double pX, double pY, double pZ, double xd, double yd, double zd, ShockwaveParticleOptions options) {
        super(pLevel, pX, pY, pZ, 0, 0, 0);

        this.xd = xd;
        this.yd = yd;
        this.zd = zd;

        this.targetSize = options.getScale();
        this.quadSize = 0;
        this.lifetime = targetSize < 0 ? (int) (targetSize * -20) : (int) (Math.abs(targetSize) * 2.5);
        this.gravity = .1f;

        float f = random.nextFloat() * 0.14F + 0.85F;
        this.rCol = options.color().x() * f;
        this.gCol = options.color().y() * f;
        this.bCol = options.color().z() * f;
        this.friction = 1;
        this.isFullbright = options.isFullbright();
    }

    @Override
    public float getQuadSize(float partialTick) {
        var f = (partialTick + this.age) / (float) this.lifetime;
        if (targetSize < 0) {
            return Mth.lerp((1 - f) * (1 - f), 0, -targetSize);
        } else {
            return Mth.lerp(1 - (1 - f) * (1 - f), 0, targetSize);
        }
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
            this.move(this.xd, this.yd, this.zd);
            this.yd *= .85f;
            this.xd *= .94f;
            this.zd *= .94f;
        }

    }

    static final int MAX_PARTICLES = 30;

    @Override
    public void extract(QuadParticleRenderState renderState, Camera camera, float partialTick) {
        Vec3 cameraPos = camera.position();
        float px = (float) (Mth.lerp(partialTick, this.xo, this.x) - cameraPos.x);
        float py = (float) (Mth.lerp(partialTick, this.yo, this.y) - cameraPos.y) + .08f;
        float pz = (float) (Mth.lerp(partialTick, this.zo, this.z) - cameraPos.z);
        float size = this.getQuadSize(partialTick);
        this.alpha = 1.0F - Mth.clamp((this.age + partialTick) / (float) this.lifetime, 0, 1F);
        int color = ARGB.colorFromFloat(this.alpha, this.rCol, this.gCol, this.bCol);
        int light = LightCoordsUtil.FULL_BRIGHT;
        if (!isFullbright) {
            BlockPos blockpos = BlockPos.containing(this.x, this.y, this.z).above();
            if (this.level.hasChunkAt(blockpos)) {
                light = LightCoordsUtil.pack(this.level.getBrightness(LightLayer.BLOCK, blockpos), this.level.getBrightness(LightLayer.SKY, blockpos));
            } else {
                light = 0;
            }
        }
        Quaternionf first = new Quaternionf().rotationX(-DEGREES_90);
        Quaternionf second = new Quaternionf().rotationY(-Mth.PI).rotateX(DEGREES_90);
        renderState.add(SingleQuadParticle.Layer.TRANSLUCENT, px, py, pz,
                first.x, first.y, first.z, first.w, size, getU0(), getU1(), getV0(), getV1(), color, light);
        renderState.add(SingleQuadParticle.Layer.TRANSLUCENT, px, py, pz,
                second.x, second.y, second.z, second.w, size, getU0(), getU1(), getV0(), getV1(), color, light);
    }

    @NotNull
    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }
    public static class Provider implements ParticleProvider<ShockwaveParticleOptions> {
        private final SpriteSet sprite;

        public Provider(SpriteSet pSprite) {
            this.sprite = pSprite;
        }

        public Particle createParticle(@NotNull ShockwaveParticleOptions options, @NotNull ClientLevel pLevel, double pX, double pY, double pZ, double pXSpeed, double pYSpeed, double pZSpeed, RandomSource random) {
            ShockwaveParticle shriekparticle = new ShockwaveParticle(pLevel, pX, pY, pZ, pXSpeed, pYSpeed, pZSpeed, options);
            shriekparticle.pickSprite(this.sprite);
            shriekparticle.setAlpha(1.0F);
            return shriekparticle;
        }
    }

}
