package ru.vesperia.economy.config;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import ru.vesperia.economy.VesperiaEconomy;

import java.util.ArrayList;
import java.util.List;

public class ConfigManager {

    private final VesperiaEconomy plugin;
    private DatabaseConfig databaseConfig;
    private CurrencyConfig currencyConfig;
    private boolean debug;
    private String language;

    public ConfigManager(VesperiaEconomy plugin) {
        this.plugin = plugin;
    }

    public boolean loadConfig() {
        FileConfiguration config = plugin.getConfig();

        // Загрузка настроек базы данных
        ConfigurationSection dbSection = config.getConfigurationSection("database");
        if (dbSection == null) {
            plugin.getLogger().severe("Database configuration section not found!");
            return false;
        }

        DatabaseConfig.DatabaseType dbType;
        try {
            dbType = DatabaseConfig.DatabaseType.valueOf(dbSection.getString("type", "SQLITE").toUpperCase());
        } catch (IllegalArgumentException e) {
            plugin.getLogger().warning("Invalid database type, defaulting to SQLITE");
            dbType = DatabaseConfig.DatabaseType.SQLITE;
        }

        databaseConfig = new DatabaseConfig(
            dbType,
            dbSection.getString("host", "localhost"),
            dbSection.getInt("port", 3306),
            dbSection.getString("database", "vesperia_stars"),
            dbSection.getString("username", "root"),
            dbSection.getString("password", "password"),
            dbSection.getString("table_prefix", "vesperia_")
        );

        // Загрузка основных настроек
        ConfigurationSection settingsSection = config.getConfigurationSection("settings");
        if (settingsSection != null) {
            debug = settingsSection.getBoolean("debug", false);
            language = settingsSection.getString("language", "ru");
        }

        // Загрузка настроек валют
        ConfigurationSection currenciesSection = config.getConfigurationSection("currencies");
        if (currenciesSection == null) {
            plugin.getLogger().severe("Currencies configuration section not found!");
            return false;
        }

        // Загрузка Stars конфига
        ConfigurationSection starsSection = currenciesSection.getConfigurationSection("stars");
        if (starsSection == null) {
            plugin.getLogger().severe("Stars configuration section not found!");
            return false;
        }

        CurrencyConfig.StarsConfig starsConfig = loadStarsConfig(starsSection);

        // Загрузка Dollars конфига
        ConfigurationSection dollarsSection = currenciesSection.getConfigurationSection("dollars");
        CurrencyConfig.DollarsConfig dollarsConfig = loadDollarsConfig(
            dollarsSection != null ? dollarsSection : config.createSection("currencies.dollars")
        );

        currencyConfig = new CurrencyConfig(starsConfig, dollarsConfig);

        if (debug) {
            plugin.getLogger().info("Configuration loaded successfully!");
        }

        return true;
    }

    private CurrencyConfig.StarsConfig loadStarsConfig(ConfigurationSection section) {
        boolean enabled = section.getBoolean("enabled", true);
        String displayName = section.getString("display_name", "<gradient:#9F00FF:#8000FF>Звёздочки</gradient>");
        String symbol = section.getString("symbol", "✯");
        int decimals = section.getInt("decimals", 0);
        long maxBalance = section.getLong("max_balance", 1000000);

        ConfigurationSection physicalItemSection = section.getConfigurationSection("physical_item");
        CurrencyConfig.PhysicalItemConfig physicalItem = loadPhysicalItemConfig(
            physicalItemSection != null ? physicalItemSection : section.createSection("physical_item")
        );

        return new CurrencyConfig.StarsConfig(enabled, displayName, symbol, decimals, maxBalance, physicalItem);
    }

    private CurrencyConfig.PhysicalItemConfig loadPhysicalItemConfig(ConfigurationSection section) {
        Material material;
        try {
            material = Material.valueOf(section.getString("material", "NETHER_STAR").toUpperCase());
        } catch (IllegalArgumentException e) {
            plugin.getLogger().warning("Invalid material, defaulting to NETHER_STAR");
            material = Material.NETHER_STAR;
        }

        String name = section.getString("name", "<gradient:#9F00FF:#8000FF>✧ Звезда Vesperia ✧</gradient>");
        List<String> lore = section.getStringList("lore");
        if (lore.isEmpty()) {
            lore = new ArrayList<>();
            lore.add("");
            lore.add("<gray>Редкая валюта, наполненная");
            lore.add("<gray>силой поверженных монстров.");
            lore.add("");
            lore.add("<dark_purple>Нажми ПКМ, чтобы пополнить баланс.");
        }
        boolean glow = section.getBoolean("glow", true);
        int customModelData = section.getInt("custom_model_data", 1001);

        return new CurrencyConfig.PhysicalItemConfig(material, name, lore, glow, customModelData);
    }

    private CurrencyConfig.DollarsConfig loadDollarsConfig(ConfigurationSection section) {
        boolean handleEconomy = section.getBoolean("handle_economy", false);
        String symbol = section.getString("symbol", "$");
        String format = section.getString("format", "#,##0.00");

        return new CurrencyConfig.DollarsConfig(handleEconomy, symbol, format);
    }

    public DatabaseConfig getDatabaseConfig() {
        return databaseConfig;
    }

    public CurrencyConfig getCurrencyConfig() {
        return currencyConfig;
    }

    public boolean isDebug() {
        return debug;
    }

    public String getLanguage() {
        return language;
    }
}

