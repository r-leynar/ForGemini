package ru.vesperia.economy.cosmetics.shapes;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import java.util.ArrayList;
import java.util.List;

public class BodyHelixShape implements ShapeRenderer {
    
    @Override
    public List<Location> render(Player player, int frame) {
        List<Location> locations = new ArrayList<>();
        Location playerLoc = player.getLocation();
        
        // Спираль вокруг тела
        double radius = 0.6;
        int points = 16;
        double height = 1.8;
        double rotation = frame * 0.15;
        
        for (int i = 0; i < points; i++) {
            double angle = (i * 2 * Math.PI / points) + rotation;
            double y = (i / (double) points) * height;
            double x = Math.cos(angle) * radius;
            double z = Math.sin(angle) * radius;
            
            Location loc = playerLoc.clone();
            loc.add(x, y, z);
            locations.add(loc);
        }
        
        return locations;
    }
}

