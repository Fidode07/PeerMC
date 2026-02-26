package de.fido.peermc.commands;

import de.fido.peermc.peers.PeerManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class GetOnlinePeersCMD implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
//        PeerManager.loadPeers();
        sender.sendMessage(PeerManager.peerMap.keySet().toString());
        return true;
    }
}
