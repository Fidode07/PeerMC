package de.fido.peermc.commands;

import de.fido.peermc.synchroniser.WorldSyncScheduler;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class SyncCMD implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        System.out.println("Try sync ...");
        WorldSyncScheduler.syncWorld();
        return true;
    }
}
