package ru.vesperia.economy.cosmetics.shapes;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import java.util.List;

public interface ShapeRenderer {
    List<Location> render(Player player, int frame);
}

