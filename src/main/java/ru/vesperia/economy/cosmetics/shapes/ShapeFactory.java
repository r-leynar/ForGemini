package ru.vesperia.economy.cosmetics.shapes;

import ru.vesperia.economy.cosmetics.config.Category;

public class ShapeFactory {
    
    public static ShapeRenderer createShape(String shapeName, Category category) {
        if (shapeName == null) {
            return createDefaultShape(category);
        }
        
        switch (shapeName.toUpperCase()) {
            case "WINGS_STATIC":
                return new WingsStaticShape();
            case "WINGS_ANIMATED":
                return new WingsAnimatedShape();
            case "LEGS_RING":
                return new LegsRingShape();
            case "LEGS_PENTAGRAM":
                return new LegsPentagramShape();
            case "BODY_HELIX":
                return new BodyHelixShape();
            case "BODY_ORBIT":
                return new BodyOrbitShape();
            case "TRAIL":
                return new TrailShape();
            default:
                return createDefaultShape(category);
        }
    }
    
    private static ShapeRenderer createDefaultShape(Category category) {
        switch (category) {
            case WINGS:
                return new WingsStaticShape();
            case LEGS:
                return new LegsRingShape();
            case BODY:
                return new BodyHelixShape();
            case TRAIL:
                return new TrailShape();
            default:
                return new WingsStaticShape();
        }
    }
}

