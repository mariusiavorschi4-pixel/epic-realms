package com.epicrealms.component;

import com.epicrealms.rpg.RPGClass;
import com.epicrealms.rpg.Skill;
import org.ladysnake.cca.api.v3.component.ComponentV3;

import java.util.Set;

public interface PlayerRPGComponent extends ComponentV3 {

    boolean hasChosen();
    RPGClass getRPGClass();
    void setRPGClass(RPGClass rpgClass);

    int getLevel();
    int getXp();
    int getXpToNextLevel();
    void addXp(int amount);
    void setLevel(int level);

    int getMana();
    void setMana(int mana);
    int getMaxMana();
    void setMaxMana(int max);

    int getSkillPoints();
    void addSkillPoints(int amount);

    boolean hasSkill(Skill skill);
    boolean unlockSkill(Skill skill);
    Set<Skill> getUnlockedSkills();

    long getSkillCooldown(Skill skill);
    void setSkillCooldown(Skill skill, long expiresAt);
    boolean isSkillOnCooldown(Skill skill);

    boolean isUnbreakableAvailable();
    void setUnbreakableAvailable(boolean available);

    boolean isResurrectionAvailable();
    void setResurrectionAvailable(boolean available);

    boolean isSacredGroundActive();
    void setSacredGroundActive(boolean active);
    long getSacredGroundExpiry();
    void setSacredGroundExpiry(long expiry);
}