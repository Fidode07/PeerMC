package de.fido.peermc.synchroniser;

import de.fido.peermc.PeerMC;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;

import static de.fido.peermc.PeerMC.SERVER_URL;

public class PingHeartbeatScheduler {
    private static final String PING_ENDPOINT = "/server_ping_heartbeat/";
    private static final Integer PING_INTERVAL_SECONDS = 20; // 1 Minute

    public static void sendPing() {
        String url = SERVER_URL + PING_ENDPOINT + PeerMC.serveoHelper.serveoData.serveo_url;

        CloseableHttpClient client = HttpClients.createDefault();
        HttpGet request = new HttpGet(url);

        try {
            client.execute(request, response -> null);
        } catch (Exception e) {
            // Stop the server, if we cant tell that we are here, we cant sync because
            // other peers will think we are offline
            System.out.println(ChatColor.RED + "Failed to send ping. Stopping server...");
            System.exit(1);
        }
    }

    public static void startPingHeartbeatScheduler() {
        Bukkit.getScheduler().runTaskTimerAsynchronously(PeerMC.getPlugin(PeerMC.class), PingHeartbeatScheduler::sendPing, 0, PING_INTERVAL_SECONDS * 20);
    }
}
