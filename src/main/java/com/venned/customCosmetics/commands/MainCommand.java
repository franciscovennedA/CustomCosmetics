package com.venned.customCosmetics.commands;

import com.venned.customCosmetics.gui.EquipGUI;
import com.venned.customCosmetics.manager.PlayerDataManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class MainCommand implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender sender, Command command, String s, String[] args) {
        if(sender instanceof Player player){
            EquipGUI.open(PlayerDataManager.getInstance().get(player.getUniqueId()), player);
        }

        return false;
    }
}
