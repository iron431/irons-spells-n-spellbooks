package io.redspace.skillcasting.data;

import io.redspace.skillcasting.data.cast.PositionAnchor;
import io.redspace.skillcasting.data.cast.CastSource;
import io.redspace.skillcasting.data.cast.CasterRef;
import io.redspace.skillcasting.data.cast.EntityCasterRef;
import io.redspace.skillcasting.data.component.CastComponentMap;
import io.redspace.skillcasting.data.component.ComponentType;
import io.redspace.skillcasting.data.resolver.CasterDirectionResolver;
import io.redspace.skillcasting.data.resolver.CasterPositionResolver;
import io.redspace.skillcasting.data.resolver.DirectionResolver;
import io.redspace.skillcasting.data.resolver.PositionResolver;
import io.redspace.skillcasting.registry.SkillcastingComponentTypes;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;

public final class CastContext {

    private final Holder<AbstractSkill> skill;
    private final CasterRef caster;
    private final Level level;
    private final CastComponentMap components;

    public CastContext(Holder<AbstractSkill> skill, CasterRef caster, Level level) {
        this.skill = skill;
        this.caster = caster;
        this.level = level;
        this.components = new CastComponentMap();
    }

    public Holder<AbstractSkill> skill() {
        return skill;
    }

    public CasterRef caster() {
        return caster;
    }

    public Level level() {
        return level;
    }

    public CastComponentMap components() {
        return components;
    }

    public Vec3 position(PositionAnchor anchor) {
        PositionResolver resolver = getOrDefault(SkillcastingComponentTypes.POSITION_RESOLVER, CasterPositionResolver.INSTANCE);
        Vec3 pos = resolver.resolve(this, anchor);
        Vec3 offset = getOrDefault(SkillcastingComponentTypes.POSITION_MODIFIER, Vec3.ZERO);
        return pos.add(offset);
    }

    public Vec3 direction() {
        return rotate(directionResolver().resolve(this));
    }

    public Vec3 direction(float partialTick) {
        return rotate(directionResolver().resolve(this, partialTick));
    }

    private DirectionResolver directionResolver() {
        return getOrDefault(SkillcastingComponentTypes.DIRECTION_RESOLVER, CasterDirectionResolver.INSTANCE);
    }

    private Vec3 rotate(Vec3 direction) {
        Vec3 base = direction.normalize();
        Vec2 rotation = getOrNull(SkillcastingComponentTypes.ROTATION_MODIFIER);
        return rotation == null ? base : base.xRot(rotation.x).yRot(rotation.y);
    }

    /*
     * QOL shortcuts
     */

    public @NotNull CastSource getCastSource() {
        return getOrDefault(SkillcastingComponentTypes.CAST_SOURCE, CastSource.EMPTY);
    }

    public SkillcastingData getSkillcastingData() {
        return caster.skillcastingData();
    }

    public Vec3 position() {
        return position(PositionAnchor.CASTING_POSITION);
    }

    public Vec2 rotation() {
        Vec3 direction = direction();
        float pitch = (float) Math.asin(direction.y);
        float yaw = (float) Math.atan2(direction.x, direction.z);
        return new Vec2(pitch, yaw);
    }

    public float getXRot() {
        return rotation().x;
    }

    public float getYRot() {
        return rotation().y;
    }

    /**
     * The entity this cast acts for: the caster itself for an entity caster, a virtual caster's owner, or null.
     */
    public @Nullable Entity entityOwner() {
        return caster.owner();
    }

    public int getRecastsRemaining() {
        var recast = getSkillcastingData().recasts().get(this.skill());
        return recast == null ? 0 : recast.remainingCasts();
    }

    public int getSkillLevel() {
        return getOrDefault(SkillcastingComponentTypes.SKILL_LEVEL, 1);
    }

    @Nullable
    public <T> T getOrNull(Supplier<ComponentType<T>> type) {
        return components.getOrNull(type.get());
    }

    public <T> T getOrDefault(Supplier<ComponentType<T>> type, T defaultValue) {
        return find(type).orElse(defaultValue);
    }

    public <T> T getOrCreate(Supplier<ComponentType<T>> type, Supplier<T> defaultValue) {
        if (!components.has(type.get())) {
            components.set(type.get(), defaultValue.get());
        }
        return components.getOrNull(type.get());
    }

    public <T> Optional<T> find(Supplier<ComponentType<T>> type) {
        return components.find(type.get());
    }

    public <T> void set(Supplier<ComponentType<T>> type, T value) {
        components.set(type.get(), value);
    }

    public <T> boolean has(Supplier<ComponentType<T>> type) {
        return components.has(type.get());
    }

    public <T> T remove(Supplier<ComponentType<T>> type) {
        return components.remove(type.get());
    }

    public <T> void mutate(Supplier<ComponentType<T>> type, Function<T, T> mutator) {
        Optional<T> baseValue = find(type);
        if (baseValue.isPresent()) {
            T updatedValue = mutator.apply(baseValue.get());
            set(type, updatedValue);
        }
    }
}
