package de.fido.peermc.fake_player;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.wrappers.*;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.v1_12_R1.*;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_12_R1.CraftWorld;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static de.fido.peermc.PeerMC.protocolManager;

public class FakePlayerEntity extends EntityPlayer {
    private static final Map<UUID, FakePlayerEntity> fakePlayers = new HashMap<>();

    public FakePlayerEntity(MinecraftServer srv, WorldServer world, GameProfile game, PlayerInteractManager interact) {
        super(srv, world, game, interact);

        // Let's apply the settings (as a normal player would) since we try to imitate a real player
        this.playerInteractManager.b(EnumGamemode.SURVIVAL);

        fakePlayers.put(game.getId(), this);
    }

    public static Map<UUID, FakePlayerEntity> getFakePlayers() {
        return fakePlayers;
    }

    public static FakePlayerEntity getFakePlayer(UUID uuid) {
        return fakePlayers.get(uuid);
    }

    public void move(Location targetLocation) {
        double x = targetLocation.getX();
        double y = targetLocation.getY();
        double z = targetLocation.getZ();

        float yaw = targetLocation.getYaw();
        float pitch = targetLocation.getPitch();

        // Set the location
        this.setLocation(x, y, z, yaw, pitch);
        this.setYawPitch(yaw, pitch);

        // Create and send the teleport packet
        PacketContainer teleportPacket = protocolManager.createPacket(PacketType.Play.Server.ENTITY_TELEPORT);
        teleportPacket.getIntegers().write(0, this.getId());
        teleportPacket.getDoubles().write(0, x).write(1, y).write(2, z);
        teleportPacket.getBytes().write(0, (byte) (yaw * 256.0F / 360.0F)).write(1, (byte) (pitch * 256.0F / 360.0F));
        teleportPacket.getBooleans().write(0, true); // onGround

        // Create and send the look packet
        PacketContainer lookPacket = protocolManager.createPacket(PacketType.Play.Server.ENTITY_LOOK);
        lookPacket.getIntegers().write(0, this.getId());
        lookPacket.getBytes().write(0, (byte) (yaw * 256.0F / 360.0F)).write(1, (byte) (pitch * 256.0F / 360.0F));
        lookPacket.getBooleans().write(0, true); // onGround

        // Create and send the head rotation packet
        PacketContainer headRotationPacket = protocolManager.createPacket(PacketType.Play.Server.ENTITY_HEAD_ROTATION);
        headRotationPacket.getIntegers().write(0, this.getId());
        headRotationPacket.getBytes().write(0, (byte) (yaw * 256.0F / 360.0F));

        // Send the packets to all online players
        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            try {
                protocolManager.sendServerPacket(onlinePlayer, teleportPacket);
                protocolManager.sendServerPacket(onlinePlayer, lookPacket);
                protocolManager.sendServerPacket(onlinePlayer, headRotationPacket);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public static FakePlayerEntity spawn(String name, World world, Location location, UUID uuid) {
        WorldServer worldServer = ((CraftWorld) location.getWorld()).getHandle();

        // Create the fake player entity
        FakePlayerEntity fakePlayerEntity = new FakePlayerEntity(
                MinecraftServer.getServer(),
                worldServer,
                new GameProfile(uuid, name),
                new PlayerInteractManager(worldServer)
        );

        // Set the location and custom name
        fakePlayerEntity.setLocation(
                location.getX(),
                location.getY(),
                location.getZ(),
                location.getYaw(),
                location.getPitch()
        );
        fakePlayerEntity.setCustomName(name);


        // Create and send the player info packet
        PacketContainer playerInfoPacket = protocolManager.createPacket(PacketType.Play.Server.PLAYER_INFO);
        playerInfoPacket.getPlayerInfoAction().write(0, EnumWrappers.PlayerInfoAction.ADD_PLAYER);
        playerInfoPacket.getPlayerInfoDataLists().write(0,
                Collections.singletonList(new PlayerInfoData(
                        WrappedGameProfile.fromPlayer(fakePlayerEntity.getBukkitEntity()),
                        0,
                        EnumWrappers.NativeGameMode.SURVIVAL,
                        WrappedChatComponent.fromText(name)
                ))
        );

        // Create and send the named entity spawn packet
        PacketContainer namedEntitySpawnPacket = protocolManager.createPacket(PacketType.Play.Server.NAMED_ENTITY_SPAWN);
        namedEntitySpawnPacket.getIntegers().write(0, fakePlayerEntity.getId());
        namedEntitySpawnPacket.getUUIDs().write(0, uuid);
        namedEntitySpawnPacket.getDoubles().write(0, location.getX()).write(1, location.getY()).write(2, location.getZ());
        namedEntitySpawnPacket.getBytes().write(0, (byte) (location.getYaw() * 256.0F / 360.0F))
                .write(1, (byte) (location.getPitch() * 256.0F / 360.0F));

        WrappedDataWatcher watcher = new WrappedDataWatcher();
        WrappedDataWatcher.WrappedDataWatcherObject object = new WrappedDataWatcher.WrappedDataWatcherObject(0, WrappedDataWatcher.Registry.get(Byte.class));
        watcher.setObject(object, (byte) 0);
        namedEntitySpawnPacket.getDataWatcherModifier().write(0, watcher);

        // Send the packets to all online players
        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            try {
                protocolManager.sendServerPacket(onlinePlayer, playerInfoPacket);
                protocolManager.sendServerPacket(onlinePlayer, namedEntitySpawnPacket);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        return fakePlayerEntity;
    }
}
