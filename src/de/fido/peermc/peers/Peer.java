package de.fido.peermc.peers;

import com.comphenix.protocol.PacketType;
import de.fido.peermc.PeerMC;

import java.io.*;
import java.net.Socket;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

public class Peer {
    private final String url;
    private final String host;
    private final int port;

    private Socket socket;

    private OutputStream outputStream;
    private PrintWriter writer;
    private InputStream inputStream;
    private BufferedReader reader;

    public Peer(String url) {
        this.url = url;
        String[] parts = url.split(":");
        this.host = parts[0];
        this.port = Integer.parseInt(parts[1]);
    }

    public String getUrl() {
        return url;
    }

    public boolean isPeerOnline() {
        try {
            initSocketData();

            writer.println("ping");
            String response = reader.readLine();
            return response.equals("pong");
        } catch (Exception e) {
            close();
            return false;
        }
    }

    public void publishPlayerJoinedEvent(UUID playerUUID, String name, double x, double y, double z) {
        try {
            ensureConnection();
            writer.println("player_joined " + playerUUID + " " + name + " " + x + " " + y + " " + z);
            String response = reader.readLine();

            if (!response.equals("player_copied")) {
                throw new RuntimeException("Failed to publish player_joined event to peer: " + url);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to publish player_joined event to peer: " + url, e);
        }
    }

    public void publishPlayerMovedEvent(UUID playerUUID, double x, double y, double z, double yaw, double pitch) {
        try {
            ensureConnection();
            writer.println("player_moved " + playerUUID + " " + x + " " + y + " " + z + " " + yaw + " " + pitch);
            String response = reader.readLine();

            if (!response.equals("player_moved")) {
                throw new RuntimeException("Failed to publish player_moved event to peer: " + url);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to publish player_moved event to peer: " + url, e);
        }
    }

    public void redirectPackage(PacketType packetType, UUID playerUUID, byte[] byteArray) {
        try {
            System.out.println("Redirect Package: " + packetType.name() + " " + byteArray);
            ensureConnection();
//            writer.println("redirect_package " + packetType + " " + byteArray);
            BufferedOutputStream out = new BufferedOutputStream(this.outputStream);
            out.write(("redirect_package " + packetType.name() + " " + playerUUID.toString() + " ").getBytes(StandardCharsets.UTF_8));
            out.write(byteArray);
            out.write("\n".getBytes(StandardCharsets.UTF_8));
            out.flush();
            String response = reader.readLine();

            if (!response.equals("package_applied")) {
                throw new RuntimeException("Unable to redirect package to peer: " + url);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to redirect package to peer: " + url, e);
        }
    }

    public boolean addMirrorToPeer() {
        try {
            ensureConnection();
            writer.println("add_peer " + PeerMC.serveoHelper.serveoData.serveo_url);
            String response = reader.readLine();
            return response.equals("peer_registered");
        } catch (IOException e) {
            return false;
        }
    }

    private void initSocketData() {
        try {
            this.socket = new Socket(this.host, this.port);
            this.socket.setKeepAlive(true);

            this.outputStream = socket.getOutputStream();
            this.writer = new PrintWriter(this.outputStream, true);
            this.inputStream = socket.getInputStream();
            this.reader = new BufferedReader(new InputStreamReader(inputStream));
        } catch (Exception e) {
            throw new RuntimeException("Unable to connect to peer: " + url);
        }
    }

    private void ensureConnection() {
        if (socket == null || socket.isClosed() || !socket.isConnected()) {
            initSocketData();
        }
    }

    private void close() {
        try {
            if (inputStream != null) {
                inputStream.close();
            }

            if (outputStream != null) {
                outputStream.close();
            }

            if (socket != null) {
                socket.close();
            }

            if (writer != null) {
                this.writer.close();
            }

            if (reader != null) {
                this.reader.close();
            }
        } catch (IOException e) {
            System.err.println("Failed to close connection to peer: " + url);
        } finally {
            inputStream = null;
            outputStream = null;
            socket = null;
            writer = null;
            reader = null;
        }
    }
}
