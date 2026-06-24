package com.epicrealms.rpg;

public enum RPGClass {
    WIZARD("Wizard", "Master of arcane arts. High mana and powerful spells at the cost of low health.",
            0xFF5555, 16, 0.07, 2.0, 120),
    KNIGHT("Knight", "Armored warrior with high health and powerful melee strikes, but slow movement.",
            0xAAAAAA, 30, -0.03, 5.0, 60),
    ARCHER("Archer", "Swift ranger skilled with bows. Balanced stats with enhanced projectile abilities.",
            0x55FF55, 20, 0.04, 3.5, 80),
    ROGUE("Rogue", "Stealthy assassin. High speed and burst damage using daggers and poisons.",
            0xFF55FF, 18, 0.05, 4.0, 70),
    PALADIN("Paladin", "Holy warrior combining melee power with healing magic and divine protection.",
            0xFFFF55, 24, 0.0, 4.0, 90);

    private final String displayName;
    private final String description;
    private final int color;
    private final double maxHealth;
    private final double speedBonus;
    private final double attackDamage;
    private final int maxMana;

    RPGClass(String displayName, String description, int color,
             double maxHealth, double speedBonus, double attackDamage, int maxMana) {
        this.displayName = displayName;
        this.description = description;
        this.color = color;
        this.maxHealth = maxHealth;
        this.speedBonus = speedBonus;
        this.attackDamage = attackDamage;
        this.maxMana = maxMana;
    }

    public String getDisplayName() { return displayName; }
    public String getDescription() { return description; }
    public int getColor() { return color; }
    public double getMaxHealth() { return maxHealth; }
    public double getSpeedBonus() { return speedBonus; }
    public double getAttackDamage() { return attackDamage; }
    public int getMaxMana() { return maxMana; }

    public static RPGClass fromName(String name) {
        for (RPGClass c : values()) {
            if (c.name().equalsIgnoreCase(name) || c.displayName.equalsIgnoreCase(name)) {
                return c;
            }
        }
        return null;
    }
}