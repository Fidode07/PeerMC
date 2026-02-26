package de.fido.peermc.package_observer;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.events.*;
import com.google.gson.*;
import de.fido.peermc.PeerMC;
import de.fido.peermc.peer_communicator.PeerCommunicator;
import net.minecraft.server.v1_12_R1.PacketDataSerializer;

import java.util.ArrayList;
import java.util.Arrays;

import static de.fido.peermc.PeerMC.protocolManager;

public class PackageObserver {
    private static final Gson gson = new Gson();
    public static final ArrayList<Integer> packagesFromPeers = new ArrayList<Integer>();

    public static void start() {
        PacketListener packetListener = new PacketAdapter(PeerMC.getPlugin(PeerMC.class), ListenerPriority.NORMAL,
                PacketType.Play.Server.CHAT,
                PacketType.Play.Server.BLOCK_CHANGE,
                PacketType.Play.Server.BLOCK_BREAK_ANIMATION,
                PacketType.Play.Server.PLAYER_INFO
        ) {
            @Override
            public void onPacketSending(PacketEvent event) {
                handlePackage(event);
            }

            @Override
            public void onPacketReceiving(PacketEvent event) {
                System.out.println("NOT THAT RN!");
//                handlePackage(event);
            }

            private void handlePackage(PacketEvent event) {
                PacketContainer packet = event.getPacket();
                if(event.getPacket().getType() == null) return;

                Object serialized = packet.serializeToBuffer();
                PacketDataSerializer realSerializer = (PacketDataSerializer)serialized;
                byte[] data = realSerializer.array();

                if (packagesFromPeers.contains(Arrays.hashCode(data))) {
                    // TODO: I think at this point the duplication was prevented, (and I can remove it)?
                    return;
                }

                PeerCommunicator.redirectPackage(event.getPacket().getType(), event.getPlayer().getUniqueId(), data);
            }
        };

        protocolManager.addPacketListener(packetListener);
    }
}
