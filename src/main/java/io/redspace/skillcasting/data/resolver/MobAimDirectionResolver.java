package io.redspace.skillcasting.data.resolver;

import com.mojang.serialization.MapCodec;
import io.redspace.skillcasting.data.cast.PositionAnchor;
import io.redspace.skillcasting.data.CastContext;
import io.redspace.skillcasting.data.component.TargetedEntitiesData;
import io.redspace.skillcasting.util.StreamCodecUtils;
import io.redspace.skillcasting.registry.SkillcastingComponentTypes;
import io.redspace.skillcasting.registry.SkillcastingResolverTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

public class MobAimDirectionResolver implements DirectionResolver {
    public static final MapCodec<MobAimDirectionResolver> CODEC = Vec3.CODEC.fieldOf("aim_position").xmap(MobAimDirectionResolver::new, MobAimDirectionResolver::getAimPosition);
    public static final StreamCodec<RegistryFriendlyByteBuf, MobAimDirectionResolver> STREAM_CODEC = StreamCodec.composite(
            StreamCodecUtils.VEC3, MobAimDirectionResolver::getAimPosition,
            MobAimDirectionResolver::new);

    private static final float STRENGTH = 0.15f;

    private Vec3 aimPosition;

    public MobAimDirectionResolver(Entity target) {
        this(target.getBoundingBox().getCenter());
    }

    private MobAimDirectionResolver(Vec3 aimPosition) {
        this.aimPosition = aimPosition;
    }

    @Override
    public Type<MobAimDirectionResolver> type() {
        return SkillcastingResolverTypes.DIRECTION_MOB_AIM.get();
    }

    @Override
    public Vec3 resolve(CastContext castContext) {
        return aimPosition.subtract(castContext.position(PositionAnchor.CASTING_POSITION)).normalize();
    }

    @Override
    public void onServerCastTick(CastContext castContext) {
        Entity target = null;
        if (castContext.has(SkillcastingComponentTypes.TARGETED_ENTITIES)) {
            target = castContext.find(SkillcastingComponentTypes.TARGETED_ENTITIES)
                    .map(data -> data.getFirstEntityTarget((ServerLevel) castContext.level()))
                    .orElse(null);
        }
        if (target == null && castContext.entityOwner() instanceof Mob mob) {
            target = mob.getTarget();
        }
        if (target == null) {
            return;
        }
        aimPosition = aimPosition.add(target.getBoundingBox().getCenter().subtract(aimPosition).scale(STRENGTH));
        castContext.components().markSyncedDirty(SkillcastingComponentTypes.DIRECTION_RESOLVER.get());
    }

    public Vec3 getAimPosition() {
        return aimPosition;
    }
}
