package ru.vesperia.economy.drops;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;
import ru.vesperia.economy.VesperiaEconomy;
import ru.vesperia.economy.currency.CurrencyManager;
import ru.vesperia.economy.drops.config.AscensionConfig;
import ru.vesperia.economy.messages.MessageManager;

import java.util.HashMap;
import java.util.Map;

public class AscensionAnimation {

    private final VesperiaEconomy plugin;
    private final AscensionConfig config;

    public AscensionAnimation(VesperiaEconomy plugin) {
        this.plugin = plugin;
        this.config = plugin.getDropsConfig().getMechanicsConfig().getAscension();
    }

    public void startAnimation(Player player, ItemStack itemStack) {
        if (!config.isEnabled()) {
            // Если анимация отключена, просто зачисляем баланс
            int amount = getStarAmount(itemStack);
            plugin.getCurrencyManager().addBalance(player, amount);
            return;
        }

        // Создаем физический предмет для анимации
        Location playerLoc = player.getLocation();
        Location itemLoc = playerLoc.clone().add(0, config.getLiftHeight(), 0);
        
        Item item = player.getWorld().dropItem(itemLoc, itemStack);
        item.setPickupDelay(Integer.MAX_VALUE);
        item.setInvulnerable(true);

        int amount = getStarAmount(itemStack);
        int durationTicks = config.getDurationTicks();

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (!player.isOnline() || item.isDead()) {
                    item.remove();
                    cancel();
                    return;
                }

                Location currentLoc = player.getLocation();
                Location targetLoc = currentLoc.clone().add(0, config.getLiftHeight(), 0);

                // Телепорт над головой игрока
                item.teleport(targetLoc);

                // Вращение
                float yaw = item.getLocation().getYaw() + config.getSpinSpeed();
                item.setRotation(yaw, item.getLocation().getPitch());

                // Звук зарядки (нарастающий писк)
                float pitch = 0.5f + (ticks / (float) durationTicks) * 1.5f;
                player.getWorld().playSound(targetLoc, config.getSoundCharge(), 0.5f, pitch);

                ticks++;

                if (ticks >= durationTicks) {
                    // Финал анимации
                    // Партикл взрыва
                    player.getWorld().spawnParticle(config.getParticleFinish(), targetLoc, 1);

                    // Звук финала
                    player.getWorld().playSound(targetLoc, config.getSoundFinish(), 1.0f, 1.0f);

                    // Зачисление баланса
                    CurrencyManager currencyManager = plugin.getCurrencyManager();
                    currencyManager.addBalance(player, amount);

                    // Action Bar сообщение
                    long newBalance = currencyManager.getBalance(player);
                    Map<String, String> placeholders = new HashMap<>();
                    placeholders.put("amount", String.valueOf(amount));
                    placeholders.put("balance", String.valueOf(newBalance));

                    MessageManager messageManager = plugin.getMessageManager();
                    messageManager.sendActionBar(player, "drops.star_collected", placeholders);

                    // Удаление предмета
                    item.remove();
                    cancel();
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    private int getStarAmount(ItemStack itemStack) {
        if (itemStack == null || !itemStack.hasItemMeta()) {
            return 1;
        }

        PersistentDataContainer container = itemStack.getItemMeta().getPersistentDataContainer();
        org.bukkit.NamespacedKey amountKey = new org.bukkit.NamespacedKey(plugin, "vesperia_amount");
        return container.getOrDefault(amountKey, PersistentDataType.INTEGER, 1);
    }
}

