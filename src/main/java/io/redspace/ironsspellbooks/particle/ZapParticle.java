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

public class ZapParticle extends TextureSheetParticle {
    private final Vec3 destination;

    ZapParticle(ClientLevel level, double x, double y, double z, double xd, double yd, double zd, ZapParticleOption options) {
        super(level, x, y, z, 0, 0, 0);
        this.setSize(1, 1);
        this.quadSize = 1f;
        this.destination = options.getDestination();
        this.lifetime = Utils.random.nextIntBetweenInclusive(3, 8);
        this.rCol = this.gCol = this.bCol = 1;
    }

    @Override
    public void tick() {
        if (this.age++ >= this.lifetime) this.remove();
    }

    private Vec3 randomOffset(RandomSource random, float scale) {
        return new Vec3((2f * random.nextFloat() - 1f) * scale, (2f * random.nextFloat() - 1f) * scale, (2f * random.nextFloat() - 1f) * scale);
    }

    @Override
    public void extract(QuadParticleRenderState renderState, Camera camera, float partialTick) {
        Vec3 cameraPos = camera.position();
        Vec3 origin = new Vec3(Mth.lerp(partialTick, this.xo, this.x), Mth.lerp(partialTick, this.yo, this.y), Mth.lerp(partialTick, this.zo, this.z));
        Vec3 end = destination.subtract(this.getPos());
        RandomSource random = RandomSource.create((age + lifetime) * 3456798L);
        addLightningBeam(renderState, cameraPos, origin, origin.add(end), .06f, .2f, random, 1f, 1f, 1f, 1f, partialTick);
        random = RandomSource.create((age + lifetime) * 3456798L);
        addLightningBeam(renderState, cameraPos, origin, origin.add(end), .11f, .2f, random, .25f, .7f, 1f, .3f, partialTick);
        random = RandomSource.create((age + lifetime) * 3456798L);
        addLightningBeam(renderState, cameraPos, origin, origin.add(end), .25f, .2f, random, .25f, .7f, 1f, .15f, partialTick);
    }

    private void addLightningBeam(QuadParticleRenderState state, Vec3 cameraPos, Vec3 start, Vec3 end, float width, float branchChance, RandomSource random, float r, float g, float b, float a, float partialTick) {
        Vec3 delta = end.subtract(start);
        double length = delta.length();
        if (length <= 1.0E-5) return;
        Vec3 direction = delta.scale(1.0 / length);
        Vec2 angles = Utils.rotationFromDirection(direction);
        Quaternionf rotation = new Quaternionf().rotationY(angles.y).rotateX(-angles.x);
        int color = ARGB.colorFromFloat(a, r, g, b);
        int light = LightCoordsUtil.FULL_BRIGHT;
        for (double d = 0; d <= length; d += .16) {
            Vec3 point = start.add(direction.scale(d));
            state.add(net.minecraft.client.particle.SingleQuadParticle.Layer.TRANSLUCENT,
                    (float)(point.x - cameraPos.x), (float)(point.y - cameraPos.y), (float)(point.z - cameraPos.z),
                    rotation.x, rotation.y, rotation.z, rotation.w, width, getU0(), getU1(), getV0(), getV1(), color, light);
        }
        if (random.nextFloat() < branchChance) {
            Vec3 branch = randomOffset(random, 1f).add(end);
            addLightningBeam(state, cameraPos, end, branch, width, branchChance * .5f, random, r, g, b, a, partialTick);
        }
    }
    public static class Provider implements ParticleProvider<ZapParticleOption> {
        private final SpriteSet sprite;
        public Provider(SpriteSet sprite) { this.sprite = sprite; }
        @Override
        public Particle createParticle(@NotNull ZapParticleOption options, @NotNull ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, RandomSource random) {
            ZapParticle particle = new ZapParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, options);
            particle.pickSprite(this.sprite);
            particle.setAlpha(1.0F);
            return particle;
        }
    }
}