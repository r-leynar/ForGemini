package ru.vesperia.economy.cosmetics.engine;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import ru.vesperia.economy.VesperiaEconomy;
import ru.vesperia.economy.cosmetics.ActiveEffectsManager;
import ru.vesperia.economy.cosmetics.config.Category;
import ru.vesperia.economy.cosmetics.config.CosmeticItemConfig;
import ru.vesperia.economy.cosmetics.shapes.ShapeFactory;
import ru.vesperia.economy.cosmetics.shapes.ShapeRenderer;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ParticleEngine extends BukkitRunnable {

    private final VesperiaEconomy plugin;
    private final ActiveEffectsManager effectsManager;
    private final Map<Player, Integer> frameCounters = new ConcurrentHashMap<>();

    public ParticleEngine(VesperiaEconomy plugin) {
        this.plugin = plugin;
        this.effectsManager = plugin.getActiveEffectsManager();
    }

    @Override
    public void run() {
        // Рендеринг партиклов для всех игроков
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            // Проверка видимости
            if (plugin.getCosmeticsConfig().getEngineConfig().isHideOnVanish() && 
                player.hasPotionEffect(org.bukkit.potion.PotionEffectType.INVISIBILITY)) {
                continue;
            }
            
            if (plugin.getCosmeticsConfig().getEngineConfig().isHideOnSpectate() && 
                player.getGameMode() == org.bukkit.GameMode.SPECTATOR) {
                continue;
            }
            
            // Получаем активные эффекты игрока
            Map<Category, String> activeEffects = effectsManager.getActiveEffects(player);
            
            if (activeEffects.isEmpty()) {
                // Очищаем счетчик кадров если нет эффектов
                frameCounters.remove(player);
                continue;
            }
            
            // Получаем счетчик кадров для анимации
            int frame = frameCounters.getOrDefault(player, 0);
            frameCounters.put(player, frame + 1);
            
            // Отладочное логирование
            if (plugin.getConfigManager().isDebug() && frame % 40 == 0) {
                plugin.getLogger().info("Рендеринг партиклов для " + player.getName() + ": " + activeEffects.size() + " эффектов");
            }
            
            // Рендерим каждый активный эффект
            for (Map.Entry<Category, String> entry : activeEffects.entrySet()) {
                Category category = entry.getKey();
                String cosmeticId = entry.getValue();
                
                CosmeticItemConfig cosmetic = plugin.getCosmeticsConfig().getCosmetic(category, cosmeticId);
                if (cosmetic == null || !cosmetic.isEnabled()) {
                    continue;
                }
                
                // Создаем форму
                ShapeRenderer shape = ShapeFactory.createShape(cosmetic.getShape(), category);
                
                // Вычисляем позиции партиклов
                List<Location> particleLocations = shape.render(player, frame);
                
                if (particleLocations.isEmpty()) {
                    continue;
                }
                
                // Спавним партиклы для всех игроков в радиусе (с учетом настроек)
                Particle particle = cosmetic.getParticle();
                Particle particleSecondary = cosmetic.getParticleSecondary();
                
                // Отладочное логирование
                if (plugin.getConfigManager().isDebug() && frame % 40 == 0) {
                    plugin.getLogger().info("Рендеринг " + particleLocations.size() + " партиклов для " + 
                        player.getName() + " (косметика: " + cosmeticId + ", категория: " + category + 
                        ", партикл: " + particle + ")");
                }
                
                // Проверка что партикл не null
                if (particle == null) {
                    plugin.getLogger().warning("Партикл null для косметики " + cosmeticId + " в категории " + category);
                    continue;
                }
                
                for (Player viewer : player.getWorld().getPlayers()) {
                    // Проверяем настройку скрытия чужой косметики
                    if (!viewer.getUniqueId().equals(player.getUniqueId())) {
                        boolean hideOthers = plugin.getCosmeticsDAO().getPlayerSetting(viewer.getUniqueId(), false);
                        if (hideOthers) {
                            continue; // Пропускаем этого зрителя
                        }
                    }
                    
                    // Проверка расстояния (оптимизация)
                    if (viewer.getLocation().distance(player.getLocation()) > 48) {
                        continue;
                    }
                    
                    // Спавним партиклы для этого зрителя
                    for (Location loc : particleLocations) {
                        if (loc.getWorld() == null || !loc.getWorld().equals(player.getWorld())) {
                            continue;
                        }
                        
                        try {
                            // Используем spawnParticle через мир для надежности
                            loc.getWorld().spawnParticle(particle, loc, 1, 0, 0, 0, 0, null, true);
                            
                            // Вторичный партикл (если есть)
                            if (particleSecondary != null) {
                                loc.getWorld().spawnParticle(particleSecondary, loc, 1, 0, 0, 0, 0, null, true);
                            }
                        } catch (Exception e) {
                            if (plugin.getConfigManager().isDebug()) {
                                plugin.getLogger().warning("Ошибка при спавне партикла: " + e.getMessage());
                            }
                        }
                    }
                }
            }
        }
    }

    public ActiveEffectsManager getEffectsManager() {
        return effectsManager;
    }
}

