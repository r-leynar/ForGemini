package ru.vesperia.economy.cosmetics;

import ru.vesperia.economy.VesperiaEconomy;
import ru.vesperia.economy.cosmetics.config.Category;
import ru.vesperia.economy.database.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

public class CosmeticsDAO {

    private final VesperiaEconomy plugin;
    private final DatabaseManager databaseManager;

    public CosmeticsDAO(VesperiaEconomy plugin) {
        this.plugin = plugin;
        this.databaseManager = plugin.getDatabaseManager();
    }

    /**
     * Проверяет, купил ли игрок косметику (есть ли запись в БД)
     */
    public boolean hasPurchased(UUID playerUUID, Category category, String cosmeticId) {
        String sql = "SELECT COUNT(*) FROM " + plugin.getConfigManager().getDatabaseConfig().getTablePrefix() + 
                     "purchased_cosmetics WHERE player_uuid = ? AND category = ? AND cosmetic_id = ?";
        
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            
            statement.setString(1, playerUUID.toString());
            statement.setString(2, category.name());
            statement.setString(3, cosmeticId);
            
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("Ошибка при проверке покупки косметики: " + e.getMessage());
            if (plugin.getConfigManager().isDebug()) {
                e.printStackTrace();
            }
        }
        
        return false;
    }

    /**
     * Записывает покупку косметики в БД
     */
    public void recordPurchase(UUID playerUUID, Category category, String cosmeticId, long expiresAt) {
        String sql = "INSERT INTO " + plugin.getConfigManager().getDatabaseConfig().getTablePrefix() + 
                     "purchased_cosmetics (player_uuid, category, cosmetic_id, purchased_at, expires_at) " +
                     "VALUES (?, ?, ?, ?, ?)";
        
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            
            statement.setString(1, playerUUID.toString());
            statement.setString(2, category.name());
            statement.setString(3, cosmeticId);
            statement.setLong(4, System.currentTimeMillis());
            statement.setLong(5, expiresAt);
            
            statement.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().warning("Ошибка при записи покупки косметики: " + e.getMessage());
            if (plugin.getConfigManager().isDebug()) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Сохраняет активную косметику в БД
     */
    public void saveActiveCosmetic(UUID playerUUID, Category category, String cosmeticId, long expiresAt) {
        String prefix = plugin.getConfigManager().getDatabaseConfig().getTablePrefix();
        boolean isMySQL = plugin.getConfigManager().getDatabaseConfig().getType() == ru.vesperia.economy.config.DatabaseConfig.DatabaseType.MYSQL;
        
        String sql = isMySQL ?
            "INSERT INTO " + prefix + "active_cosmetics (player_uuid, category, cosmetic_id, expires_at) " +
            "VALUES (?, ?, ?, ?) ON DUPLICATE KEY UPDATE cosmetic_id = ?, expires_at = ?" :
            "INSERT INTO " + prefix + "active_cosmetics (player_uuid, category, cosmetic_id, expires_at) " +
            "VALUES (?, ?, ?, ?) ON CONFLICT(player_uuid, category) DO UPDATE SET cosmetic_id = ?, expires_at = ?";
        
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            
            statement.setString(1, playerUUID.toString());
            statement.setString(2, category.name());
            statement.setString(3, cosmeticId);
            statement.setLong(4, expiresAt);
            statement.setString(5, cosmeticId);
            statement.setLong(6, expiresAt);
            
            statement.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().warning("Ошибка при сохранении активной косметики: " + e.getMessage());
            if (plugin.getConfigManager().isDebug()) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Удаляет активную косметику из БД
     */
    public void removeActiveCosmetic(UUID playerUUID, Category category) {
        String sql = "DELETE FROM " + plugin.getConfigManager().getDatabaseConfig().getTablePrefix() + 
                     "active_cosmetics WHERE player_uuid = ? AND category = ?";
        
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            
            statement.setString(1, playerUUID.toString());
            statement.setString(2, category.name());
            
            statement.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().warning("Ошибка при удалении активной косметики: " + e.getMessage());
            if (plugin.getConfigManager().isDebug()) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Загружает активную косметику игрока из БД
     */
    public java.util.Map<Category, ActiveCosmeticData> loadActiveCosmetics(UUID playerUUID) {
        java.util.Map<Category, ActiveCosmeticData> result = new java.util.HashMap<>();
        String sql = "SELECT category, cosmetic_id, expires_at FROM " + 
                     plugin.getConfigManager().getDatabaseConfig().getTablePrefix() + 
                     "active_cosmetics WHERE player_uuid = ?";
        
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            
            statement.setString(1, playerUUID.toString());
            
            try (java.sql.ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    Category category = Category.valueOf(rs.getString("category"));
                    String cosmeticId = rs.getString("cosmetic_id");
                    long expiresAt = rs.getLong("expires_at");
                    
                    // Проверяем, не истекла ли косметика
                    if (expiresAt > System.currentTimeMillis()) {
                        result.put(category, new ActiveCosmeticData(cosmeticId, expiresAt));
                    }
                }
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("Ошибка при загрузке активной косметики: " + e.getMessage());
            if (plugin.getConfigManager().isDebug()) {
                e.printStackTrace();
            }
        }
        
        return result;
    }

    public static class ActiveCosmeticData {
        private final String cosmeticId;
        private final long expiresAt;

        public ActiveCosmeticData(String cosmeticId, long expiresAt) {
            this.cosmeticId = cosmeticId;
            this.expiresAt = expiresAt;
        }

        public String getCosmeticId() {
            return cosmeticId;
        }

        public long getExpiresAt() {
            return expiresAt;
        }
    }

    /**
     * Сохраняет настройку игрока (скрытие чужой косметики)
     */
    public void savePlayerSetting(UUID playerUUID, boolean hideOthersCosmetics) {
        String prefix = plugin.getConfigManager().getDatabaseConfig().getTablePrefix();
        boolean isMySQL = plugin.getConfigManager().getDatabaseConfig().getType() == ru.vesperia.economy.config.DatabaseConfig.DatabaseType.MYSQL;
        
        String sql = isMySQL ?
            "INSERT INTO " + prefix + "player_settings (player_uuid, hide_others_cosmetics) " +
            "VALUES (?, ?) ON DUPLICATE KEY UPDATE hide_others_cosmetics = ?" :
            "INSERT INTO " + prefix + "player_settings (player_uuid, hide_others_cosmetics) " +
            "VALUES (?, ?) ON CONFLICT(player_uuid) DO UPDATE SET hide_others_cosmetics = ?";
        
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            
            statement.setString(1, playerUUID.toString());
            statement.setBoolean(2, hideOthersCosmetics);
            statement.setBoolean(3, hideOthersCosmetics);
            
            statement.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().warning("Ошибка при сохранении настроек игрока: " + e.getMessage());
            if (plugin.getConfigManager().isDebug()) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Загружает настройку игрока (скрытие чужой косметики)
     */
    public boolean getPlayerSetting(UUID playerUUID, boolean defaultValue) {
        String sql = "SELECT hide_others_cosmetics FROM " + 
                     plugin.getConfigManager().getDatabaseConfig().getTablePrefix() + 
                     "player_settings WHERE player_uuid = ?";
        
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            
            statement.setString(1, playerUUID.toString());
            
            try (java.sql.ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return rs.getBoolean("hide_others_cosmetics");
                }
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("Ошибка при загрузке настроек игрока: " + e.getMessage());
            if (plugin.getConfigManager().isDebug()) {
                e.printStackTrace();
            }
        }
        
        return defaultValue;
    }
}

