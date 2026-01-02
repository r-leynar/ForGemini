package ru.vesperia.economy.commands.subcommands;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import ru.vesperia.economy.VesperiaEconomy;
import ru.vesperia.economy.commands.SubCommand;
import ru.vesperia.economy.cosmetics.config.Category;

import java.util.HashMap;
import java.util.Map;

public class UnlockSubCommand implements SubCommand {

    private final VesperiaEconomy plugin;

    public UnlockSubCommand(VesperiaEconomy plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (args.length < 4) {
            sender.sendMessage("Usage: /stars unlock <player> <category> <cosmetic_id>");
            return;
        }

        OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
        if (target == null) {
            plugin.getMessageManager().sendMessage((org.bukkit.entity.Player) sender, "errors.player_not_found", new HashMap<>());
            return;
        }

        try {
            Category category = Category.valueOf(args[2].toUpperCase());
            String cosmeticId = args[3];
            
            // TODO: Реализовать разблокировку косметики через БД
            Map<String, String> placeholders = new HashMap<>();
            placeholders.put("player", target.getName() != null ? target.getName() : args[1]);
            placeholders.put("cosmetic", cosmeticId);
            plugin.getMessageManager().sendMessage((org.bukkit.entity.Player) sender, "admin.unlock_success", placeholders);
        } catch (IllegalArgumentException e) {
            sender.sendMessage("Invalid category. Valid categories: WINGS, LEGS, BODY, TRAIL");
        }
    }

    @Override
    public String getPermission() {
        return "vesperia.admin";
    }
}

