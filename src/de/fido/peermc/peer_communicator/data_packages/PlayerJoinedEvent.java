package de.fido.peermc.peer_communicator.data_packages;


import de.fido.peermc.peers.Peer;
import de.fido.peermc.peers.PeerManager;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerEvent;

import java.util.UUID;

public class PlayerJoinedEvent extends AbstractDataPackage {
    private final String playerName;
    private final UUID playerUUID;
    private final double x;
    private final double y;
    private final double z;

    public PlayerJoinedEvent(PlayerEvent playerEvent) {
        Player player = playerEvent.getPlayer();

        this.playerUUID = player.getUniqueId();
        this.playerName = player.getName();
        this.x = player.getLocation().getX();
        this.y = player.getLocation().getY();
        this.z = player.getLocation().getZ();
    }

    @Override
    protected void localSubmit() {
        for (Peer peer : PeerManager.peerMap.values()) {
            peer.publishPlayerJoinedEvent(this.playerUUID, this.playerName, this.x, this.y, this.z);
        }
    }
}
