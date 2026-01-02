package ru.vesperia.economy.currency;

import ru.vesperia.economy.VesperiaEconomy;
import ru.vesperia.economy.database.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;
import java.util.logging.Level;

public class CurrencyDAO {

    private final VesperiaEconomy plugin;
    private final DatabaseManager databaseManager;
    private final String tableName;

    public CurrencyDAO(VesperiaEconomy plugin, DatabaseManager databaseManager) {
        this.plugin = plugin;
        this.databaseManager = databaseManager;
        String prefix = plugin.getConfigManager().getDatabaseConfig().getTablePrefix();
        this.tableName = prefix + "balances";
    }

    public long getBalance(UUID playerUUID) {
        String sql = "SELECT balance FROM " + tableName + " WHERE player_uuid = ?";
        
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            
            statement.setString(1, playerUUID.toString());
            
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getLong("balance");
                }
            }
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to get balance for player " + playerUUID, e);
        }
        
        return 0;
    }

    public void setBalance(UUID playerUUID, long balance) {
        String sql = "INSERT INTO " + tableName + " (player_uuid, balance) VALUES (?, ?) " +
                     "ON CONFLICT(player_uuid) DO UPDATE SET balance = ?";
        
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            
            statement.setString(1, playerUUID.toString());
            statement.setLong(2, balance);
            statement.setLong(3, balance);
            
            statement.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to set balance for player " + playerUUID, e);
        }
    }

    public void addBalance(UUID playerUUID, long amount) {
        long currentBalance = getBalance(playerUUID);
        setBalance(playerUUID, currentBalance + amount);
    }

    public boolean removeBalance(UUID playerUUID, long amount) {
        long currentBalance = getBalance(playerUUID);
        
        if (currentBalance < amount) {
            return false;
        }
        
        setBalance(playerUUID, currentBalance - amount);
        return true;
    }

    public boolean hasBalance(UUID playerUUID, long amount) {
        return getBalance(playerUUID) >= amount;
    }
}

