package ru.vesperia.economy.commands.subcommands;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import ru.vesperia.economy.VesperiaEconomy;
import ru.vesperia.economy.commands.SubCommand;

import java.util.HashMap;
import java.util.Map;

public class BalanceSubCommand implements SubCommand {

    private final VesperiaEconomy plugin;

    public BalanceSubCommand(VesperiaEconomy plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("This command can only be used by players!");
            return;
        }

        Player player = (Player) sender;
        long balance = plugin.getCurrencyManager().getBalance(player);
        
        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("balance", String.valueOf(balance));
        
        plugin.getMessageManager().sendMessage(player, "commands.balance.message", placeholders);
    }

    @Override
    public String getPermission() {
        return "vesperia.use";
    }
}

