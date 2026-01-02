package ru.vesperia.economy.currency;

import org.bukkit.entity.Player;
import ru.vesperia.economy.VesperiaEconomy;
import ru.vesperia.economy.config.CurrencyConfig;
import ru.vesperia.economy.database.DatabaseManager;

import java.util.UUID;

public class CurrencyManager {

    private final VesperiaEconomy plugin;
    private final CurrencyDAO currencyDAO;
    private final CurrencyConfig.StarsConfig starsConfig;

    public CurrencyManager(VesperiaEconomy plugin, DatabaseManager databaseManager) {
        this.plugin = plugin;
        this.currencyDAO = new CurrencyDAO(plugin, databaseManager);
        this.starsConfig = plugin.getConfigManager().getCurrencyConfig().getStarsConfig();
    }

    public long getBalance(Player player) {
        return getBalance(player.getUniqueId());
    }

    public long getBalance(UUID playerUUID) {
        return currencyDAO.getBalance(playerUUID);
    }

    public void addBalance(Player player, long amount) {
        addBalance(player.getUniqueId(), amount);
    }

    public void addBalance(UUID playerUUID, long amount) {
        long currentBalance = getBalance(playerUUID);
        long newBalance = currentBalance + amount;
        
        // Проверка максимального баланса
        if (newBalance > starsConfig.getMaxBalance()) {
            newBalance = starsConfig.getMaxBalance();
        }
        
        currencyDAO.setBalance(playerUUID, newBalance);
    }

    public boolean removeBalance(Player player, long amount) {
        return removeBalance(player.getUniqueId(), amount);
    }

    public boolean removeBalance(UUID playerUUID, long amount) {
        if (!hasBalance(playerUUID, amount)) {
            return false;
        }
        
        return currencyDAO.removeBalance(playerUUID, amount);
    }

    public void setBalance(Player player, long balance) {
        setBalance(player.getUniqueId(), balance);
    }

    public void setBalance(UUID playerUUID, long balance) {
        // Проверка максимального баланса
        if (balance > starsConfig.getMaxBalance()) {
            balance = starsConfig.getMaxBalance();
        }
        
        currencyDAO.setBalance(playerUUID, balance);
    }

    public boolean hasBalance(Player player, long amount) {
        return hasBalance(player.getUniqueId(), amount);
    }

    public boolean hasBalance(UUID playerUUID, long amount) {
        return currencyDAO.hasBalance(playerUUID, amount);
    }

    public String formatBalance(long balance) {
        return balance + " " + starsConfig.getSymbol();
    }
}

