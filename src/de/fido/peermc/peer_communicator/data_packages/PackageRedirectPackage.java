package de.fido.peermc.peer_communicator.data_packages;

import com.comphenix.protocol.PacketType;
import com.google.gson.Gson;
import de.fido.peermc.peers.Peer;
import de.fido.peermc.peers.PeerManager;
import io.netty.buffer.ByteBuf;

import java.util.Arrays;
import java.util.UUID;

public class PackageRedirectPackage extends AbstractDataPackage {
    private final byte[] buf;
    private final UUID playerUUID;
    private final PacketType packetType;

    public PackageRedirectPackage(PacketType packetType, UUID playerUUID, byte[] toRedirect) {
        this.buf = toRedirect;
        this.playerUUID = playerUUID;
        this.packetType = packetType;
    }

    @Override
    protected void localSubmit() {
        for (Peer peer : PeerManager.peerMap.values()) {
            peer.redirectPackage(packetType, playerUUID, buf);
        }
    }
}
