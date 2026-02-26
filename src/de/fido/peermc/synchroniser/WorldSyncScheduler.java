package de.fido.peermc.synchroniser;

import de.fido.peermc.PeerMC;
import org.apache.hc.client5.http.entity.mime.MultipartEntityBuilder;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.HttpEntity;
import org.apache.hc.core5.http.ParseException;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitTask;
import org.zeroturnaround.zip.ZipUtil;

import java.io.File;
import java.io.IOException;

import static de.fido.peermc.PeerMC.SERVER_URL;

enum WorldType {
    WORLD("world", "world"),
    NETHER("world_nether", "nether"),
    END("world_the_end", "the_end");

    private final String folderName;
    private final String serverKey;

    WorldType(String folderName, String serverKey) {
        this.folderName = folderName;
        this.serverKey = serverKey;
    }

    public String getFolderName() {
        return folderName;
    }

    public String getServerKey() {
        return serverKey;
    }
}

public class WorldSyncScheduler {
    private static final int SYNC_INTERVAL = 120; // 2 Minutes
    private static final String SERVER_ENDPOINT = SERVER_URL + "/upload_world/";
    private static BukkitTask scheduler = null;

    public static void startSyncScheduler() {
        scheduler = Bukkit.getScheduler().runTaskTimerAsynchronously(PeerMC.getPlugin(PeerMC.class), WorldSyncScheduler::syncWorld, 0, SYNC_INTERVAL * 20);
    }

    public static void stopSyncScheduler() {
        if (scheduler != null) {
            scheduler.cancel();
        }
    }

    public static void syncWorld() {
        Bukkit.getServer().dispatchCommand(Bukkit.getConsoleSender(), "save-all");

        for (WorldType worldType : WorldType.values()) {
            String folderName = worldType.getFolderName();
            File zipFile = new File('.' + File.separator + "export_" + folderName + ".zip");
            ZipUtil.pack(new File('.' + File.separator + folderName), zipFile);


            // Do POST Request to the server to upload the file

            try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
                HttpPost httpPost = new HttpPost(SERVER_ENDPOINT + worldType.getServerKey());
                HttpEntity multipartEntity = MultipartEntityBuilder.create()
                        .addBinaryBody("world_file", zipFile)
                        .build();

                httpPost.setEntity(multipartEntity);

                try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                    System.out.println(EntityUtils.toString(response.getEntity()));
                } catch (ParseException e) {
                    throw new RuntimeException(e);
                }

                // Delete zip file
                zipFile.deleteOnExit();

                System.out.println("Request was sent!");
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
