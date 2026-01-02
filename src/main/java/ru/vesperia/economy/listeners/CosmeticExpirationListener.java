package ru.vesperia.economy.listeners;

import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import ru.vesperia.economy.VesperiaEconomy;
import ru.vesperia.economy.cosmetics.config.Category;

import java.util.HashMap;
import java.util.Map;

public class CosmeticExpirationListener extends BukkitRunnable {

    private final VesperiaEconomy plugin;

    public CosmeticExpirationListener(VesperiaEconomy plugin) {
        this.plugin = plugin;
    }

    @Override
    public void run() {
        // Проверяем истечение косметики каждые 60 секунд
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            for (Category category : Category.values()) {
                String cosmeticId = plugin.getActiveEffectsManager().getActiveCosmeticId(player.getUniqueId(), category);
                if (cosmeticId != null) {
                    // Проверка уже происходит в getActiveCosmeticId, но нужно уведомить игрока
                    // Проверяем вручную
                    ru.vesperia.economy.cosmetics.ActiveEffectsManager.ActiveCosmeticInfo info = 
                        plugin.getActiveEffectsManager().getActiveCosmeticInfo(player.getUniqueId(), category);
                    
                    if (info != null && info.isExpired()) {
                        // Косметика истекла
                        plugin.getActiveEffectsManager().deactivateCosmetic(player.getUniqueId(), category);
                        
                        // Уведомление игрока
                        Map<String, String> placeholders = new HashMap<>();
                        ru.vesperia.economy.cosmetics.config.CosmeticItemConfig cosmetic = 
                            plugin.getCosmeticsConfig().getCosmetic(category, cosmeticId);
                        if (cosmetic != null) {
                            placeholders.put("cosmetic", cosmetic.getName().replaceAll("&[0-9a-fk-or]", ""));
                            plugin.getMessageManager().sendMessage(player, "cosmetics.expired", placeholders);
                        }
                    }
                }
            }
        }
    }
}

