package ru.vesperia.economy.permissions;

import org.bukkit.entity.Player;
import ru.vesperia.economy.VesperiaEconomy;
import ru.vesperia.economy.cosmetics.config.Category;
import ru.vesperia.economy.cosmetics.config.Rarity;

public class PermissionChecker {

    private final VesperiaEconomy plugin;

    public PermissionChecker(VesperiaEconomy plugin) {
        this.plugin = plugin;
    }

    /**
     * Проверяет, куплена ли косметика в БД (для отображения статуса)
     */
    public boolean hasPurchased(Player player, Category category, String cosmeticId) {
        return plugin.getCosmeticsDAO().hasPurchased(player.getUniqueId(), category, cosmeticId);
    }

    /**
     * Проверяет доступ к косметике (БД ИЛИ права)
     */
    public boolean hasAccess(Player player, Category category, String cosmeticId) {
        // Проверка БД (куплено ли)
        boolean purchased = plugin.getCosmeticsDAO().hasPurchased(player.getUniqueId(), category, cosmeticId);
        if (purchased) {
            return true;
        }
        
        // Проверка Permission (только если не куплено в БД)
        if (player.hasPermission("vesperia.cosmetic.*")) {
            return true;
        }
        
        // Получаем редкость из конфига
        ru.vesperia.economy.cosmetics.config.CosmeticItemConfig cosmetic = 
            plugin.getCosmeticsConfig().getCosmetic(category, cosmeticId);
        if (cosmetic != null) {
            Rarity rarity = cosmetic.getRarity();
            if (player.hasPermission("vesperia.rarity." + rarity.name().toLowerCase())) {
                return true;
            }
        }
        
        // Проверка по категории
        if (player.hasPermission("vesperia.category." + category.name().toLowerCase())) {
            return true;
        }
        
        // Проверка конкретного товара
        if (player.hasPermission("vesperia.cosmetic." + category.name().toLowerCase() + "." + cosmeticId)) {
            return true;
        }
        
        return false;
    }
}

