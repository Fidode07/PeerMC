package de.fido.peermc.peer_communicator.data_packages;

import de.fido.peermc.peers.Peer;
import de.fido.peermc.peers.PeerManager;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.event.player.PlayerMoveEvent;

import java.util.UUID;

public class PlayerMovedEvent extends AbstractDataPackage {
    private final UUID playerUUID;
    private final double x;
    private final double y;
    private final double z;
    private final float yaw;
    private final float pitch;


    public PlayerMovedEvent(PlayerEvent playerEvent) {
        Player player = playerEvent.getPlayer();

        PlayerMoveEvent e = (PlayerMoveEvent) playerEvent;
        Location targetPoint = e.getTo();

        this.playerUUID = player.getUniqueId();
        this.x = targetPoint.getX();
        this.y = targetPoint.getY();
        this.z = targetPoint.getZ();
        this.yaw = targetPoint.getYaw();
        this.pitch = targetPoint.getPitch();
    }

    @Override
    protected void localSubmit() {
        for (Peer peer : PeerManager.peerMap.values()) {
            peer.publishPlayerMovedEvent(this.playerUUID, this.x, this.y, this.z, this.yaw, this.pitch);
        }
    }
}
