package de.fido.peermc.listeners;

import de.fido.peermc.fake_player.FakePlayerEntity;
import de.fido.peermc.peer_communicator.PeerCommunicator;
import net.minecraft.server.v1_12_R1.PacketPlayOutNamedEntitySpawn;
import net.minecraft.server.v1_12_R1.PacketPlayOutPlayerInfo;
import net.minecraft.server.v1_12_R1.PlayerConnection;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;


public class OnPlayerOnServerStateChangedEvent implements Listener {
    // TODO: Send Event Information to the other peers to make sure they are rendering the player

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player p = event.getPlayer();

        // Make sure he can see all already existing fake players
        for (FakePlayerEntity fakePlayer : FakePlayerEntity.getFakePlayers().values()) {
            PlayerConnection connection = ((CraftPlayer) p).getHandle().playerConnection;

            connection.sendPacket(new PacketPlayOutPlayerInfo(PacketPlayOutPlayerInfo.EnumPlayerInfoAction.ADD_PLAYER, fakePlayer));
            connection.sendPacket(new PacketPlayOutNamedEntitySpawn(fakePlayer));
        }

        PeerCommunicator.publishPlayerJoinedEvent(event);
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        PeerCommunicator.publishPlayerMovedEvent(event);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player p = event.getPlayer();
        // TODO: Broadcast to peers that the player has left
    }
}
