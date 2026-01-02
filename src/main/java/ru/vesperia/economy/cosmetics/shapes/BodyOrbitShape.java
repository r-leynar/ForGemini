package ru.vesperia.economy.cosmetics.shapes;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import java.util.ArrayList;
import java.util.List;

public class BodyOrbitShape implements ShapeRenderer {
    
    @Override
    public List<Location> render(Player player, int frame) {
        List<Location> locations = new ArrayList<>();
        Location playerLoc = player.getLocation();
        
        // Орбита вокруг головы
        double radius = 0.8;
        int points = 8;
        double rotation = frame * 0.1;
        double yOffset = 1.6;
        
        for (int i = 0; i < points; i++) {
            double angle = (i * 2 * Math.PI / points) + rotation;
            double x = Math.cos(angle) * radius;
            double z = Math.sin(angle) * radius;
            
            Location loc = playerLoc.clone();
            loc.add(x, yOffset, z);
            locations.add(loc);
        }
        
        return locations;
    }
}

