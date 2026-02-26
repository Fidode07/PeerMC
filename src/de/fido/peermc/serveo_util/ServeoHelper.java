package de.fido.peermc.serveo_util;

import com.google.gson.Gson;
import org.bukkit.ChatColor;

import java.io.*;
import java.net.Socket;

public class ServeoHelper {
    private static Integer SERVEO_PROCESS_PORT;
    public final ServeoJson serveoData;

    public ServeoHelper() {
        File serveoUrlFile = new File("PeerMC/serveo_url.json");

        // If file does not exist, stop Minecraft server
        if (!serveoUrlFile.exists()) {
            System.out.println(ChatColor.RED + "Serveo URL file does not exist. Stopping server...");
            System.exit(1);
        }

        try (BufferedReader bf = new BufferedReader(new FileReader(serveoUrlFile))) {
            StringBuilder fileContent = new StringBuilder();
            String currentLine;

            while ((currentLine = bf.readLine()) != null) {
                fileContent.append(currentLine);
            }

            String jsonString = fileContent.toString().trim();
            jsonString = jsonString.replace("\r", "").replace("\n", "");

            Gson gson = new Gson();
            serveoData = gson.fromJson(jsonString, ServeoJson.class);
            SERVEO_PROCESS_PORT = serveoData.tcp_server_port;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static void stopServeoProcess() {
        // The Server Process was embedded in the Startup of the Minecraft Server itself,
        // but it's not attached to the Minecraft Server Process
        // But the Serveo Process is running on the same machine as the Minecraft Server
        try (Socket socket = new Socket("localhost", SERVEO_PROCESS_PORT)) {
            OutputStream output = socket.getOutputStream();
            output.write("exit".getBytes());
        } catch (IOException e) {
            // Just ignore, it means the Serveo Process is already stopped
        }
    }
}
