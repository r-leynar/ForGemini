package ru.vesperia.economy.database;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import ru.vesperia.economy.VesperiaEconomy;
import ru.vesperia.economy.config.DatabaseConfig;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;

public class DatabaseManager {

    private final VesperiaEconomy plugin;
    private final DatabaseConfig config;
    private HikariDataSource dataSource;

    public DatabaseManager(VesperiaEconomy plugin, DatabaseConfig config) {
        this.plugin = plugin;
        this.config = config;
    }

    public boolean initialize() {
        try {
            // Создание папки плагина если её нет (для SQLite)
            if (config.getType() == DatabaseConfig.DatabaseType.SQLITE) {
                plugin.getDataFolder().mkdirs();
            }
            
            HikariConfig hikariConfig = new HikariConfig();
            hikariConfig.setJdbcUrl(config.getJdbcUrl(plugin));
            
            if (config.getType() == DatabaseConfig.DatabaseType.MYSQL) {
                hikariConfig.setUsername(config.getUsername());
                hikariConfig.setPassword(config.getPassword());
                hikariConfig.setDriverClassName("com.mysql.cj.jdbc.Driver");
                hikariConfig.setMaximumPoolSize(10);
                hikariConfig.setMinimumIdle(2);
            } else {
                // SQLite - используем оригинальный класс драйвера (не релокализованный для работы нативных библиотек)
                // SQLite JDBC автоматически загружает нативные библиотеки из jar
                // Нативные библиотеки должны быть в оригинальном пакете org.sqlite
                try {
                    // Явная загрузка драйвера для проверки доступности
                    Class.forName("org.sqlite.JDBC");
                    plugin.getLogger().info("SQLite JDBC driver loaded successfully");
                } catch (ClassNotFoundException e) {
                    plugin.getLogger().severe("SQLite JDBC driver not found! SQLite functionality will not work.");
                    plugin.getLogger().severe("Make sure sqlite-jdbc is included in the plugin jar.");
                    return false;
                }
                hikariConfig.setDriverClassName("org.sqlite.JDBC");
                hikariConfig.setMaximumPoolSize(1);
            }

            hikariConfig.setPoolName("VesperiaStars-Pool");
            // Увеличиваем таймаут для SQLite, так как нативные библиотеки могут загружаться медленно
            int connectionTimeout = config.getType() == DatabaseConfig.DatabaseType.SQLITE ? 60000 : 30000;
            hikariConfig.setConnectionTimeout(connectionTimeout);
            hikariConfig.setIdleTimeout(600000);
            hikariConfig.setMaxLifetime(1800000);

            dataSource = new HikariDataSource(hikariConfig);

            // Тест подключения
            try (Connection connection = dataSource.getConnection()) {
                plugin.getLogger().info("Database connection established successfully!");
            }

            // Создание таблиц
            createTables();

            return true;
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to initialize database!", e);
            return false;
        }
    }

    private void createTables() {
        String prefix = config.getTablePrefix();
        boolean isMySQL = config.getType() == DatabaseConfig.DatabaseType.MYSQL;

        // Таблица балансов
        String balancesTable = "CREATE TABLE IF NOT EXISTS " + prefix + "balances (" +
                "player_uuid VARCHAR(36) PRIMARY KEY, " +
                "balance BIGINT NOT NULL DEFAULT 0" +
                ")";

        // Таблица активной косметики
        String autoIncrement = isMySQL ? "AUTO_INCREMENT" : "AUTOINCREMENT";
        String cosmeticsTable = "CREATE TABLE IF NOT EXISTS " + prefix + "active_cosmetics (" +
                "id INTEGER PRIMARY KEY " + autoIncrement + ", " +
                "player_uuid VARCHAR(36) NOT NULL, " +
                "category VARCHAR(20) NOT NULL, " +
                "cosmetic_id VARCHAR(50) NOT NULL, " +
                "expires_at BIGINT NOT NULL";
        
        if (isMySQL) {
            cosmeticsTable += ", UNIQUE KEY unique_player_category (player_uuid, category)";
        } else {
            cosmeticsTable += ", UNIQUE(player_uuid, category)";
        }
        cosmeticsTable += ")";

        // Таблица купленной косметики (для истории)
        String purchasedCosmeticsTable = "CREATE TABLE IF NOT EXISTS " + prefix + "purchased_cosmetics (" +
                "id INTEGER PRIMARY KEY " + autoIncrement + ", " +
                "player_uuid VARCHAR(36) NOT NULL, " +
                "category VARCHAR(20) NOT NULL, " +
                "cosmetic_id VARCHAR(50) NOT NULL, " +
                "purchased_at BIGINT NOT NULL, " +
                "expires_at BIGINT" +
                ")";

        // Таблица настроек игроков (например, скрытие чужой косметики)
        String playerSettingsTable = "CREATE TABLE IF NOT EXISTS " + prefix + "player_settings (" +
                "player_uuid VARCHAR(36) PRIMARY KEY, " +
                "hide_others_cosmetics BOOLEAN NOT NULL DEFAULT 0" +
                ")";

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {

            statement.execute(balancesTable);
            statement.execute(cosmeticsTable);
            statement.execute(purchasedCosmeticsTable);
            statement.execute(playerSettingsTable);

            // Создание индексов
            if (isMySQL) {
                try {
                    statement.execute("CREATE INDEX idx_player_uuid ON " + prefix + "active_cosmetics(player_uuid)");
                    statement.execute("CREATE INDEX idx_expires_at ON " + prefix + "active_cosmetics(expires_at)");
                } catch (SQLException e) {
                    // Индексы могут уже существовать
                }
            }

            plugin.getLogger().info("Database tables created successfully!");
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to create database tables!", e);
        }
    }

