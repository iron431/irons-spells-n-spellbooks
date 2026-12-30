package io.redspace.ironsspellbooks.entity.spells.magma_ball;

import io.redspace.ironsspellbooks.registries.SpellRegistry;
import io.redspace.ironsspellbooks.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.entity.spells.AbstractMagicProjectile;
import io.redspace.ironsspellbooks.registries.EntityRegistry;
import io.redspace.skillcasting.cast.CastContext;
import io.redspace.skillcasting.skill.PlayableSound;
import io.redspace.skillcasting.registry.SkillcastingComponentTypes;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public class FireBomb extends AbstractMagicProjectile {
    public FireBomb(EntityType<? extends FireBomb> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        this.fireTicks = 60;
    }

    public FireBomb(Level level, @org.jetbrains.annotations.Nullable Entity shooter) {
        this(EntityRegistry.FIRE_BOMB.get(), level);
        setOwner(shooter);
    }

    @Override
    public void trailParticles() {
        Vec3 vec3 = getDeltaMovement();
        double d0 = this.getX() - vec3.x;
        double d1 = this.getY() - vec3.y;
        double d2 = this.getZ() - vec3.z;
        for (int i = 0; i < 4; i++) {
            Vec3 random = Utils.getRandomVec3(.2);
            this.level.addParticle(ParticleTypes.SMOKE, d0 - random.x, d1 + 0.5D - random.y, d2 - random.z, random.x * .5f, random.y * .5f, random.z * .5f);
        }
    }

    @Override
    public void impactParticles(double x, double y, double z) {
        MagicManager.spawnParticles(level, ParticleTypes.LAVA, x, y, z, 30, 1.5, .1, 1.5, 1, false);
    }

    @Override
    protected void onHit(@NotNull HitResult hitresult) {
        super.onHit(hitresult);
        createFireField(Utils.moveToRelativeGroundLevel(level, hitresult.getLocation(), 2, 6));
        float explosionRadius = getRadius();
        var entities = level.getEntities(this, this.getBoundingBox().inflate(explosionRadius));
        for (Entity entity : entities) {
            double distance = entity.distanceToSqr(hitresult.getLocation());
            if (distance < explosionRadius * explosionRadius && canHitEntity(entity)) {
                if (Utils.hasLineOfSight(level, hitresult.getLocation(), entity.position().add(0, entity.getEyeHeight() * .5f, 0), true)) {
                    double p = (1 - Math.pow(Math.sqrt(distance) / (explosionRadius), 3));
                    float damage = (float) (this.damage * p);
                    DamageSources.applyDamage(entity, damage, SpellRegistry.MAGMA_BOMB_SPELL.get().getDamageSource(this.level(), this, getOwner()));
                }
            }
        }
        this.discardHelper(hitresult);
    }

    public void createFireField(Vec3 location) {
        if (!level.isClientSide) {
            FireField fire = new FireField(level);
            fire.setOwner(getOwner());
            fire.setDuration(getEffectDuration());
            fire.setFireTicks(getFireTicks());
            fire.setDamage(dotDamage);
            fire.setRadius(getRadius());
            fire.setCircular();
            fire.moveTo(location);
            level.addFreshEntity(fire);
        }
    }

    float dotDamage;

    public void setDotDamage(float damage) {
        this.dotDamage = damage;
    }

    public float getDotDamage() {
        return dotDamage;
    }

    @Override
    public void applyContext(CastContext context) {
        super.applyContext(context);
        setDotDamage(context.getOrDefault(SkillcastingComponentTypes.DOT_DAMAGE, 0f));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("DotDamage", dotDamage);


    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.dotDamage = tag.getFloat("DotDamage");

    }

    @Override
    public Optional<PlayableSound> getImpactSound() {
        return PlayableSound.of(SoundEvents.GENERIC_EXPLODE, 2f, 1.2f, 1.4f).toOpt();
    }

}
