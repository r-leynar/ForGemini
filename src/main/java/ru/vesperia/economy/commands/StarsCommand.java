package ru.vesperia.economy.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import ru.vesperia.economy.VesperiaEconomy;
import ru.vesperia.economy.commands.subcommands.*;

import java.util.*;

public class StarsCommand implements CommandExecutor, TabCompleter {

    private final VesperiaEconomy plugin;
    private final Map<String, SubCommand> subCommands;

    public StarsCommand(VesperiaEconomy plugin) {
        this.plugin = plugin;
        this.subCommands = new HashMap<>();
        
        // Регистрация подкоманд для игроков
        subCommands.put("balance", new BalanceSubCommand(plugin));
        subCommands.put("shop", new ShopSubCommand(plugin));
        subCommands.put("withdraw", new WithdrawSubCommand(plugin));
        subCommands.put("deposit", new DepositSubCommand(plugin));
        subCommands.put("toggle", new ToggleSubCommand(plugin));
        
        // Регистрация подкоманд для админов
        subCommands.put("give", new GiveSubCommand(plugin));
        subCommands.put("take", new TakeSubCommand(plugin));
        subCommands.put("set", new SetSubCommand(plugin));
        subCommands.put("reload", new ReloadSubCommand(plugin));
        subCommands.put("giveitem", new GiveItemSubCommand(plugin));
        subCommands.put("unlock", new UnlockSubCommand(plugin));
        subCommands.put("spawnstar", new SpawnStarSubCommand(plugin));
        subCommands.put("cleardb", new ClearDBSubCommand(plugin));
        subCommands.put("clearplayer", new ClearPlayerSubCommand(plugin));
        subCommands.put("testparticles", new TestParticlesSubCommand(plugin));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            // Если команда без аргументов, показываем баланс (для игроков)
            if (sender instanceof Player) {
                subCommands.get("balance").execute(sender, args);
            } else {
                sender.sendMessage("Usage: /stars <subcommand>");
            }
            return true;
        }

        String subCommandName = args[0].toLowerCase();
        SubCommand subCommand = subCommands.get(subCommandName);

        if (subCommand == null) {
            sender.sendMessage("Unknown subcommand: " + subCommandName);
            return true;
        }

        if (!sender.hasPermission(subCommand.getPermission())) {
            plugin.getMessageManager().sendMessage((Player) sender, "errors.no_permission", new HashMap<>());
            return true;
        }

        subCommand.execute(sender, args);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            List<String> completions = new ArrayList<>();
            for (String subCommand : subCommands.keySet()) {
                if (sender.hasPermission(subCommands.get(subCommand).getPermission())) {
                    if (subCommand.startsWith(args[0].toLowerCase())) {
                        completions.add(subCommand);
                    }
                }
            }
            return completions;
        }

        if (args.length > 1) {
            SubCommand subCommand = subCommands.get(args[0].toLowerCase());
            if (subCommand != null && subCommand instanceof TabCompletable) {
                return ((TabCompletable) subCommand).onTabComplete(sender, args);
            }
        }

        return Collections.emptyList();
    }
}

