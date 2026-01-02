package ru.vesperia.economy.commands.subcommands;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import ru.vesperia.economy.VesperiaEconomy;
import ru.vesperia.economy.commands.SubCommand;
import ru.vesperia.economy.cosmetics.gui.ShopGUI;

public class ShopSubCommand implements SubCommand {

    private final VesperiaEconomy plugin;
    private final ShopGUI shopGUI;

    public ShopSubCommand(VesperiaEconomy plugin) {
        this.plugin = plugin;
        this.shopGUI = new ShopGUI(plugin);
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("This command can only be used by players!");
            return;
        }

        Player player = (Player) sender;
        shopGUI.openMainMenu(player);
    }

    @Override
    public String getPermission() {
        return "vesperia.shop";
    }
}

