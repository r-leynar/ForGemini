package ru.vesperia.economy.commands.subcommands;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import ru.vesperia.economy.VesperiaEconomy;
import ru.vesperia.economy.commands.SubCommand;

import java.util.HashMap;
import java.util.Map;

public class GiveSubCommand implements SubCommand {

    private final VesperiaEconomy plugin;

    public GiveSubCommand(VesperiaEconomy plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage("Usage: /stars give <player> <amount>");
            return;
        }

        OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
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

            plugin.getCurrencyManager().addBalance(target.getUniqueId(), amount);
            
            Map<String, String> placeholders = new HashMap<>();
            placeholders.put("player", target.getName() != null ? target.getName() : args[1]);
            placeholders.put("amount", String.valueOf(amount));
            plugin.getMessageManager().sendMessage((org.bukkit.entity.Player) sender, "admin.give_success", placeholders);
        } catch (NumberFormatException e) {
            plugin.getMessageManager().sendMessage((org.bukkit.entity.Player) sender, "errors.invalid_amount", new HashMap<>());
        }
    }

    @Override
    public String getPermission() {
        return "vesperia.admin";
    }
}

