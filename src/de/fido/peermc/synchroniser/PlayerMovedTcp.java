package de.fido.peermc.synchroniser;

import de.fido.peermc.fake_player.FakePlayerEntity;
import org.bukkit.Location;

import java.io.IOException;
import java.net.Socket;
import java.util.UUID;

public class PlayerMovedTcp {
    public static void onPlayerMovedTcp(String[] parts, Socket peerSocket) throws IOException {
        if (parts.length != 7) {
            System.out.println("Invalid player_moved message received");
            peerSocket.getOutputStream().write("player_moved player_data_missing".getBytes());
            return;
        }

        /*
         * Arg1: Player UUID
         * Arg2: X Coordinate
         * Arg3: Y Coordinate
         * Arg4: Z Coordinate
         * Arg5: Yaw Coordinate
         * Arg7: Pitch Coordinate
         */

        UUID playerUUID = UUID.fromString(parts[1]);
        double x = Double.parseDouble(parts[2]);
        double y = Double.parseDouble(parts[3]);
        double z = Double.parseDouble(parts[4]);

        float yaw = Float.parseFloat(parts[5]);
        float pitch = Float.parseFloat(parts[6]);

        Location location = new Location(null, x, y, z);
        location.setYaw(yaw);
        location.setPitch(pitch);

        FakePlayerEntity.getFakePlayer(playerUUID).move(location);
        peerSocket.getOutputStream().write("player_moved".getBytes());
    }
}
