package org.money.money.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.money.money.session.HubService;

public class HubCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use /hub.");
            return true;
        }

        HubService.sendToHub(player);
        player.sendMessage("§aTeleported to hub.");
        return true;
    }
}
