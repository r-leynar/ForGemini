package ru.vesperia.economy.commands.subcommands;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import ru.vesperia.economy.VesperiaEconomy;
import ru.vesperia.economy.commands.SubCommand;
import ru.vesperia.economy.currency.StarItemManager;

import java.util.HashMap;
import java.util.Map;

public class DepositSubCommand implements SubCommand {

    private final VesperiaEconomy plugin;

    public DepositSubCommand(VesperiaEconomy plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("This command can only be used by players!");
            return;
        }

        Player player = (Player) sender;
        ItemStack itemInHand = player.getInventory().getItemInMainHand();

        StarItemManager starItemManager = new StarItemManager(plugin);
        if (!starItemManager.isStarItem(itemInHand)) {
            plugin.getMessageManager().sendMessage(player, "commands.deposit.invalid_item", new HashMap<>());
            return;
        }

        int amount = starItemManager.getStarAmount(itemInHand);
        if (starItemManager.depositStar(player, itemInHand)) {
            Map<String, String> placeholders = new HashMap<>();
            placeholders.put("amount", String.valueOf(amount));
            plugin.getMessageManager().sendMessage(player, "commands.deposit.success", placeholders);
        }
    }

    @Override
    public String getPermission() {
        return "vesperia.use";
    }
}

