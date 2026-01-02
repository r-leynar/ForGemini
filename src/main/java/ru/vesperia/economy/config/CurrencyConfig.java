package ru.vesperia.economy.config;

import org.bukkit.Material;
import java.util.List;

public class CurrencyConfig {

    public static class StarsConfig {
        private final boolean enabled;
        private final String displayName;
        private final String symbol;
        private final int decimals;
        private final long maxBalance;
        private final PhysicalItemConfig physicalItem;

        public StarsConfig(boolean enabled, String displayName, String symbol, int decimals, 
                          long maxBalance, PhysicalItemConfig physicalItem) {
            this.enabled = enabled;
            this.displayName = displayName;
            this.symbol = symbol;
            this.decimals = decimals;
            this.maxBalance = maxBalance;
            this.physicalItem = physicalItem;
        }

        public boolean isEnabled() {
            return enabled;
        }

        public String getDisplayName() {
            return displayName;
        }

        public String getSymbol() {
            return symbol;
        }

        public int getDecimals() {
            return decimals;
        }

        public long getMaxBalance() {
            return maxBalance;
        }

        public PhysicalItemConfig getPhysicalItem() {
            return physicalItem;
        }
    }

    public static class DollarsConfig {
        private final boolean handleEconomy;
        private final String symbol;
        private final String format;

        public DollarsConfig(boolean handleEconomy, String symbol, String format) {
            this.handleEconomy = handleEconomy;
            this.symbol = symbol;
            this.format = format;
        }

        public boolean isHandleEconomy() {
            return handleEconomy;
        }

        public String getSymbol() {
            return symbol;
        }

        public String getFormat() {
            return format;
        }
    }

    public static class PhysicalItemConfig {
        private final Material material;
        private final String name;
        private final List<String> lore;
        private final boolean glow;
        private final int customModelData;

        public PhysicalItemConfig(Material material, String name, List<String> lore, 
                                 boolean glow, int customModelData) {
            this.material = material;
            this.name = name;
            this.lore = lore;
            this.glow = glow;
            this.customModelData = customModelData;
        }

        public Material getMaterial() {
            return material;
        }

        public String getName() {
            return name;
        }

        public List<String> getLore() {
            return lore;
        }

        public boolean isGlow() {
            return glow;
        }

        public int getCustomModelData() {
            return customModelData;
        }
    }

    private final StarsConfig starsConfig;
    private final DollarsConfig dollarsConfig;

    public CurrencyConfig(StarsConfig starsConfig, DollarsConfig dollarsConfig) {
        this.starsConfig = starsConfig;
        this.dollarsConfig = dollarsConfig;
    }

    public StarsConfig getStarsConfig() {
        return starsConfig;
    }

    public DollarsConfig getDollarsConfig() {
        return dollarsConfig;
    }
}

