package ru.vesperia.economy.drops;

import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import ru.vesperia.economy.VesperiaEconomy;
import ru.vesperia.economy.currency.StarItemManager;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class StarPickupListener implements Listener {

    private final VesperiaEconomy plugin;
    private final StarItemManager starItemManager;
    private final AscensionAnimation ascensionAnimation;

    public StarPickupListener(VesperiaEconomy plugin) {
        this.plugin = plugin;
        this.starItemManager = new StarItemManager(plugin);
        this.ascensionAnimation = new AscensionAnimation(plugin);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (!event.hasItem()) {
            return;
        }

        ItemStack item = event.getItem();
        if (item == null || !starItemManager.isStarItem(item)) {
            return;
        }

        Player player = event.getPlayer();
        
        // Проверка NBT тегов для защиты
        if (item.hasItemMeta()) {
            PersistentDataContainer container = item.getItemMeta().getPersistentDataContainer();
            NamespacedKey ownerKey = new NamespacedKey(plugin, "vesperia_owner");
            NamespacedKey protectedUntilKey = new NamespacedKey(plugin, "vesperia_protected_until");
            
            if (container.has(ownerKey, PersistentDataType.STRING)) {
                UUID ownerUUID = UUID.fromString(container.get(ownerKey, PersistentDataType.STRING));
                long protectedUntil = container.getOrDefault(protectedUntilKey, PersistentDataType.LONG, 0L);
                
                if (protectedUntil > System.currentTimeMillis()) {
                    // Звезда защищена
                    if (!player.getUniqueId().equals(ownerUUID)) {
                        // Игрок не владелец
                        String ownerName = plugin.getServer().getOfflinePlayer(ownerUUID).getName();
                        if (ownerName == null) ownerName = "Неизвестный";
                        
                        long secondsLeft = (protectedUntil - System.currentTimeMillis()) / 1000;
                        Map<String, String> placeholders = new HashMap<>();
                        placeholders.put("player", ownerName);
                        placeholders.put("time", String.valueOf(secondsLeft));
                        
                        plugin.getMessageManager().sendMessage(player, "drops.star_protected", placeholders);
                        event.setCancelled(true);
                        return;
                    }
                }
            }
        }

        // Отмена стандартного подбора
        event.setCancelled(true);

        // Если это предмет в инвентаре (ПКМ по предмету в руке), удаляем его полностью
        ItemStack itemInHand = player.getInventory().getItemInMainHand();
        if (itemInHand != null && starItemManager.isStarItem(itemInHand)) {
            // Создаем копию для анимации
            ItemStack itemCopy = itemInHand.clone();
            itemCopy.setAmount(1); // Только одна звезда для анимации
            
            // Удаляем весь предмет полностью (количество звезд хранится в NBT)
            player.getInventory().setItemInMainHand(null);
            
            // Запуск анимации вознесения
            ascensionAnimation.startAnimation(player, itemCopy);
        } else {
            // Если это дропнутый предмет, просто запускаем анимацию
            ascensionAnimation.startAnimation(player, item);
        }
    }
}

