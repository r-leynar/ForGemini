package ru.vesperia.economy.cosmetics;

import org.bukkit.entity.Player;
import ru.vesperia.economy.VesperiaEconomy;
import ru.vesperia.economy.cosmetics.config.Category;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ActiveEffectsManager {

    private final VesperiaEconomy plugin;
    private final Map<UUID, Map<Category, ActiveCosmeticInfo>> activeEffects; // player -> category -> info

    public ActiveEffectsManager(VesperiaEconomy plugin) {
        this.plugin = plugin;
        this.activeEffects = new HashMap<>();
    }

    public static class ActiveCosmeticInfo {
        private final String cosmeticId;
        private final long expiresAt;

        public ActiveCosmeticInfo(String cosmeticId, long expiresAt) {
            this.cosmeticId = cosmeticId;
            this.expiresAt = expiresAt;
        }

        public String getCosmeticId() {
            return cosmeticId;
        }

        public long getExpiresAt() {
            return expiresAt;
        }

        public boolean isExpired() {
            return System.currentTimeMillis() > expiresAt;
        }
    }

    public void activateCosmetic(UUID playerUUID, Category category, String cosmeticId, long expiresAt) {
        // Удаляем предыдущую активную косметику в этой категории (если есть)
        Map<Category, ActiveCosmeticInfo> playerEffects = activeEffects.computeIfAbsent(playerUUID, k -> new HashMap<>());
        playerEffects.remove(category); // Удаляем старую
        
        // Активируем новую
        playerEffects.put(category, new ActiveCosmeticInfo(cosmeticId, expiresAt));
        
        // Сохраняем в БД
        plugin.getCosmeticsDAO().saveActiveCosmetic(playerUUID, category, cosmeticId, expiresAt);
        
        // Логирование для отладки
        if (plugin.getConfigManager().isDebug()) {
            plugin.getLogger().info("Активирована косметика: " + cosmeticId + " для игрока " + playerUUID + " в категории " + category);
        }
    }

    public void deactivateCosmetic(UUID playerUUID, Category category) {
        Map<Category, ActiveCosmeticInfo> playerEffects = activeEffects.get(playerUUID);
        if (playerEffects != null) {
            playerEffects.remove(category);
        }
        
        // Удаляем из БД
        plugin.getCosmeticsDAO().removeActiveCosmetic(playerUUID, category);
    }

    /**
     * Загружает активную косметику из БД при входе игрока
     */
    public void loadPlayerCosmetics(UUID playerUUID) {
        Map<Category, ru.vesperia.economy.cosmetics.CosmeticsDAO.ActiveCosmeticData> dbCosmetics = 
            plugin.getCosmeticsDAO().loadActiveCosmetics(playerUUID);
        
        Map<Category, ActiveCosmeticInfo> playerEffects = activeEffects.computeIfAbsent(playerUUID, k -> new HashMap<>());
        
        for (Map.Entry<Category, ru.vesperia.economy.cosmetics.CosmeticsDAO.ActiveCosmeticData> entry : dbCosmetics.entrySet()) {
            Category category = entry.getKey();
            ru.vesperia.economy.cosmetics.CosmeticsDAO.ActiveCosmeticData data = entry.getValue();
            playerEffects.put(category, new ActiveCosmeticInfo(data.getCosmeticId(), data.getExpiresAt()));
        }
    }

    public boolean isActive(UUID playerUUID, Category category) {
        Map<Category, ActiveCosmeticInfo> playerEffects = activeEffects.get(playerUUID);
        if (playerEffects == null) return false;
        
        ActiveCosmeticInfo info = playerEffects.get(category);
        if (info == null) return false;
        
        // Проверка истечения времени
        if (info.isExpired()) {
            playerEffects.remove(category);
            return false;
        }
        
        return true;
    }

    public String getActiveCosmeticId(UUID playerUUID, Category category) {
        Map<Category, ActiveCosmeticInfo> playerEffects = activeEffects.get(playerUUID);
        if (playerEffects == null) return null;
        
        ActiveCosmeticInfo info = playerEffects.get(category);
        if (info == null || info.isExpired()) {
            if (info != null && info.isExpired()) {
                playerEffects.remove(category);
            }
            return null;
        }
        
        return info.getCosmeticId();
    }

    public Map<Category, String> getActiveEffects(Player player) {
        Map<Category, String> result = new HashMap<>();
        Map<Category, ActiveCosmeticInfo> playerEffects = activeEffects.get(player.getUniqueId());
        
        if (playerEffects != null) {
            for (Map.Entry<Category, ActiveCosmeticInfo> entry : playerEffects.entrySet()) {
                if (!entry.getValue().isExpired()) {
                    result.put(entry.getKey(), entry.getValue().getCosmeticId());
                }
            }
        }
        
        return result;
    }

    /**
     * Получает информацию об активной косметике
     */
    public ActiveCosmeticInfo getActiveCosmeticInfo(UUID playerUUID, Category category) {
        Map<Category, ActiveCosmeticInfo> playerEffects = activeEffects.get(playerUUID);
        if (playerEffects == null) return null;
        return playerEffects.get(category);
    }
}

