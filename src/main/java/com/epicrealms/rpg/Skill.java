package com.epicrealms.rpg;

public enum Skill {
    // Wizard skills
    ARCANE_BOLT(RPGClass.WIZARD, 1, 1,
            "Arcane Bolt", "Right-click your staff to fire a magical bolt of energy."),
    MANA_SHIELD(RPGClass.WIZARD, 5, 1,
            "Mana Shield", "Passively consume mana to absorb incoming damage."),
    BLINK(RPGClass.WIZARD, 10, 2,
            "Blink", "Sneak + right-click your staff to teleport 8 blocks forward."),
    ARCANE_STORM(RPGClass.WIZARD, 20, 2,
            "Arcane Storm", "Right-click your staff to unleash a volley of 3 arcane bolts."),

    // Knight skills
    SHIELD_WALL(RPGClass.KNIGHT, 1, 1,
            "Shield Wall", "Passively grants Resistance I while holding a sword."),
    BATTLE_CRY(RPGClass.KNIGHT, 5, 1,
            "Battle Cry", "Right-click your sword to rally, granting Strength and Speed for 10 seconds."),
    CHARGE(RPGClass.KNIGHT, 10, 2,
            "Charge", "Sneak + right-click your sword to launch yourself forward with great force."),
    UNBREAKABLE(RPGClass.KNIGHT, 20, 2,
            "Unbreakable", "Once per life, survive a fatal blow at 1 heart."),

    // Archer skills
    EAGLE_EYE(RPGClass.ARCHER, 1, 1,
            "Eagle Eye", "Passively increases arrow velocity and accuracy."),
    EXPLOSIVE_SHOT(RPGClass.ARCHER, 5, 1,
            "Explosive Shot", "Right-click your bow to fire an explosive bolt dealing AOE damage."),
    SHADOW_STEP(RPGClass.ARCHER, 10, 2,
            "Shadow Step", "Sneak + right-click your bow to dash backward 4 blocks."),
    RAIN_OF_ARROWS(RPGClass.ARCHER, 20, 2,
            "Rain of Arrows", "Right-click your bow to fire 5 arrows in a spread."),

    // Rogue skills
    BACKSTAB(RPGClass.ROGUE, 1, 1,
            "Backstab", "Passively deal 75% extra damage when attacking enemies from behind."),
    SHADOW_CLOAK(RPGClass.ROGUE, 5, 1,
            "Shadow Cloak", "Right-click your dagger to become invisible for 5 seconds."),
    POISON_BLADE(RPGClass.ROGUE, 10, 2,
            "Poison Blade", "Passively apply Poison II to enemies you attack."),
    DEATH_MARK(RPGClass.ROGUE, 20, 2,
            "Death Mark", "Enemies below 20% health are instantly executed by your attacks."),

    // Paladin skills
    HOLY_STRIKE(RPGClass.PALADIN, 1, 1,
            "Holy Strike", "Right-click your mace to smite the target with divine lightning."),
    DIVINE_BLESSING(RPGClass.PALADIN, 5, 1,
            "Divine Blessing", "Passively grants Regeneration I every 30 seconds."),
    SACRED_GROUND(RPGClass.PALADIN, 10, 2,
            "Sacred Ground", "Sneak + right-click your mace to create a healing aura for 15 seconds."),
    RESURRECTION(RPGClass.PALADIN, 20, 2,
            "Resurrection", "Once per life, rise from fatal damage with 10 hearts.");

    private final RPGClass requiredClass;
    private final int requiredLevel;
    private final int tier;
    private final String displayName;
    private final String description;

    Skill(RPGClass requiredClass, int requiredLevel, int tier,
          String displayName, String description) {
        this.requiredClass = requiredClass;
        this.requiredLevel = requiredLevel;
        this.tier = tier;
        this.displayName = displayName;
        this.description = description;
    }

    public RPGClass getRequiredClass() { return requiredClass; }
    public int getRequiredLevel() { return requiredLevel; }
    public int getTier() { return tier; }
    public String getDisplayName() { return displayName; }
    public String getDescription() { return description; }

    public static Skill fromName(String name) {
        for (Skill s : values()) {
            if (s.name().equalsIgnoreCase(name) || s.displayName.equalsIgnoreCase(name)) {
                return s;
            }
        }
        return null;
    }
}