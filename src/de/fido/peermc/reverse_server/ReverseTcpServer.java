package de.fido.peermc.reverse_server;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.events.PacketContainer;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import de.fido.peermc.PeerMC;
import de.fido.peermc.fake_player.FakePlayerEntity;
import de.fido.peermc.package_observer.PackageObserver;
import de.fido.peermc.peers.Peer;
import de.fido.peermc.peers.PeerManager;
import de.fido.peermc.synchroniser.PlayerJoinedTcp;
import de.fido.peermc.synchroniser.PlayerMovedTcp;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.UnpooledByteBufAllocator;
import io.netty.util.ReferenceCountUtil;
import net.minecraft.server.v1_12_R1.PacketDataSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.io.*;
import java.lang.reflect.Field;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Arrays;
import java.util.Map;
import java.util.UUID;

import static de.fido.peermc.PeerMC.protocolManager;

public class ReverseTcpServer {
    private static final Gson gson = new Gson();

    public static void runReverseTcpServer() {
        // Start the TCP server in a new thread
        new Thread(() -> {
            try {
                runTcpServer();
            } catch (IOException e) {
                System.err.println("Failed to start TCP server: " + e.getMessage());
                System.exit(1);
            }
        }).start();
    }

    private static void runTcpServer() throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(PeerMC.serveoHelper.serveoData.internal_port)) {
            System.out.println("Server started on port " + PeerMC.serveoHelper.serveoData.internal_port);
            while (true) {
                Socket socket = serverSocket.accept();
                socket.setKeepAlive(true);
                System.out.println("Accepted connection from " + socket.getInetAddress());

                new Thread(() -> {
                    try {
                        handleRequestForever(socket);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }).start();
            }
        }
    }

    private static void handleRequestForever(Socket peerSocket) throws IOException {
        try (OutputStream output = peerSocket.getOutputStream();
             PrintWriter writer = new PrintWriter(output, true);
             InputStream input = peerSocket.getInputStream();
             BufferedReader reader = new BufferedReader(new InputStreamReader(input))) {

            String message;

            // Continuously read messages from the client
            while ((message = reader.readLine()) != null) {
                handleSocketMessage(peerSocket, message, writer);
            }
        } catch (IOException e) {
            System.out.println("Error handling client: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                peerSocket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private static void handleSocketMessage(Socket peerSocket, String message, PrintWriter writer) throws IOException {
        String[] parts = message.split(" ");

        switch (parts[0]) {
            case "ping":
                System.out.println("Sending pong back to client");
                writer.println("pong");
                break;
            case "add_peer":
                if (parts.length != 2) {
                    System.out.println("Invalid add_peer message received");
                    writer.println("add_peer url_missing");
                    break;
                }
                String peerUrl = parts[1];
                System.out.println("Adding peer: " + peerUrl);
                PeerManager.addPeer(new Peer(peerUrl));
                writer.println("peer_registered");
                break;
            case "player_joined":
                PlayerJoinedTcp.onPlayerJoinedTcp(parts, peerSocket);
                break;
            case "player_moved":
                PlayerMovedTcp.onPlayerMovedTcp(parts, peerSocket);
                break;
            case "redirect_package":
//                // Apply package
//                String jsonString = String.join(" ", Arrays.copyOfRange(parts, 1, parts.length));
//                System.out.println("The json: " + jsonString);
//
//                WrappedChatComponent chatComponent = WrappedChatComponent.fromJson(jsonString);
//
//                // Create packet
//                PacketContainer packet = protocolManager.createPacket(PacketType.Play.Server.CHAT);
//                packet.getChatComponents().write(0, chatComponent);
////                packet.getBytes().write(0, (byte) 0); // 0 for "chat", 1 for "system", etc.
//
//                // Send packet to all players


//                for (Player player : Bukkit.getOnlinePlayers()) {
//                    protocolManager.sendServerPacket(player, packet);
//                }

//                HEEEE

//                String jsonString = String.join(" ", Arrays.copyOfRange(parts, 1, parts.length));
//                System.out.println("The json: " + jsonString);
//
//                JsonObject packetJson = new JsonParser().parse(jsonString).getAsJsonObject();
//                String packetType = packetJson.get("packetType").getAsString();
//                JsonObject data = packetJson.getAsJsonObject("data");
//
//                System.out.println("Received packet type: " + packetType);
//                System.out.println("Packet data: " + data.toString());

//                try {
//                    PacketType pt = (PacketType) PacketType.fromName(packetType).toArray()[0];
//                    System.out.println(pt);
//                    if (pt != null) {
//                        Object nmsPacketHandle = reconstructNMSHandle(packetType, data);
//                        System.out.println(nmsPacketHandle);
//                        // Try to rebuild the handle
//                        PacketContainer packet = new PacketContainer(pt, nmsPacketHandle);
//
//                        // Send the packet or perform the action with it
//                        Player[] tmpPlayers = Bukkit.getOnlinePlayers().toArray(new Player[0]);
//
//                        PackageObserver.packagesFromPeers.put(packet, 0);
//                        protocolManager.receiveClientPacket(tmpPlayers[0], packet);
//                    } else {
//                        System.out.println("Unknown packet type: " + packetType);
//                    }
//                } catch (Exception e) {
//                    e.printStackTrace();
//                }
                String packetTypeStr = parts[1];
                String fakePlayerUUID = parts[2];
                FakePlayerEntity sourcePlayer = FakePlayerEntity.getFakePlayer(UUID.fromString(fakePlayerUUID));

                PacketType packetType = (PacketType) PacketType.fromName(packetTypeStr).toArray()[0];

                byte[] data = String.join(" ", Arrays.copyOfRange(parts, 3, parts.length)).getBytes();
                PackageObserver.packagesFromPeers.add(Arrays.hashCode(data));

                ByteBuf byteBuf = UnpooledByteBufAllocator.DEFAULT.buffer();
                byteBuf.writeBytes(data);

                PacketDataSerializer serializer = new PacketDataSerializer(byteBuf);

                Object deserialized = PacketContainer.deserializeFromBuffer(packetType, serializer);
                ReferenceCountUtil.safeRelease(serializer);
                PacketContainer cont = new PacketContainer(packetType, deserialized);

                protocolManager.sendServerPacket(sourcePlayer.getBukkitEntity(), cont);
                writer.println("package_applied");
                break;
            default:
                System.out.println("Unknown message received");
                writer.println("unknown_command");
        }
        writer.flush();
    }

    private static Object reconstructNMSHandle(String packetType, JsonObject data) throws Exception {
        PacketType type = (PacketType) PacketType.fromName(packetType).toArray()[0];
        System.out.println(type.getPacketClass());
        Class<?> packetClass = type.getPacketClass();

        Object packetHandle = packetClass.getConstructor().newInstance();

        for (Map.Entry<String, JsonElement> entry : data.entrySet()) {
            String fieldName = entry.getKey();
            JsonElement value = entry.getValue();
            Field field = packetClass.getDeclaredField(fieldName);
            field.setAccessible(true);
            Object fieldValue = gson.fromJson(value, field.getType());
            field.set(packetHandle, fieldValue);
        }

        return packetHandle;
    }
}
