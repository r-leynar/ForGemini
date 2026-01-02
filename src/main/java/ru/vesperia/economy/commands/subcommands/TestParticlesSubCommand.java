package ru.vesperia.economy.commands.subcommands;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import ru.vesperia.economy.VesperiaEconomy;
import ru.vesperia.economy.commands.SubCommand;
import ru.vesperia.economy.cosmetics.ActiveEffectsManager;
import ru.vesperia.economy.cosmetics.config.Category;

import java.util.Map;

public class TestParticlesSubCommand implements SubCommand {

    private final VesperiaEconomy plugin;

    public TestParticlesSubCommand(VesperiaEconomy plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("This command can only be used by players!");
            return;
        }

        Player player = (Player) sender;
        
        // Показываем активные эффекты
        Map<Category, String> activeEffects = plugin.getActiveEffectsManager().getActiveEffects(player);
        
        if (activeEffects.isEmpty()) {
            player.sendMessage("§cУ вас нет активных эффектов!");
            player.sendMessage("§eИспользуйте /stars shop чтобы купить косметику");
            return;
        }
        
        player.sendMessage("§aАктивные эффекты:");
        for (Map.Entry<Category, String> entry : activeEffects.entrySet()) {
            player.sendMessage("§7- " + entry.getKey() + ": §f" + entry.getValue());
        }
        
        // Проверяем каждую категорию
        for (Category category : Category.values()) {
            String cosmeticId = plugin.getActiveEffectsManager().getActiveCosmeticId(player.getUniqueId(), category);
            if (cosmeticId != null) {
                ActiveEffectsManager.ActiveCosmeticInfo info = 
                    plugin.getActiveEffectsManager().getActiveCosmeticInfo(player.getUniqueId(), category);
                if (info != null) {
                    long timeLeft = (info.getExpiresAt() - System.currentTimeMillis()) / 1000 / 60;
                    player.sendMessage("§e" + category + " активен: §f" + cosmeticId + " §7(осталось: " + timeLeft + " мин)");
                }
            }
        }
    }

    @Override
    public String getPermission() {
        return "vesperia.admin";
    }
}

