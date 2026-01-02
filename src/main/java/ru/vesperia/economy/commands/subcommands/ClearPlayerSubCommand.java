package ru.vesperia.economy.commands.subcommands;

import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import ru.vesperia.economy.VesperiaEconomy;
import ru.vesperia.economy.commands.SubCommand;
import ru.vesperia.economy.commands.TabCompletable;
import ru.vesperia.economy.database.DatabaseManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClearPlayerSubCommand implements SubCommand, TabCompletable {

    private final VesperiaEconomy plugin;

    public ClearPlayerSubCommand(VesperiaEconomy plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (args.length < 2) {
            Map<String, String> placeholders = new HashMap<>();
            placeholders.put("usage", "/stars clearplayer <nick>");
            plugin.getMessageManager().sendMessage(sender, "errors.usage", placeholders);
            return;
        }

        String playerName = args[1];
        OfflinePlayer targetPlayer = plugin.getServer().getOfflinePlayer(playerName);

        if (targetPlayer == null || !targetPlayer.hasPlayedBefore()) {
            Map<String, String> placeholders = new HashMap<>();
            placeholders.put("player", playerName);
            plugin.getMessageManager().sendMessage(sender, "errors.player_not_found", placeholders);
            return;
        }

        try {
            DatabaseManager dbManager = plugin.getDatabaseManager();
            boolean success = dbManager.clearPlayerData(targetPlayer.getUniqueId());

            if (success) {
                Map<String, String> placeholders = new HashMap<>();
                placeholders.put("player", playerName);
                plugin.getMessageManager().sendMessage(sender, "admin.clearplayer_success", placeholders);
                plugin.getLogger().info("Player data cleared for " + playerName + " by " + sender.getName());
            } else {
                Map<String, String> placeholders = new HashMap<>();
                plugin.getMessageManager().sendMessage(sender, "admin.clearplayer_error", placeholders);
            }
        } catch (Exception e) {
            plugin.getLogger().severe("Error clearing player data: " + e.getMessage());
            e.printStackTrace();
            Map<String, String> placeholders = new HashMap<>();
            plugin.getMessageManager().sendMessage(sender, "admin.clearplayer_error", placeholders);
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
            String input = args[1].toLowerCase();
            
            // Предлагаем имена онлайн игроков
            for (Player player : plugin.getServer().getOnlinePlayers()) {
                if (player.getName().toLowerCase().startsWith(input)) {
                    completions.add(player.getName());
                }
            }
            
            return completions;
        }
        
        return new ArrayList<>();
    }
}

