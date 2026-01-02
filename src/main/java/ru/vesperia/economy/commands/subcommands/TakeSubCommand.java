package ru.vesperia.economy.commands.subcommands;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import ru.vesperia.economy.VesperiaEconomy;
import ru.vesperia.economy.commands.SubCommand;

import java.util.HashMap;
import java.util.Map;

public class TakeSubCommand implements SubCommand {

    private final VesperiaEconomy plugin;

    public TakeSubCommand(VesperiaEconomy plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage("Usage: /stars take <player> <amount>");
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

            if (plugin.getCurrencyManager().removeBalance(target.getUniqueId(), amount)) {
                Map<String, String> placeholders = new HashMap<>();
                placeholders.put("player", target.getName() != null ? target.getName() : args[1]);
                placeholders.put("amount", String.valueOf(amount));
                plugin.getMessageManager().sendMessage((org.bukkit.entity.Player) sender, "admin.take_success", placeholders);
            } else {
                plugin.getMessageManager().sendMessage((org.bukkit.entity.Player) sender, "commands.withdraw.insufficient_balance", new HashMap<>());
            }
        } catch (NumberFormatException e) {
            plugin.getMessageManager().sendMessage((org.bukkit.entity.Player) sender, "errors.invalid_amount", new HashMap<>());
        }
    }

    @Override
    public String getPermission() {
        return "vesperia.admin";
    }
}

