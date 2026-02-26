package de.fido.peermc.peer_communicator;

import com.comphenix.protocol.PacketType;
import de.fido.peermc.peer_communicator.data_packages.AbstractDataPackage;
import de.fido.peermc.peer_communicator.data_packages.PackageRedirectPackage;
import de.fido.peermc.peer_communicator.data_packages.PlayerJoinedEvent;
import de.fido.peermc.peer_communicator.data_packages.PlayerMovedEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;

import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import java.util.concurrent.*;


public class PeerCommunicator {
    private static final int MAX_SEND_PEER_INFO_INTERVAL_MS = 10;
    private static final BlockingQueue<AbstractDataPackage> packageQueue = new LinkedBlockingQueue<>();
    private static final ScheduledExecutorService executor = Executors.newScheduledThreadPool(5); // Example: Use a pool size that fits your workload

    public static void publishPlayerJoinedEvent(PlayerJoinEvent playerJoinEvent) {
        packageQueue.add(new PlayerJoinedEvent(playerJoinEvent));
    }

    public static void publishPlayerMovedEvent(PlayerMoveEvent playerMoveEvent) {
        packageQueue.add(new PlayerMovedEvent(playerMoveEvent));
    }

    public static void redirectPackage(PacketType packetType, UUID playerUUID, byte[] toRedirect) {
        packageQueue.add(new PackageRedirectPackage(packetType, playerUUID, toRedirect));
    }

    public static void startQueueExecutor() {
        executor.scheduleWithFixedDelay(() -> {
            queueRun();
        }, 0, MAX_SEND_PEER_INFO_INTERVAL_MS, TimeUnit.MILLISECONDS);
    }

    private static void queueRun() {
        try {
            AbstractDataPackage dataPackage = packageQueue.poll(1, TimeUnit.SECONDS); // Poll with timeout
            if (dataPackage == null) return;
            new Thread(dataPackage::submit).start();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

