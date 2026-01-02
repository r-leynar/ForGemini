package ru.vesperia.economy.drops;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import ru.vesperia.economy.VesperiaEconomy;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class DamageTracker implements Listener {

    private final VesperiaEconomy plugin;
    // Map<UUID моба, Map<UUID игрока, урон>>
    private final Map<UUID, Map<UUID, Double>> damageMap;
    private final Map<UUID, Long> entitySpawnTime;

    public DamageTracker(VesperiaEconomy plugin) {
        this.plugin = plugin;
        this.damageMap = new ConcurrentHashMap<>();
        this.entitySpawnTime = new ConcurrentHashMap<>();
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityDamage(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player)) {
            return;
        }

        Entity entity = event.getEntity();
        UUID entityId = entity.getUniqueId();
        Player damager = (Player) event.getDamager();
        UUID playerId = damager.getUniqueId();
        double damage = event.getFinalDamage();

        // Инициализация записи для моба, если её нет
        damageMap.computeIfAbsent(entityId, k -> {
            entitySpawnTime.put(k, System.currentTimeMillis());
            return new ConcurrentHashMap<>();
        });

        // Добавление урона
        Map<UUID, Double> playerDamage = damageMap.get(entityId);
        playerDamage.merge(playerId, damage, Double::sum);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onEntityDeath(EntityDeathEvent event) {
        UUID entityId = event.getEntity().getUniqueId();
        
        // Очистка данных после смерти моба (будет вызвана после обработки дропа)
        // Очистка происходит в clearDamage()
    }

    public UUID getTopDamager(UUID entityId) {
        Map<UUID, Double> playerDamage = damageMap.get(entityId);
        
        if (playerDamage == null || playerDamage.isEmpty()) {
            return null;
        }

        return playerDamage.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
    }

    public double getDamage(UUID entityId, UUID playerId) {
        Map<UUID, Double> playerDamage = damageMap.get(entityId);
        if (playerDamage == null) {
            return 0.0;
        }
        return playerDamage.getOrDefault(playerId, 0.0);
    }

    public void clearDamage(UUID entityId) {
        damageMap.remove(entityId);
        entitySpawnTime.remove(entityId);
    }

    public void clearAll() {
        damageMap.clear();
        entitySpawnTime.clear();
    }

    // Очистка старых записей (для мобов, которые не умерли в течение 5 минут)
    public void cleanupOldEntries() {
        long currentTime = System.currentTimeMillis();
        long maxAge = 5 * 60 * 1000; // 5 минут

        Iterator<Map.Entry<UUID, Long>> iterator = entitySpawnTime.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, Long> entry = iterator.next();
            if (currentTime - entry.getValue() > maxAge) {
                damageMap.remove(entry.getKey());
                iterator.remove();
            }
        }
    }
}