    public Connection getConnection() throws SQLException {
        if (dataSource == null || dataSource.isClosed()) {
            throw new SQLException("DataSource is not initialized or closed!");
        }
        return dataSource.getConnection();
    }

    public void shutdown() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            plugin.getLogger().info("Database connection pool closed.");
        }
    }

    public HikariDataSource getDataSource() {
        return dataSource;
    }

    /**
     * Очищает все данные из базы данных
     */
    public boolean clearAllData() {
        String prefix = config.getTablePrefix();
        
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {
            
            // Отключаем проверку внешних ключей для SQLite
            if (config.getType() == DatabaseConfig.DatabaseType.SQLITE) {
                statement.execute("PRAGMA foreign_keys = OFF");
            }
            
            // Очистка всех таблиц
            statement.execute("DELETE FROM " + prefix + "balances");
            statement.execute("DELETE FROM " + prefix + "active_cosmetics");
            statement.execute("DELETE FROM " + prefix + "purchased_cosmetics");
            statement.execute("DELETE FROM " + prefix + "player_settings");
            
            // Включаем обратно проверку внешних ключей для SQLite
            if (config.getType() == DatabaseConfig.DatabaseType.SQLITE) {
                statement.execute("PRAGMA foreign_keys = ON");
            }
            
            plugin.getLogger().info("All database data cleared successfully!");
            return true;
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to clear database!", e);
            return false;
        }
    }

    /**
     * Очищает все данные конкретного игрока
     */
    public boolean clearPlayerData(java.util.UUID playerUUID) {
        String prefix = config.getTablePrefix();
        String uuidString = playerUUID.toString();
        
        try (Connection connection = getConnection();
             java.sql.PreparedStatement statement = connection.prepareStatement(
                "DELETE FROM " + prefix + "balances WHERE player_uuid = ?;" +
                "DELETE FROM " + prefix + "active_cosmetics WHERE player_uuid = ?;" +
                "DELETE FROM " + prefix + "purchased_cosmetics WHERE player_uuid = ?;" +
                "DELETE FROM " + prefix + "player_settings WHERE player_uuid = ?;"
             )) {
            
            // Выполняем удаление для каждой таблицы отдельно (некоторые БД не поддерживают множественные запросы)
            try (java.sql.PreparedStatement stmt1 = connection.prepareStatement(
                    "DELETE FROM " + prefix + "balances WHERE player_uuid = ?")) {
                stmt1.setString(1, uuidString);
                stmt1.executeUpdate();
            }
            
            try (java.sql.PreparedStatement stmt2 = connection.prepareStatement(
                    "DELETE FROM " + prefix + "active_cosmetics WHERE player_uuid = ?")) {
                stmt2.setString(1, uuidString);
                stmt2.executeUpdate();
            }
            
            try (java.sql.PreparedStatement stmt3 = connection.prepareStatement(
                    "DELETE FROM " + prefix + "purchased_cosmetics WHERE player_uuid = ?")) {
                stmt3.setString(1, uuidString);
                stmt3.executeUpdate();
            }
            
            try (java.sql.PreparedStatement stmt4 = connection.prepareStatement(
                    "DELETE FROM " + prefix + "player_settings WHERE player_uuid = ?")) {
                stmt4.setString(1, uuidString);
                stmt4.executeUpdate();
            }
            
            plugin.getLogger().info("Player data cleared for UUID: " + uuidString);
            return true;
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to clear player data!", e);
            return false;
        }
    }
}

