package ru.vesperia.economy.cosmetics;

import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import ru.vesperia.economy.VesperiaEconomy;
import ru.vesperia.economy.cosmetics.config.*;

import java.io.File;
import java.math.RoundingMode;
import java.util.*;

public class CosmeticsConfig {

    private final VesperiaEconomy plugin;
    private EngineConfig engineConfig;
    private ShopConfig shopConfig;
    private final Map<Category, Map<String, CosmeticItemConfig>> cosmetics;

    public CosmeticsConfig(VesperiaEconomy plugin) {
        this.plugin = plugin;
        this.cosmetics = new HashMap<>();
    }

    public boolean loadConfig() {
        File cosmeticsFile = new File(plugin.getDataFolder(), "cosmetics.yml");
        
        if (!cosmeticsFile.exists()) {
            plugin.saveResource("cosmetics.yml", false);
        }

        FileConfiguration config = YamlConfiguration.loadConfiguration(cosmeticsFile);

        // Загрузка настроек движка
        ConfigurationSection engineSection = config.getConfigurationSection("engine");
        if (engineSection != null) {
            engineConfig = new EngineConfig(
                engineSection.getInt("update_rate_ticks", 4),
                engineSection.getInt("max_active_effects", 4),
                engineSection.getBoolean("hide_on_vanish", true),
                engineSection.getBoolean("hide_on_spectate", true)
            );
        } else {
            engineConfig = new EngineConfig(4, 4, true, true);
        }

        // Загрузка настроек магазина
        ConfigurationSection shopSection = config.getConfigurationSection("shop");
        if (shopSection != null) {
            Material filler1;
            Material filler2;
            try {
                filler1 = Material.valueOf(shopSection.getString("fillers.style_1", "PURPLE_STAINED_GLASS_PANE").toUpperCase());
            } catch (IllegalArgumentException e) {
                filler1 = Material.PURPLE_STAINED_GLASS_PANE;
            }
            try {
                filler2 = Material.valueOf(shopSection.getString("fillers.style_2", "MAGENTA_STAINED_GLASS_PANE").toUpperCase());
            } catch (IllegalArgumentException e) {
                filler2 = Material.MAGENTA_STAINED_GLASS_PANE;
            }

            String roundingModeStr = shopSection.getString("rounding_mode", "FLOOR").toUpperCase();
            RoundingMode roundingMode;
            try {
                roundingMode = RoundingMode.valueOf(roundingModeStr);
            } catch (IllegalArgumentException e) {
                roundingMode = RoundingMode.FLOOR;
            }

            shopConfig = new ShopConfig(
                shopSection.getString("title", "<gradient:#9F00FF:#8000FF>Магазин Vesperia</gradient>"),
                filler1,
                filler2,
                shopSection.getInt("weekly_discount", 10),
                roundingMode
            );
        } else {
            shopConfig = new ShopConfig(
                "<gradient:#9F00FF:#8000FF>Магазин Vesperia</gradient>",
                Material.PURPLE_STAINED_GLASS_PANE,
                Material.MAGENTA_STAINED_GLASS_PANE,
                10,
                RoundingMode.FLOOR
            );
        }

        // Загрузка косметики по категориям
        for (Category category : Category.values()) {
            String categoryName = category.name().toLowerCase();
            ConfigurationSection categorySection = config.getConfigurationSection(categoryName);
            
            if (categorySection != null) {
                Map<String, CosmeticItemConfig> categoryCosmetics = new HashMap<>();
                
                for (String cosmeticId : categorySection.getKeys(false)) {
                    ConfigurationSection cosmeticSection = categorySection.getConfigurationSection(cosmeticId);
                    if (cosmeticSection != null) {
                        CosmeticItemConfig cosmetic = loadCosmeticItem(cosmeticId, cosmeticSection);
                        if (cosmetic != null && cosmetic.isEnabled()) {
                            categoryCosmetics.put(cosmeticId, cosmetic);
                        }
                    }
                }
                
                cosmetics.put(category, categoryCosmetics);
            }
        }

        plugin.getLogger().info("Loaded cosmetics configuration: " + cosmetics.size() + " categories");
        return true;
    }

    private CosmeticItemConfig loadCosmeticItem(String id, ConfigurationSection section) {
        boolean enabled = section.getBoolean("enabled", true);
        String name = section.getString("name", "Unknown");
        Rarity rarity;
        try {
            rarity = Rarity.valueOf(section.getString("rarity", "COMMON").toUpperCase());
        } catch (IllegalArgumentException e) {
            rarity = Rarity.COMMON;
        }

        List<String> description = section.getStringList("description");
        if (description.isEmpty()) {
            description = Collections.singletonList("");
        }

        // Загрузка иконки
        ConfigurationSection iconSection = section.getConfigurationSection("icon");
        IconConfig icon = null;
        if (iconSection != null) {
            Material iconType;
            try {
                iconType = Material.valueOf(iconSection.getString("type", "PLAYER_HEAD").toUpperCase());
            } catch (IllegalArgumentException e) {
                iconType = Material.PLAYER_HEAD;
            }
            String texture = iconSection.getString("texture", "");
            icon = new IconConfig(iconType, texture);
        }

        // Загрузка партиклов
        Particle particle;
        try {
            particle = Particle.valueOf(section.getString("particle", "END_ROD").toUpperCase());
        } catch (IllegalArgumentException e) {
            particle = Particle.END_ROD;
        }

        Particle particleSecondary = null;
        if (section.contains("particle_secondary")) {
            try {
                particleSecondary = Particle.valueOf(section.getString("particle_secondary").toUpperCase());
            } catch (IllegalArgumentException e) {
                // Игнорируем ошибку
            }
        }

        String shape = section.getString("shape", "WINGS_STATIC");

        // Загрузка цены
        ConfigurationSection priceSection = section.getConfigurationSection("price");
        PriceConfig price = null;
        if (priceSection != null) {
            price = new PriceConfig(
                priceSection.getInt("1_day", 0),
                priceSection.getInt("7_days", 0)
            );
        }

        if (icon == null) {
            icon = new IconConfig(Material.PLAYER_HEAD, "");
        }
        if (price == null) {
            price = new PriceConfig(0, 0);
        }

        return new CosmeticItemConfig(id, enabled, name, rarity, description, icon, 
                                     particle, particleSecondary, shape, price);
    }

    public EngineConfig getEngineConfig() {
        return engineConfig;
    }

    public ShopConfig getShopConfig() {
        return shopConfig;
    }

    public Map<Category, Map<String, CosmeticItemConfig>> getCosmetics() {
        return cosmetics;
    }

    public Map<String, CosmeticItemConfig> getCosmeticsByCategory(Category category) {
        return cosmetics.getOrDefault(category, new HashMap<>());
    }

    public CosmeticItemConfig getCosmetic(Category category, String id) {
        return cosmetics.getOrDefault(category, new HashMap<>()).get(id);
    }
}

