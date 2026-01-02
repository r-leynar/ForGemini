package ru.vesperia.economy;

import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.vesperia.economy.config.ConfigManager;
import ru.vesperia.economy.currency.CurrencyManager;
import ru.vesperia.economy.database.DatabaseManager;
import ru.vesperia.economy.drops.DamageTracker;
import ru.vesperia.economy.drops.DropHandler;
import ru.vesperia.economy.drops.DropsConfig;
import ru.vesperia.economy.drops.ItemProtectionListener;
import ru.vesperia.economy.drops.StarPickupListener;
import ru.vesperia.economy.messages.MessageManager;
import ru.vesperia.economy.cosmetics.CosmeticsConfig;
import ru.vesperia.economy.cosmetics.CosmeticsDAO;
import ru.vesperia.economy.cosmetics.ActiveEffectsManager;
import ru.vesperia.economy.cosmetics.gui.ShopGUI;
import ru.vesperia.economy.cosmetics.gui.ShopGUIListener;
import ru.vesperia.economy.permissions.PermissionChecker;
import ru.vesperia.economy.placeholders.VesperiaPlaceholders;

public final class VesperiaEconomy extends JavaPlugin {

    private static VesperiaEconomy instance;
    private ConfigManager configManager;
    private DatabaseManager databaseManager;
    private MessageManager messageManager;
    private DropsConfig dropsConfig;
    private CurrencyManager currencyManager;
    private DamageTracker damageTracker;
    private CosmeticsConfig cosmeticsConfig;
    private CosmeticsDAO cosmeticsDAO;
    private PermissionChecker permissionChecker;
    private ActiveEffectsManager activeEffectsManager;
    private ShopGUI shopGUI;

    @Override
    public void onEnable() {
        instance = this;
        
        getLogger().info("==========================================");
        getLogger().info("     VesperiaStars v" + getDescription().getVersion());
        getLogger().info("==========================================");

        // Загрузка конфигурации
        saveDefaultConfig();
        configManager = new ConfigManager(this);
        
        if (!configManager.loadConfig()) {
            getLogger().severe("Failed to load configuration! Disabling plugin...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        // Загрузка языковых файлов
        messageManager = new MessageManager(this);
        messageManager.loadMessages();

        // Инициализация базы данных
        databaseManager = new DatabaseManager(this, configManager.getDatabaseConfig());
        if (!databaseManager.initialize()) {
            getLogger().severe("Failed to initialize database! Disabling plugin...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        // Инициализация CurrencyManager
        currencyManager = new CurrencyManager(this, databaseManager);

        // Загрузка конфигурации дропа
        dropsConfig = new DropsConfig(this);
        if (!dropsConfig.loadConfig()) {
            getLogger().warning("Failed to load drops.yml, some features may not work!");
        }

        // Загрузка конфигурации косметики
        cosmeticsConfig = new CosmeticsConfig(this);
        if (!cosmeticsConfig.loadConfig()) {
            getLogger().warning("Failed to load cosmetics.yml, cosmetics features may not work!");
        }

        // Инициализация менеджеров косметики
        cosmeticsDAO = new CosmeticsDAO(this);
        permissionChecker = new PermissionChecker(this);
        activeEffectsManager = new ActiveEffectsManager(this);
        shopGUI = new ShopGUI(this);
        
        // Регистрация слушателя GUI магазина
        getServer().getPluginManager().registerEvents(new ShopGUIListener(this, shopGUI), this);

        // Инициализация DamageTracker
        damageTracker = new DamageTracker(this);
        getServer().getPluginManager().registerEvents(damageTracker, this);

        // Регистрация слушателей дропа
        getServer().getPluginManager().registerEvents(new DropHandler(this, damageTracker), this);
        getServer().getPluginManager().registerEvents(new ItemProtectionListener(this), this);
        getServer().getPluginManager().registerEvents(new StarPickupListener(this), this);
        
        // Регистрация слушателя входа игрока
        getServer().getPluginManager().registerEvents(new ru.vesperia.economy.listeners.PlayerJoinListener(this), this);

        // Регистрация команд
        ru.vesperia.economy.commands.StarsCommand starsCommand = new ru.vesperia.economy.commands.StarsCommand(this);
        getCommand("stars").setExecutor(starsCommand);
        getCommand("stars").setTabCompleter(starsCommand);
        
        getCommand("vshop").setExecutor((sender, command, label, args) -> {
            if (sender instanceof Player) {
                starsCommand.onCommand(sender, command, label, new String[]{"shop"});
            }
            return true;
        });

        // Регистрация PlaceholderAPI
        if (getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new VesperiaPlaceholders(this).register();
            getLogger().info("PlaceholderAPI integration enabled!");
        }

        // Запуск движка партиклов
        ru.vesperia.economy.cosmetics.engine.ParticleEngine particleEngine = 
            new ru.vesperia.economy.cosmetics.engine.ParticleEngine(this);
        int updateRate = cosmeticsConfig.getEngineConfig().getUpdateRateTicks();
        particleEngine.runTaskTimer(this, 0L, updateRate);
        
        // Запуск проверки истечения косметики (каждые 60 секунд)
        new ru.vesperia.economy.listeners.CosmeticExpirationListener(this).runTaskTimer(this, 1200L, 1200L);

        getLogger().info("VesperiaStars has been enabled successfully!");
    }

    @Override
    public void onDisable() {
        getLogger().info("VesperiaStars is shutting down...");

        if (databaseManager != null) {
            databaseManager.shutdown();
        }

        getLogger().info("VesperiaStars has been disabled.");
    }

    public static VesperiaEconomy getInstance() {
        return instance;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }

    public MessageManager getMessageManager() {
        return messageManager;
    }

    public DropsConfig getDropsConfig() {
        return dropsConfig;
    }

    public CurrencyManager getCurrencyManager() {
        return currencyManager;
    }

    public DamageTracker getDamageTracker() {
        return damageTracker;
    }

    public CosmeticsConfig getCosmeticsConfig() {
        return cosmeticsConfig;
    }

    public PermissionChecker getPermissionChecker() {
        return permissionChecker;
    }

    public ActiveEffectsManager getActiveEffectsManager() {
        return activeEffectsManager;
    }

    public ShopGUI getShopGUI() {
        return shopGUI;
    }

    public CosmeticsDAO getCosmeticsDAO() {
        return cosmeticsDAO;
    }
}

