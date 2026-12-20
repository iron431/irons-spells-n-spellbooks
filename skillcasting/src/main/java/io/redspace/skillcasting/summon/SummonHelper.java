package io.redspace.skillcasting.summon;

import io.redspace.skillcasting.data.CastContext;
import io.redspace.skillcasting.data.SkillcastingData;
import io.redspace.skillcasting.data.cast.CasterId;
import io.redspace.skillcasting.data.cast.CasterRef;
import io.redspace.skillcasting.data.recast.RecastInstance;
import io.redspace.skillcasting.registry.SkillcastingAttachments;
import io.redspace.skillcasting.registry.SkillcastingComponentTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class SummonHelper {

    public static boolean isSummon(@Nullable Entity entity) {
        return entity != null && entity.hasData(SkillcastingAttachments.SUMMON_DATA);
    }

    public static @Nullable CasterId getOwnerId(Entity summon) {
        SummonData data = SummonData.find(summon);
        return data == null ? null : data.owner();
    }

    public static boolean isOwnedBy(Entity summon, CasterId owner) {
        return owner.equals(getOwnerId(summon));
    }

    public static boolean haveSameOwner(Entity first, Entity second) {
        CasterId owner = getOwnerId(first);
        return owner != null && owner.equals(getOwnerId(second));
    }

    public static @Nullable CasterRef getOwnerRef(Entity summon) {
        CasterId owner = getOwnerId(summon);
        return owner == null ? null : owner.resolve(summon.level());
    }

    public static @Nullable Entity getOwner(Entity summon) {
        CasterRef owner = getOwnerRef(summon);
        return owner == null ? null : owner.owner();
    }

    // scans every loaded entity, so for occasional calls
    public static List<Entity> getSummons(MinecraftServer server, CasterId owner) {
        List<Entity> summons = new ArrayList<>();
        for (ServerLevel level : server.getAllLevels()) {
            for (Entity entity : level.getAllEntities()) {
                SummonData data = SummonData.find(entity);
                if (data != null && data.state() == SummonData.State.ACTIVE && data.owner().equals(owner)) {
                    summons.add(entity);
                }
            }
        }
        return summons;
    }

    public static @Nullable Entity findSummonSource(DamageSource source) {
        Entity direct = source.getDirectEntity();
        if (isSummon(direct)) {
            return direct;
        }
        Entity causing = source.getEntity();
        return isSummon(causing) ? causing : null;
    }

    public static boolean isRecastSummon(Entity owner, UUID summon) {
        return findRecastListing(owner, summon) != null;
    }

    static @Nullable RecastInstance findRecastListing(IAttachmentHolder owner, UUID summon) {
        if (!SkillcastingData.has(owner)) {
            return null;
        }
        for (RecastInstance recast : SkillcastingData.get(owner).recasts().getActiveRecasts()) {
            SummonedEntitiesCastData summons = recast.components().getOrNull(SkillcastingComponentTypes.SUMMONED_ENTITY_DATA.get());
            if (summons != null && summons.getSummons().contains(summon)) {
                return recast;
            }
        }
        return null;
    }

    public static CasterRef ownerOf(CastContext castContext) {
        Entity ownerEntity = castContext.entityOwner();
        if (ownerEntity != null) {
            return CasterRef.entity(ownerEntity);
        }
        return castContext.caster();
    }
}
