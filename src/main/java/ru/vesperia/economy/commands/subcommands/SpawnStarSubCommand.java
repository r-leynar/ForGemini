package ru.vesperia.economy.commands.subcommands;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import ru.vesperia.economy.VesperiaEconomy;
import ru.vesperia.economy.commands.SubCommand;
import ru.vesperia.economy.commands.TabCompletable;
import ru.vesperia.economy.currency.StarItemManager;
import ru.vesperia.economy.messages.MessageManager;

import java.util.*;
import java.util.UUID;

public class SpawnStarSubCommand implements SubCommand, TabCompletable {

    private final VesperiaEconomy plugin;
    private final StarItemManager starItemManager;
    private final MessageManager messageManager;
    private final MiniMessage miniMessage;

    public SpawnStarSubCommand(VesperiaEconomy plugin) {
        this.plugin = plugin;
        this.starItemManager = new StarItemManager(plugin);
        this.messageManager = plugin.getMessageManager();
        this.miniMessage = MiniMessage.miniMessage();
    }

    @Override
    public String getPermission() {
        return "vesperia.admin";
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Эта команда доступна только игрокам!");
            return;
        }

        Player player = (Player) sender;

        // Проверка аргументов
        if (args.length < 2) {
            Map<String, String> placeholders = new HashMap<>();
            placeholders.put("usage", "/stars spawnstar <amount> [player]");
            messageManager.sendMessage(player, "errors.usage", placeholders);
            return;
        }

        // Парсинг количества
        int amount;
        try {
            amount = Integer.parseInt(args[1]);
            if (amount <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            Map<String, String> placeholders = new HashMap<>();
            placeholders.put("value", args[1]);
            messageManager.sendMessage(player, "errors.invalid_number", placeholders);
            return;
        }

        // Определение локации и владельца
        Location spawnLocation;
        UUID ownerUUID = null;

        if (args.length >= 3) {
            // Если указан игрок, спавним у него
            Player target = plugin.getServer().getPlayer(args[2]);
            if (target == null) {
                Map<String, String> placeholders = new HashMap<>();
                placeholders.put("player", args[2]);
                messageManager.sendMessage(player, "errors.player_not_found", placeholders);
                return;
            }
            spawnLocation = target.getLocation().add(0, 1, 0);
            ownerUUID = target.getUniqueId();
        } else {
            // Спавним перед игроком
            spawnLocation = player.getLocation().add(
                player.getLocation().getDirection().multiply(2)
            ).add(0, 1, 0);
            ownerUUID = player.getUniqueId();
        }

        // Создание звезды
        ItemStack starItem = starItemManager.createStarItem(amount);

        // Добавление NBT тегов для защиты (как при дропе с босса)
        ItemMeta meta = starItem.getItemMeta();
        if (meta != null) {
            PersistentDataContainer container = meta.getPersistentDataContainer();
            
            if (ownerUUID != null) {
                NamespacedKey ownerKey = new NamespacedKey(plugin, "vesperia_owner");
                NamespacedKey protectedUntilKey = new NamespacedKey(plugin, "vesperia_protected_until");
                
                container.set(ownerKey, PersistentDataType.STRING, ownerUUID.toString());
                
                // Защита на 30 секунд (как в конфиге)
                long protectionDuration = 30 * 1000L;
                long protectedUntil = System.currentTimeMillis() + protectionDuration;
                container.set(protectedUntilKey, PersistentDataType.LONG, protectedUntil);
            }
            
            starItem.setItemMeta(meta);
        }

        // Спавн предмета
        spawnLocation.getWorld().dropItem(spawnLocation, starItem);

        // Сообщение об успехе
        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("amount", String.valueOf(amount));
        if (args.length >= 3) {
            placeholders.put("player", args[2]);
            messageManager.sendMessage(player, "admin.star_spawned_for", placeholders);
        } else {
            messageManager.sendMessage(player, "admin.star_spawned", placeholders);
        }

        // Красивое сообщение в чат с градиентом
        Component broadcastMessage = miniMessage.deserialize(
            "<gradient:#9F00FF:#8000FF>✧ Звезда Vesperia (<gradient:#FFD700:#FFA500>" + amount + " ✯</gradient>) заспавнена! ✧</gradient>"
        );
        plugin.getServer().broadcast(broadcastMessage);
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, String[] args) {
        if (args.length == 2) {
            return Arrays.asList("1", "5", "10", "50", "100");
        }
        if (args.length == 3) {
            // Предложения имен игроков
            List<String> players = new ArrayList<>();
            for (Player p : plugin.getServer().getOnlinePlayers()) {
                if (p.getName().toLowerCase().startsWith(args[2].toLowerCase())) {
                    players.add(p.getName());
                }
            }
            return players;
        }
        return Collections.emptyList();
    }
}

