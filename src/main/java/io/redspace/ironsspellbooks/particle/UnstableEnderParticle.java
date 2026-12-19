package io.redspace.ironsspellbooks.particle;

import io.redspace.ironsspellbooks.compat.particle.TextureSheetParticle;
import io.redspace.ironsspellbooks.compat.particle.ParticleRenderType;


import io.redspace.ironsspellbooks.api.util.Utils;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.util.RandomSource;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.phys.Vec3;
public class UnstableEnderParticle extends TextureSheetParticle {
    private final SpriteSet sprites;

    public UnstableEnderParticle(ClientLevel level, double xCoord, double yCoord, double zCoord, SpriteSet spriteSet, double xd, double yd, double zd) {

        super(level, xCoord, yCoord, zCoord, xd, yd, zd);


        this.friction = .77f;
        this.xd = xd;
        this.yd = yd;
        this.zd = zd;
        this.quadSize = 0.14F * (this.random.nextFloat() * 0.15F + 0.3F);
        this.scale(2.25f);
        this.lifetime = 7 + (int) (Math.random() * 10 + Math.min(new Vec3(xd, yd, zd).length() * 100, 20));
        sprites = spriteSet;
        this.gravity = 0.0F;
        randomlyAnimate();

        float f = this.random.nextFloat() * 0.6F + 0.4F;
        this.rCol = f * 0.9F;
        this.gCol = f * 0.3F;
        this.bCol = f;

    }

    @Override
    public void tick() {
        super.tick();
        float xj = (this.random.nextFloat() / 50F * (float) (this.random.nextBoolean() ? 1 : -1));
        float yj = (this.random.nextFloat() / 50f * (float) (this.random.nextBoolean() ? 1 : -1));
        float zj = (this.random.nextFloat() / 50f * (float) (this.random.nextBoolean() ? 1 : -1));
        setPos(x + xj, y + yj, z + zj);
    }

    private void randomlyAnimate() {
        setSprite(sprites.get(Utils.random));
    }
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }
    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(SpriteSet spriteSet) {
            this.sprites = spriteSet;
        }

        public Particle createParticle(SimpleParticleType particleType, ClientLevel level,
                                       double x, double y, double z,
                                       double dx, double dy, double dz, RandomSource random) {
            return new UnstableEnderParticle(level, x, y, z, this.sprites, dx, dy, dz);
        }
    }

    @Override
    public int getLightCoords(float p_107564_) {
        return LightCoordsUtil.FULL_BRIGHT;
    }

    @Override
    public float getQuadSize(float p_107567_) {
        float f = ((float) this.age + p_107567_) / (float) this.lifetime;
        f = 1.0F - f;
        f *= f;
        f = 1.0F - f;
        return this.quadSize * f;
    }
}
