package ru.vesperia.economy.commands.subcommands;

import org.bukkit.command.CommandSender;
import ru.vesperia.economy.VesperiaEconomy;
import ru.vesperia.economy.commands.SubCommand;
import ru.vesperia.economy.commands.TabCompletable;
import ru.vesperia.economy.database.DatabaseManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClearDBSubCommand implements SubCommand, TabCompletable {

    private final VesperiaEconomy plugin;

    public ClearDBSubCommand(VesperiaEconomy plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (args.length < 2 || !args[1].equalsIgnoreCase("confirm")) {
            Map<String, String> placeholders = new HashMap<>();
            placeholders.put("usage", "/stars cleardb confirm");
            plugin.getMessageManager().sendMessage(sender, "errors.usage", placeholders);
            sender.sendMessage("§cВНИМАНИЕ: Это удалит ВСЕ данные из базы данных!");
            sender.sendMessage("§cДля подтверждения используйте: /stars cleardb confirm");
            return;
        }

        try {
            DatabaseManager dbManager = plugin.getDatabaseManager();
            boolean success = dbManager.clearAllData();

            if (success) {
                Map<String, String> placeholders = new HashMap<>();
                plugin.getMessageManager().sendMessage(sender, "admin.cleardb_success", placeholders);
                plugin.getLogger().info("Database cleared by " + sender.getName());
            } else {
                Map<String, String> placeholders = new HashMap<>();
                plugin.getMessageManager().sendMessage(sender, "admin.cleardb_error", placeholders);
            }
        } catch (Exception e) {
            plugin.getLogger().severe("Error clearing database: " + e.getMessage());
            e.printStackTrace();
            Map<String, String> placeholders = new HashMap<>();
            plugin.getMessageManager().sendMessage(sender, "admin.cleardb_error", placeholders);
        }
    }

    @Override
    public String getPermission() {
        return "vesperia.admin";
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, String[] args) {
        if (args.length == 2) {
            List<String> completions = new ArrayList<>();
            if ("confirm".startsWith(args[1].toLowerCase())) {
                completions.add("confirm");
            }
            return completions;
        }
        return new ArrayList<>();
    }
}

