package ru.vesperia.economy.commands.subcommands;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import ru.vesperia.economy.VesperiaEconomy;
import ru.vesperia.economy.commands.SubCommand;
import ru.vesperia.economy.currency.StarItemManager;

import java.util.HashMap;
import java.util.Map;

public class GiveItemSubCommand implements SubCommand {

    private final VesperiaEconomy plugin;

    public GiveItemSubCommand(VesperiaEconomy plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage("Usage: /stars giveitem <player> <amount>");
            return;
        }

        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) {
            plugin.getMessageManager().sendMessage((org.bukkit.entity.Player) sender, "errors.player_not_found", new HashMap<>());
            return;
        }

        try {
            int amount = Integer.parseInt(args[2]);
            if (amount <= 0) {
                plugin.getMessageManager().sendMessage((org.bukkit.entity.Player) sender, "errors.invalid_amount", new HashMap<>());
                return;
            }

            StarItemManager starItemManager = new StarItemManager(plugin);
            var item = starItemManager.createStarItem(amount);
            target.getInventory().addItem(item);
            
            Map<String, String> placeholders = new HashMap<>();
            placeholders.put("player", target.getName());
            plugin.getMessageManager().sendMessage((org.bukkit.entity.Player) sender, "admin.giveitem_success", placeholders);
        } catch (NumberFormatException e) {
            plugin.getMessageManager().sendMessage((org.bukkit.entity.Player) sender, "errors.invalid_amount", new HashMap<>());
        }
    }

    @Override
    public String getPermission() {
        return "vesperia.admin";
    }
}

