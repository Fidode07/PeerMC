package de.fido.peermc.peers;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.fido.peermc.PeerMC;
import de.fido.peermc.peer_communicator.PeerCommunicator;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.io.HttpClientResponseHandler;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerJoinEvent;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;

public class PeerManager {
    // TODO: Think about how to threat the peers (URLs are currently treated as unique ... ouff)
    public static final HashMap<String, Peer> peerMap = new HashMap<>();

    private static final String PEERS_ENDPOINT = "/get_online_servers/";
    private static final Integer MIN_LAST_SEEN = 60; // 60 seconds
    private static final Integer SCAN_INTERVAL_SECONDS = 30; // 30 seconds

    private static JsonObject parseJsonFromResponse(ClassicHttpResponse response) throws IOException {
        // Get string response
        String jsonString = getString(response);
        jsonString = jsonString.replace("\r", "").replace("\n", "");
        jsonString = jsonString.trim();

        // Parse JSON response with gson
        JsonParser parser = new JsonParser();
        return parser.parse(jsonString).getAsJsonObject();
    }

    public static void loadPeers() {
        // This will get the peers .json from the server and load them into the list
        String url = PeerMC.SERVER_URL + PEERS_ENDPOINT + PeerMC.serveoHelper.serveoData.serveo_url;
        // Do GET Request to the server to get the peers
        CloseableHttpClient client = HttpClients.createDefault();
        HttpGet request = new HttpGet(url);

        try {
            HttpClientResponseHandler<String> responseHandler = response -> {
                int status = response.getCode();
                if (status >= 200 && status < 300) {
                    JsonObject jsonObject = parseJsonFromResponse(response);

                    List<String> peersToRemove = new ArrayList<>();

                    for (Map.Entry<String, JsonElement> key : jsonObject.entrySet()) {
                        String peerUrl = key.getKey();
                        if (peerUrl.equals(PeerMC.serveoHelper.serveoData.serveo_url)) {
                            // This is the current mirror, so we skip it
                            continue;
                        }

                        if (peerMap.containsKey(peerUrl)) {
                            // We know him already, just check if he is online and if he is just continue to next one
                            Peer peer = peerMap.get(peerUrl);
                            if (peer.isPeerOnline()) continue;
                        }

                        double lastSeen = key.getValue().getAsDouble();
                        double currentTime = (double) (System.currentTimeMillis() / 1000);

                        if (lastSeen + MIN_LAST_SEEN > currentTime) {
                            System.out.println("Indexing and saving peer " + peerUrl);

                            Peer peer = new Peer(peerUrl);
                            if (!peer.isPeerOnline()) {
                                System.out.println("Peer " + peerUrl + " is offline. Skipping...");
                                peersToRemove.add(peerUrl);
                                continue;
                            }

                            addPeer(peer);
                            if (!peer.addMirrorToPeer()) { // tell him that we are here
                                System.out.println("Failed to add mirror to peer " + peerUrl);
                                // TODO: Think about what to do here (retry, remove, ...)
                            }
                        } else {
                            // Peer is offline
                            peersToRemove.add(peerUrl);
                        }
                    }

                    // Remove offline peers
                    for (String peerUrl : peersToRemove) {
                        Peer peer = peerMap.get(peerUrl);
                        if (peer != null) {
                            removePeer(peer);
                        }
                    }

                } else {
                    throw new RuntimeException("Unexpected response status: " + status);
                }
                return null;
            };

            client.execute(request, responseHandler);
        } catch (Exception e) {
            // Shut down server since this is a critical error
            System.out.println(e.getMessage());
            System.out.println(e);
            e.printStackTrace();
            System.out.println(ChatColor.RED + "Failed to load peers. Stopping server...");
            System.exit(1);
        }
    }

    private static String getString(ClassicHttpResponse response) throws IOException {
        InputStream inputStream = response.getEntity().getContent();
        byte[] buffer = new byte[1024];
        int bytesRead;
        StringBuilder stringBuilder = new StringBuilder();
        while ((bytesRead = inputStream.read(buffer)) != -1) {
            stringBuilder.append(new String(buffer, 0, bytesRead));
        }

        // Parse JSON response
        return stringBuilder.toString();
    }

    public static void addPeer(Peer peer) {
        peerMap.put(peer.getUrl(), peer);

        // Send our player data to the peer
        for (Player player : Bukkit.getServer().getOnlinePlayers()) {
            PeerCommunicator.publishPlayerJoinedEvent(new PlayerJoinEvent(player, "Player joined the game"));
        }
    }

    public static void removePeer(Peer peer) {
        peerMap.remove(peer.getUrl());
    }

    public static void runPeerScanScheduler() {
        Bukkit.getScheduler().runTaskTimerAsynchronously(PeerMC.getPlugin(PeerMC.class), PeerManager::loadPeers, 0, SCAN_INTERVAL_SECONDS * 20);
    }
}
