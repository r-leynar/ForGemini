package ru.vesperia.economy.drops.config;

public class MechanicsConfig {
    
    private final PhysicalItemConfig physicalItem;
    private final AscensionConfig ascension;

    public MechanicsConfig(PhysicalItemConfig physicalItem, AscensionConfig ascension) {
        this.physicalItem = physicalItem;
        this.ascension = ascension;
    }

    public PhysicalItemConfig getPhysicalItem() {
        return physicalItem;
    }

    public AscensionConfig getAscension() {
        return ascension;
    }

    public static class PhysicalItemConfig {
        private final boolean preventFire;
        private final boolean preventBlast;
        private final boolean preventDespawn;
        private final boolean glowing;

        public PhysicalItemConfig(boolean preventFire, boolean preventBlast, 
                                 boolean preventDespawn, boolean glowing) {
            this.preventFire = preventFire;
            this.preventBlast = preventBlast;
            this.preventDespawn = preventDespawn;
            this.glowing = glowing;
        }

        public boolean isPreventFire() {
            return preventFire;
        }

        public boolean isPreventBlast() {
            return preventBlast;
        }

        public boolean isPreventDespawn() {
            return preventDespawn;
        }

        public boolean isGlowing() {
            return glowing;
        }
    }
}

