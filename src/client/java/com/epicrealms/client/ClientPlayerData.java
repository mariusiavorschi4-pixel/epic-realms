package com.epicrealms.client;

import com.epicrealms.rpg.RPGClass;
import com.epicrealms.rpg.Skill;

import java.util.HashSet;
import java.util.Set;

public class ClientPlayerData {

    public static RPGClass rpgClass = null;
    public static int level = 1;
    public static int xp = 0;
    public static int xpToNext = 100;
    public static int mana = 0;
    public static int maxMana = 100;
    public static int skillPoints = 0;
    public static final Set<Skill> unlockedSkills = new HashSet<>();

    public static void update(String className, int level, int xp, int xpToNext,
                               int mana, int maxMana, int skillPoints, String skillsStr) {
        ClientPlayerData.rpgClass = className.isEmpty() ? null : RPGClass.fromName(className);
        ClientPlayerData.level = level;
        ClientPlayerData.xp = xp;
        ClientPlayerData.xpToNext = xpToNext;
        ClientPlayerData.mana = mana;
        ClientPlayerData.maxMana = maxMana;
        ClientPlayerData.skillPoints = skillPoints;
        ClientPlayerData.unlockedSkills.clear();
        if (!skillsStr.isEmpty()) {
            for (String s : skillsStr.split(",")) {
                Skill skill = Skill.fromName(s.trim());
                if (skill != null) ClientPlayerData.unlockedSkills.add(skill);
            }
        }
    }

    public static float getManaPercent() {
        return maxMana > 0 ? (float) mana / maxMana : 0f;
    }

    public static float getXpPercent() {
        return xpToNext > 0 ? (float) xp / xpToNext : 0f;
    }
}