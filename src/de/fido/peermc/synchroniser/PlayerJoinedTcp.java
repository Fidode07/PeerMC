package de.fido.peermc.synchroniser;

import de.fido.peermc.fake_player.FakePlayerEntity;
import org.bukkit.Bukkit;
import org.bukkit.Location;

import java.io.IOException;
import java.net.Socket;
import java.util.UUID;

public class PlayerJoinedTcp {
    public static void onPlayerJoinedTcp(String[] parts, Socket peerSocket) throws IOException {
        if (parts.length != 6) {
            System.out.println("Invalid player_joined message received");
            peerSocket.getOutputStream().write("player_joined player_data_missing".getBytes());
            return;
        }
        UUID playerUUID = UUID.fromString(parts[1]);
        String playerName = parts[2];
        double x = Double.parseDouble(parts[3]);
        double y = Double.parseDouble(parts[4]);
        double z = Double.parseDouble(parts[5]);

        System.out.println("Player joined: " + playerName);
        // Get normal world
        net.minecraft.server.v1_12_R1.World world = ((org.bukkit.craftbukkit.v1_12_R1.CraftWorld) Bukkit.getWorlds().get(0)).getHandle();

        Location location = new Location(Bukkit.getWorlds().get(0), x, y, z);
        FakePlayerEntity.spawn(playerName, world, location, playerUUID);

        peerSocket.getOutputStream().write("player_copied".getBytes());
    }
}
