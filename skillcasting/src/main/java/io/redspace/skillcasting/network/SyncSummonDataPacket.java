package io.redspace.skillcasting.network;

import io.redspace.skillcasting.Skillcasting;
import io.redspace.skillcasting.data.cast.CasterId;
import io.redspace.skillcasting.registry.SkillcastingAttachments;
import io.redspace.skillcasting.summon.SummonData;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record SyncSummonDataPacket(int entityId, CasterId owner, boolean playerOwned) implements CustomPacketPayload {

    public static final Type<SyncSummonDataPacket> TYPE = new Type<>(Skillcasting.id("sync_summon_data"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncSummonDataPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SyncSummonDataPacket::entityId,
            CasterId.STREAM_CODEC, SyncSummonDataPacket::owner,
            ByteBufCodecs.BOOL, SyncSummonDataPacket::playerOwned,
            SyncSummonDataPacket::new);

    public static void handle(SyncSummonDataPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            Entity entity = context.player().level().getEntity(packet.entityId());
            if (entity != null) {
                // lifetime and end state stay on the server
                entity.setData(SkillcastingAttachments.SUMMON_DATA, new SummonData(packet.owner(), packet.playerOwned()));
            }
        });
    }

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
