package ru.vesperia.economy.commands.subcommands;

import org.bukkit.command.CommandSender;
import ru.vesperia.economy.VesperiaEconomy;
import ru.vesperia.economy.commands.SubCommand;

import java.util.HashMap;

public class ReloadSubCommand implements SubCommand {

    private final VesperiaEconomy plugin;

    public ReloadSubCommand(VesperiaEconomy plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        plugin.reloadConfig();
        plugin.getConfigManager().loadConfig();
        plugin.getMessageManager().loadMessages();
        plugin.getDropsConfig().loadConfig();
        
        plugin.getMessageManager().sendMessage((org.bukkit.entity.Player) sender, "admin.reload_success", new HashMap<>());
    }

    @Override
    public String getPermission() {
        return "vesperia.admin";
    }
}

