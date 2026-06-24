package com.epicrealms.village;

public enum BuildingType {
    HOUSE("House", "Increases max villager count by 3.", 20, 0, 0, 0),
    BARRACKS("Barracks", "Trains guard villagers that protect the village.", 0, 30, 0, 0),
    MARKET("Market", "Unlocks trade routes and trader villagers.", 0, 0, 10, 0),
    FARM("Farm", "Produces food and enables farmer villagers.", 15, 0, 0, 0),
    WALL_SEGMENT("Wall Segment", "Adds defensive wall blocks around the village.", 0, 5, 0, 8);

    private final String displayName;
    private final String description;
    private final int woodCost;
    private final int ironCost;
    private final int emeraldCost;
    private final int stoneCost;

    BuildingType(String displayName, String description,
                 int woodCost, int ironCost, int emeraldCost, int stoneCost) {
        this.displayName = displayName;
        this.description = description;
        this.woodCost = woodCost;
        this.ironCost = ironCost;
        this.emeraldCost = emeraldCost;
        this.stoneCost = stoneCost;
    }

    public String getDisplayName() { return displayName; }
    public String getDescription() { return description; }
    public int getWoodCost() { return woodCost; }
    public int getIronCost() { return ironCost; }
    public int getEmeraldCost() { return emeraldCost; }
    public int getStoneCost() { return stoneCost; }

    public String getCostString() {
        StringBuilder sb = new StringBuilder();
        if (woodCost > 0)    sb.append(woodCost).append(" Wood ");
        if (ironCost > 0)    sb.append(ironCost).append(" Iron ");
        if (emeraldCost > 0) sb.append(emeraldCost).append(" Emerald ");
        if (stoneCost > 0)   sb.append(stoneCost).append(" Stone ");
        return sb.toString().trim();
    }

    public static BuildingType fromName(String name) {
        for (BuildingType b : values()) {
            if (b.name().equalsIgnoreCase(name) || b.displayName.equalsIgnoreCase(name)) return b;
        }
        return null;
    }
}