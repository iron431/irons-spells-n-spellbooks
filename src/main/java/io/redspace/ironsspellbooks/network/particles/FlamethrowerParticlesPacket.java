package io.redspace.ironsspellbooks.network.particles;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.player.ClientSpellCastHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class FlamethrowerParticlesPacket implements CustomPacketPayload {
    private final Vec3 position;
    private final Vec3 forward;
    public static final Type<FlamethrowerParticlesPacket> TYPE = new Type<>(Identifier.fromNamespaceAndPath(IronsSpellbooks.MODID, "flamethrower_particles"));
    public static final StreamCodec<RegistryFriendlyByteBuf, FlamethrowerParticlesPacket> STREAM_CODEC = CustomPacketPayload.codec(FlamethrowerParticlesPacket::write, FlamethrowerParticlesPacket::new);

    public FlamethrowerParticlesPacket(Vec3 position, Vec3 forward) {
        this.position = position;
        this.forward = forward;
    }

    public FlamethrowerParticlesPacket(FriendlyByteBuf buf) {
        position = new net.minecraft.world.phys.Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
        forward = new net.minecraft.world.phys.Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeDouble(position.x); buf.writeDouble(position.y); buf.writeDouble(position.z);
        buf.writeDouble(forward.x); buf.writeDouble(forward.y); buf.writeDouble(forward.z);
    }

    public static void handle(FlamethrowerParticlesPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            ClientSpellCastHelper.handleClientboundFlamethrowerParticles(packet.position, packet.forward);
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
