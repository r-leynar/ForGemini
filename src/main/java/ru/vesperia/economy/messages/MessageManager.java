package ru.vesperia.economy.messages;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import ru.vesperia.economy.VesperiaEconomy;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class MessageManager {

    private final VesperiaEconomy plugin;
    private final MiniMessage miniMessage;
    private FileConfiguration messagesConfig;
    private final Map<String, Component> messageCache;

    public MessageManager(VesperiaEconomy plugin) {
        this.plugin = plugin;
        this.miniMessage = MiniMessage.miniMessage();
        this.messageCache = new HashMap<>();
    }

    public void loadMessages() {
        File messagesFile = new File(plugin.getDataFolder(), "messages.yml");
        
        if (!messagesFile.exists()) {
            plugin.saveResource("messages.yml", false);
        }

        messagesConfig = YamlConfiguration.loadConfiguration(messagesFile);
        
        // Попытка загрузить языковой файл
        String language = plugin.getConfigManager().getLanguage();
        File languageFile = new File(plugin.getDataFolder(), "messages_" + language + ".yml");
        
        if (languageFile.exists()) {
            FileConfiguration languageConfig = YamlConfiguration.loadConfiguration(languageFile);
            messagesConfig.setDefaults(languageConfig);
            messagesConfig.options().copyDefaults(true);
        }

        messageCache.clear();
        plugin.getLogger().info("Messages loaded successfully!");
    }

    public String getMessage(String path) {
        return getMessage(path, new HashMap<>());
    }

    public String getMessage(String path, Map<String, String> placeholders) {
        String message = messagesConfig.getString(path, "");
        
        if (message.isEmpty()) {
            plugin.getLogger().warning("Message not found: " + path);
            return "<red>Message not found: " + path;
        }

        // Замена специального плейсхолдера <prefix> на реальный префикс
        String prefix = getPrefix();
        message = message.replace("<prefix>", prefix);

        // Замена обычных плейсхолдеров {key}
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            message = message.replace("{" + entry.getKey() + "}", entry.getValue());
        }

        return message;
    }

    public Component getComponent(String path) {
        return getComponent(path, new HashMap<>());
    }

    public Component getComponent(String path, Map<String, String> placeholders) {
        String cacheKey = path + placeholders.toString();
        
        if (messageCache.containsKey(cacheKey)) {
            return messageCache.get(cacheKey);
        }

        String message = getMessage(path, placeholders);
        Component component = miniMessage.deserialize(message);
        
        messageCache.put(cacheKey, component);
        return component;
    }

    public void sendMessage(Player player, String path) {
        sendMessage(player, path, new HashMap<>());
    }

    public void sendMessage(Player player, String path, Map<String, String> placeholders) {
        Component message = getComponent(path, placeholders);
        player.sendMessage(message);
    }

    public void sendMessage(CommandSender sender, String path) {
        sendMessage(sender, path, new HashMap<>());
    }

    public void sendMessage(CommandSender sender, String path, Map<String, String> placeholders) {
        Component message = getComponent(path, placeholders);
        // Для консоли используем обычный текст без MiniMessage тегов
        if (!(sender instanceof Player)) {
            String plainMessage = getMessage(path, placeholders);
            // Убираем MiniMessage теги для консоли
            plainMessage = plainMessage.replaceAll("<[^>]+>", "");
            sender.sendMessage(plainMessage);
        } else {
            ((Player) sender).sendMessage(message);
        }
    }

    public void sendActionBar(Player player, String path, Map<String, String> placeholders) {
        Component message = getComponent(path, placeholders);
        player.sendActionBar(message);
    }

    public String getPrefix() {
        return messagesConfig.getString("prefix", "<gradient:#9F00FF:#8000FF>[VesperiaStars]</gradient>");
    }
}

