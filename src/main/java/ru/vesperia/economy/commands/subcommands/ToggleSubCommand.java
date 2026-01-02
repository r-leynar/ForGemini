package ru.vesperia.economy.commands.subcommands;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import ru.vesperia.economy.VesperiaEconomy;
import ru.vesperia.economy.commands.SubCommand;

import java.util.HashMap;
import java.util.Map;

public class ToggleSubCommand implements SubCommand {

    private final VesperiaEconomy plugin;

    public ToggleSubCommand(VesperiaEconomy plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("This command can only be used by players!");
            return;
        }

        Player player = (Player) sender;
        
        // Получаем текущее значение настройки
        boolean currentValue = plugin.getCosmeticsDAO().getPlayerSetting(player.getUniqueId(), false);
        boolean newValue = !currentValue;
        
        // Сохраняем новое значение
        plugin.getCosmeticsDAO().savePlayerSetting(player.getUniqueId(), newValue);
        
        // Отправляем сообщение
        Map<String, String> placeholders = new HashMap<>();
        if (newValue) {
            plugin.getMessageManager().sendMessage(player, "commands.toggle.enabled", placeholders);
        } else {
            plugin.getMessageManager().sendMessage(player, "commands.toggle.disabled", placeholders);
        }
    }

    @Override
    public String getPermission() {
        return "vesperia.use";
    }
}

