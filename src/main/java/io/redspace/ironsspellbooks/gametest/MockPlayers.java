package io.redspace.ironsspellbooks.gametest;

import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.util.ObfuscationReflectionHelper;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

final class MockPlayers {
    // scoreboard teams hold players by name
    private static final AtomicInteger COUNTER = new AtomicInteger();

    // the helper's mock player logs in through listeners that send refused payloads
    static ServerPlayer inLevel(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        MinecraftServer server = level.getServer();
        CommonListenerCookie cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), "test-player-" + COUNTER.incrementAndGet()), false);
        ServerPlayer player = new ServerPlayer(server, level, cookie.gameProfile(), cookie.clientInformation());
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        new ServerGamePacketListenerImpl(server, connection, player, cookie) {
            @Override
            public void send(Packet<?> packet) {
            }

            @Override
            public void send(Packet<?> packet, @Nullable PacketSendListener listener) {
            }
        };
        // spawn protection would block every hit a test deals in its first ticks
        ObfuscationReflectionHelper.setPrivateValue(ServerPlayer.class, player, 0, "spawnInvulnerableTime");
        player.setPos(helper.absoluteVec(new Vec3(1.5, 2, 1.5)));
        level.addNewPlayer(player);
        return player;
    }

    // a real player stays in the player list while dead; PlayerList.remove takes it out again
    @SuppressWarnings("unchecked")
    static void addToPlayerList(ServerPlayer player) {
        PlayerList playerList = player.server.getPlayerList();
        List<ServerPlayer> players = ObfuscationReflectionHelper.getPrivateValue(PlayerList.class, playerList, "players");
        players.add(player);
        Map<UUID, ServerPlayer> byUuid = ObfuscationReflectionHelper.getPrivateValue(PlayerList.class, playerList, "playersByUUID");
        byUuid.put(player.getUUID(), player);
    }
}
