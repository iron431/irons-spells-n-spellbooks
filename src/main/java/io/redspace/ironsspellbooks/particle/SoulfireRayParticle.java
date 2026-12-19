package io.redspace.ironsspellbooks.particle;

import io.redspace.ironsspellbooks.api.util.Utils;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import io.redspace.ironsspellbooks.compat.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import io.redspace.ironsspellbooks.compat.particle.TextureSheetParticle;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;

public class SoulfireRayParticle extends TextureSheetParticle {
    private final Vec3 destination;
    private boolean firsttick;

    SoulfireRayParticle(ClientLevel level, double x, double y, double z, double xd, double yd, double zd, SoulfireRayParticleOptions options) {
        super(level, x, y, z, 0, 0, 0);
        this.setSize(1, 1);
        this.quadSize = 1f;
        this.destination = options.getDestination();
        this.lifetime = 15;
        this.rCol = this.gCol = this.bCol = 1;
    }

    @Override
    public void tick() {
        if (!firsttick) {
            firsttick = true;
            for (int i = 0; i < 25; i++) {
                Vec3 random = Utils.getRandomVec3(0.6);
                level.addParticle(net.minecraft.core.particles.ParticleTypes.SOUL_FIRE_FLAME, destination.x, destination.y, destination.z, random.x, random.y, random.z);
            }
            Vec3 delta = destination.subtract(this.getPos());
            double length = delta.length();
            delta = delta.normalize();
            for (float i = 0; i < length; i += .4f) {
                Vec3 random = Utils.getRandomVec3(0.03);
                level.addParticle(net.minecraft.core.particles.ParticleTypes.SOUL_FIRE_FLAME, this.x + delta.x * i, this.y + delta.y * i, this.z + delta.z * i, random.x, random.y, random.z);
            }
        }
        if (this.age++ >= this.lifetime) this.remove();
    }

    @Override
    public void extract(QuadParticleRenderState renderState, Camera camera, float partialTick) {
        Vec3 cameraPos = camera.position();
        Vec3 origin = new Vec3(Mth.lerp(partialTick, this.xo, this.x), Mth.lerp(partialTick, this.yo, this.y), Mth.lerp(partialTick, this.zo, this.z));
        Vec3 delta = destination.subtract(this.getPos());
        double distance = delta.length();
        if (distance < 1.0E-4) return;
        Vec3 direction = delta.normalize();
        Vec2 angles = Utils.rotationFromDirection(direction);
        Quaternionf rotation = new Quaternionf().rotationY(angles.y).rotateX(-angles.x);
        float t = Mth.clamp((age + partialTick) / (float) lifetime, 0, 1);
        float width = Mth.lerp(t, .1f, .65f);
        this.alpha = Mth.lerp(t, 1, 0);
        int color = ARGB.colorFromFloat(this.alpha, this.rCol, this.gCol, this.bCol);
        for (double d = 0; d < distance; d += .22) {
            Vec3 point = origin.add(direction.scale(d));
            renderState.add(net.minecraft.client.particle.SingleQuadParticle.Layer.TRANSLUCENT,
                    (float)(point.x - cameraPos.x), (float)(point.y - cameraPos.y), (float)(point.z - cameraPos.z),
                    rotation.x, rotation.y, rotation.z, rotation.w, width, getU0(), getU1(), getV0(), getV1(), color, LightCoordsUtil.FULL_BRIGHT);
        }
    }
    public static class Provider implements ParticleProvider<SoulfireRayParticleOptions> {
        private final SpriteSet sprite;
        public Provider(SpriteSet sprite) { this.sprite = sprite; }
        @Override
        public Particle createParticle(@NotNull SoulfireRayParticleOptions options, @NotNull ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, RandomSource random) {
            SoulfireRayParticle particle = new SoulfireRayParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, options);
            particle.pickSprite(this.sprite);
            particle.setAlpha(1.0F);
            return particle;
        }
    }
}