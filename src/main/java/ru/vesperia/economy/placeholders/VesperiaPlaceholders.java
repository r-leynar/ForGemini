package ru.vesperia.economy.placeholders;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import ru.vesperia.economy.VesperiaEconomy;

public class VesperiaPlaceholders extends PlaceholderExpansion {

    private final VesperiaEconomy plugin;

    public VesperiaPlaceholders(VesperiaEconomy plugin) {
        this.plugin = plugin;
    }

    @Override
    public String getIdentifier() {
        return "vesperia";
    }

    @Override
    public String getAuthor() {
        return "VesperiaTeam";
    }

    @Override
    public String getVersion() {
        return plugin.getDescription().getVersion();
    }

    @Override
    public String onRequest(OfflinePlayer player, String params) {
        if (player == null) {
            return "";
        }

        switch (params.toLowerCase()) {
            case "balance":
            case "stars":
                return String.valueOf(plugin.getCurrencyManager().getBalance(player.getUniqueId()));
            case "balance_formatted":
            case "stars_formatted":
                long balance = plugin.getCurrencyManager().getBalance(player.getUniqueId());
                return balance + " ✯";
            case "active_wings":
                // TODO: получить активные крылья из ActiveEffectsManager
                return "Нет";
            case "active_legs":
                return "Нет";
            case "active_body":
                return "Нет";
            case "active_trail":
                return "Нет";
            case "cosmetics_count":
                // TODO: реализовать подсчет купленной косметики
                return "0/0";
            default:
                return null;
        }
    }
}

