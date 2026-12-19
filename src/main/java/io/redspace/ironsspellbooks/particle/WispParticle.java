package io.redspace.ironsspellbooks.particle;

import io.redspace.ironsspellbooks.compat.particle.TextureSheetParticle;
import io.redspace.ironsspellbooks.compat.particle.ParticleRenderType;


import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.util.RandomSource;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.core.particles.SimpleParticleType;
public class WispParticle extends TextureSheetParticle {
    private final SpriteSet sprites;

    public WispParticle(ClientLevel level, double xCoord, double yCoord, double zCoord, SpriteSet spriteSet, double xd, double yd, double zd) {

        super(level, xCoord, yCoord, zCoord, xd, yd, zd);

        //this.friction = 1.0f;
        this.xd = xd;
        this.yd = yd;
        this.zd = zd;
        this.quadSize *= 1f;
        this.scale(2.5f);
        this.lifetime = 5 + (int) (Math.random() * 10);
        sprites = spriteSet;
        this.gravity = 0F;
        this.setSpriteFromAge(spriteSet);

        this.rCol = 1f;
        this.gCol = 1f;
        this.bCol = 1f;
    }

    @Override
    public void tick() {
        super.tick();
        this.setSpriteFromAge(this.sprites);
    }

    @Override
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
            return new WispParticle(level, x, y, z, this.sprites, dx, dy, dz);
        }
    }

        protected int getLightColor(float pPartialTick) {
        return LightCoordsUtil.FULL_BRIGHT;
    }
}
