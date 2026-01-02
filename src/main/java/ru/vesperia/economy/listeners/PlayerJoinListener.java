package ru.vesperia.economy.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.scheduler.BukkitRunnable;
import ru.vesperia.economy.VesperiaEconomy;

public class PlayerJoinListener implements Listener {

    private final VesperiaEconomy plugin;

    public PlayerJoinListener(VesperiaEconomy plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerJoin(PlayerJoinEvent event) {
        // Загружаем активную косметику из БД асинхронно
        new BukkitRunnable() {
            @Override
            public void run() {
                plugin.getActiveEffectsManager().loadPlayerCosmetics(event.getPlayer().getUniqueId());
            }
        }.runTaskAsynchronously(plugin);
    }
}

