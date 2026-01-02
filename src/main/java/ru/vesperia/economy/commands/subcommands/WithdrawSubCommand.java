package ru.vesperia.economy.commands.subcommands;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import ru.vesperia.economy.VesperiaEconomy;
import ru.vesperia.economy.commands.SubCommand;
import ru.vesperia.economy.currency.StarItemManager;

import java.util.HashMap;
import java.util.Map;

public class WithdrawSubCommand implements SubCommand {

    private final VesperiaEconomy plugin;

    public WithdrawSubCommand(VesperiaEconomy plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("This command can only be used by players!");
            return;
        }

        Player player = (Player) sender;

        if (args.length < 2) {
            plugin.getMessageManager().sendMessage(player, "errors.invalid_amount", new HashMap<>());
            return;
        }

        try {
            int amount = Integer.parseInt(args[1]);
            if (amount <= 0) {
                plugin.getMessageManager().sendMessage(player, "errors.invalid_amount", new HashMap<>());
                return;
            }

            StarItemManager starItemManager = new StarItemManager(plugin);
            var item = starItemManager.withdrawStar(player, amount);

            if (item == null) {
                if (!plugin.getCurrencyManager().hasBalance(player, amount)) {
                    plugin.getMessageManager().sendMessage(player, "commands.withdraw.insufficient_balance", new HashMap<>());
                } else {
                    plugin.getMessageManager().sendMessage(player, "commands.withdraw.no_space", new HashMap<>());
                }
                return;
            }

            player.getInventory().addItem(item);
            Map<String, String> placeholders = new HashMap<>();
            placeholders.put("amount", String.valueOf(amount));
            plugin.getMessageManager().sendMessage(player, "commands.withdraw.success", placeholders);
        } catch (NumberFormatException e) {
            plugin.getMessageManager().sendMessage(player, "errors.invalid_amount", new HashMap<>());
        }
    }

    @Override
    public String getPermission() {
        return "vesperia.withdraw";
    }
}

