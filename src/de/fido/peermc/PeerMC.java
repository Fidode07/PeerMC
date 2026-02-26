package de.fido.peermc;

import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import de.fido.peermc.commands.GetOnlinePeersCMD;
import de.fido.peermc.commands.SyncCMD;
import de.fido.peermc.listeners.OnPlayerOnServerStateChangedEvent;
import de.fido.peermc.package_observer.PackageObserver;
import de.fido.peermc.peer_communicator.PeerCommunicator;
import de.fido.peermc.peers.PeerManager;
import de.fido.peermc.reverse_server.ReverseTcpServer;
import de.fido.peermc.serveo_util.ServeoHelper;
import de.fido.peermc.synchroniser.PingHeartbeatScheduler;
import de.fido.peermc.synchroniser.WorldSyncScheduler;
import org.bukkit.plugin.java.JavaPlugin;

public final class PeerMC extends JavaPlugin {
    public static final String SERVER_URL = "http://192.168.178.21:5000";
    public static ServeoHelper serveoHelper;
    public static ProtocolManager protocolManager;

    @Override
    public void onEnable() {
        // Enable all that package shit
        protocolManager = ProtocolLibrary.getProtocolManager();

        getServer().getPluginManager().registerEvents(new OnPlayerOnServerStateChangedEvent(), this);

        getCommand("sync").setExecutor(new SyncCMD());
        getCommand("peers").setExecutor(new GetOnlinePeersCMD());

        serveoHelper = new ServeoHelper();

        System.out.println("Serveo URL: " + serveoHelper.serveoData.serveo_url);

        ReverseTcpServer.runReverseTcpServer();

        PeerCommunicator.startQueueExecutor();

        PeerManager.loadPeers();
        PeerManager.runPeerScanScheduler();

        PingHeartbeatScheduler.startPingHeartbeatScheduler();

        PackageObserver.start();
    }

    @Override
    public void onDisable() {
        // TODO: Check if reload because on reload we don't want to stop the Serveo Process
        WorldSyncScheduler.syncWorld();
        // Stop Serveo process
        ServeoHelper.stopServeoProcess();
    }
}
