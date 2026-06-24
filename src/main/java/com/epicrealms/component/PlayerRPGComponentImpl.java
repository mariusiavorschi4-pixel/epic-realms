package com.epicrealms.component;

import com.epicrealms.EpicRealms;
import com.epicrealms.rpg.RPGClass;
import com.epicrealms.rpg.Skill;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.util.Identifier;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;
import org.ladysnake.cca.api.v3.component.tick.ServerTickingComponent;

import java.util.*;

public class PlayerRPGComponentImpl implements PlayerRPGComponent, ServerTickingComponent, AutoSyncedComponent {

    private static final Identifier HEALTH_MODIFIER = Identifier.of(EpicRealms.MOD_ID, "class_health");
    private static final Identifier SPEED_MODIFIER  = Identifier.of(EpicRealms.MOD_ID, "class_speed");
    private static final Identifier ATTACK_MODIFIER = Identifier.of(EpicRealms.MOD_ID, "class_attack");

    private final PlayerEntity player;

    private RPGClass rpgClass = null;
    private int level = 1;
    private int xp = 0;
    private int mana = 0;
    private int maxMana = 100;
    private int skillPoints = 0;

    private final Set<Skill> unlockedSkills = new HashSet<>();
    private final Map<Skill, Long> skillCooldowns = new HashMap<>();

    private boolean unbreakableAvailable = true;
    private boolean resurrectionAvailable = true;
    private boolean sacredGroundActive = false;
    private long sacredGroundExpiry = 0;

    private int regenTicker = 0;
    private int divineBlessingTicker = 0;

    public PlayerRPGComponentImpl(PlayerEntity player) {
        this.player = player;
    }

    @Override
    public boolean hasChosen() { return rpgClass != null; }

    @Override
    public RPGClass getRPGClass() { return rpgClass; }

    @Override
    public void setRPGClass(RPGClass rpgClass) {
        removeAttributeModifiers();
        this.rpgClass = rpgClass;
        if (rpgClass != null) {
            this.maxMana = rpgClass.getMaxMana();
            this.mana = maxMana;
            applyAttributeModifiers();
            player.setHealth(player.getMaxHealth());
        }
        ModComponents.PLAYER_RPG.sync(player);
    }

    private void applyAttributeModifiers() {
        if (rpgClass == null) return;
        var healthInstance = player.getAttributeInstance(EntityAttributes.MAX_HEALTH);
        if (healthInstance != null) {
            double bonus = rpgClass.getMaxHealth() - 20.0;
            if (bonus != 0) {
                healthInstance.addPersistentModifier(new EntityAttributeModifier(
                        HEALTH_MODIFIER, bonus, EntityAttributeModifier.Operation.ADD_VALUE));
            }
        }
        var speedInstance = player.getAttributeInstance(EntityAttributes.MOVEMENT_SPEED);
        if (speedInstance != null && rpgClass.getSpeedBonus() != 0) {
            speedInstance.addPersistentModifier(new EntityAttributeModifier(
                    SPEED_MODIFIER, rpgClass.getSpeedBonus(), EntityAttributeModifier.Operation.ADD_VALUE));
        }
        var attackInstance = player.getAttributeInstance(EntityAttributes.ATTACK_DAMAGE);
        if (attackInstance != null) {
            double attackBonus = rpgClass.getAttackDamage() - 1.0;
            if (attackBonus != 0) {
                attackInstance.addPersistentModifier(new EntityAttributeModifier(
                        ATTACK_MODIFIER, attackBonus, EntityAttributeModifier.Operation.ADD_VALUE));
            }
        }
    }

    private void removeAttributeModifiers() {
        var healthInstance = player.getAttributeInstance(EntityAttributes.MAX_HEALTH);
        if (healthInstance != null) healthInstance.removeModifier(HEALTH_MODIFIER);
        var speedInstance = player.getAttributeInstance(EntityAttributes.MOVEMENT_SPEED);
        if (speedInstance != null) speedInstance.removeModifier(SPEED_MODIFIER);
        var attackInstance = player.getAttributeInstance(EntityAttributes.ATTACK_DAMAGE);
        if (attackInstance != null) attackInstance.removeModifier(ATTACK_MODIFIER);
    }

    @Override
    public int getLevel() { return level; }

    @Override
    public int getXp() { return xp; }

    @Override
    public int getXpToNextLevel() { return 100 + (level - 1) * 50; }

    @Override
    public void addXp(int amount) {
        xp += amount;
        while (xp >= getXpToNextLevel()) {
            xp -= getXpToNextLevel();
            level++;
            skillPoints++;
            applyAttributeModifiers();
        }
        ModComponents.PLAYER_RPG.sync(player);
    }

    @Override
    public void setLevel(int level) {
        this.level = Math.max(1, level);
        ModComponents.PLAYER_RPG.sync(player);
    }

    @Override
    public int getMana() { return mana; }

    @Override
    public void setMana(int mana) {
        this.mana = Math.max(0, Math.min(mana, maxMana));
        ModComponents.PLAYER_RPG.sync(player);
    }

    @Override
    public int getMaxMana() { return maxMana; }

    @Override
    public void setMaxMana(int max) {
        this.maxMana = max;
        this.mana = Math.min(mana, maxMana);
    }

    @Override
    public int getSkillPoints() { return skillPoints; }

    @Override
    public void addSkillPoints(int amount) {
        skillPoints = Math.max(0, skillPoints + amount);
    }

    @Override
    public boolean hasSkill(Skill skill) { return unlockedSkills.contains(skill); }

    @Override
    public boolean unlockSkill(Skill skill) {
        if (rpgClass == null || skill.getRequiredClass() != rpgClass) return false;
        if (level < skill.getRequiredLevel()) return false;
        if (skillPoints <= 0) return false;
        if (unlockedSkills.contains(skill)) return false;
        if (skill.getTier() == 2) {
            boolean hasTier1 = unlockedSkills.stream()
                    .anyMatch(s -> s.getRequiredClass() == rpgClass && s.getTier() == 1);
            if (!hasTier1) return false;
        }
        unlockedSkills.add(skill);
        skillPoints--;
        ModComponents.PLAYER_RPG.sync(player);
        return true;
    }

    @Override
    public Set<Skill> getUnlockedSkills() { return Collections.unmodifiableSet(unlockedSkills); }

    @Override
    public long getSkillCooldown(Skill skill) { return skillCooldowns.getOrDefault(skill, 0L); }

    @Override
    public void setSkillCooldown(Skill skill, long expiresAt) { skillCooldowns.put(skill, expiresAt); }

    @Override
    public boolean isSkillOnCooldown(Skill skill) {
        return System.currentTimeMillis() < skillCooldowns.getOrDefault(skill, 0L);
    }

    @Override
    public boolean isUnbreakableAvailable() { return unbreakableAvailable; }

    @Override
    public void setUnbreakableAvailable(boolean available) { this.unbreakableAvailable = available; }

    @Override
    public boolean isResurrectionAvailable() { return resurrectionAvailable; }

    @Override
    public void setResurrectionAvailable(boolean available) { this.resurrectionAvailable = available; }

    @Override
    public boolean isSacredGroundActive() { return sacredGroundActive; }

    @Override
    public void setSacredGroundActive(boolean active) { this.sacredGroundActive = active; }

    @Override
    public long getSacredGroundExpiry() { return sacredGroundExpiry; }

    @Override
    public void setSacredGroundExpiry(long expiry) { this.sacredGroundExpiry = expiry; }

    @Override
    public void serverTick() {
        if (rpgClass == null) return;

        // Mana regeneration – 1 mana per second
        regenTicker++;
        if (regenTicker >= 20 && mana < maxMana) {
            mana = Math.min(mana + 1, maxMana);
            regenTicker = 0;
            ModComponents.PLAYER_RPG.sync(player);
        }

        // Divine Blessing (Paladin) – Regeneration every 30 seconds
        if (hasSkill(Skill.DIVINE_BLESSING)) {
            divineBlessingTicker++;
            if (divineBlessingTicker >= 600) {
                divineBlessingTicker = 0;
                player.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(
                        net.minecraft.entity.effect.StatusEffects.REGENERATION, 100, 0));
            }
        }

        // Sacred Ground healing aura
        if (sacredGroundActive && System.currentTimeMillis() > sacredGroundExpiry) {
            sacredGroundActive = false;
        }
        if (sacredGroundActive) {
            if (regenTicker % 40 == 0) {
                player.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(
                        net.minecraft.entity.effect.StatusEffects.ABSORPTION, 80, 0));
            }
        }

        // Shield Wall (Knight) – passive Resistance while holding sword
        if (hasSkill(Skill.SHIELD_WALL)) {
            net.minecraft.item.ItemStack held = player.getMainHandStack();
            if (held.getItem() instanceof com.epicrealms.item.weapon.KnightBladeItem) {
                if (!player.hasStatusEffect(net.minecraft.entity.effect.StatusEffects.RESISTANCE)) {
                    player.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(
                            net.minecraft.entity.effect.StatusEffects.RESISTANCE, 40, 0, true, false));
                }
            }
        }
    }

    @Override
    public void readFromNbt(NbtCompound tag) {
        String className = tag.getString("rpgClass", "");
        rpgClass = className.isEmpty() ? null : RPGClass.fromName(className);
        level = tag.getInt("level", 1);
        xp = tag.getInt("xp", 0);
        mana = tag.getInt("mana", 0);
        maxMana = tag.getInt("maxMana", 100);
        skillPoints = tag.getInt("skillPoints", 0);
        unbreakableAvailable = tag.getBoolean("unbreakableAvailable", true);
        resurrectionAvailable = tag.getBoolean("resurrectionAvailable", true);
        sacredGroundActive = tag.getBoolean("sacredGroundActive", false);
        sacredGroundExpiry = tag.getLong("sacredGroundExpiry", 0);
        unlockedSkills.clear();
        NbtList skillList = tag.getListOrEmpty("unlockedSkills");
        for (int i = 0; i < skillList.size(); i++) {
            String skillName = skillList.getString(i);
            if (skillName != null) {
                Skill s = Skill.fromName(skillName);
                if (s != null) unlockedSkills.add(s);
            }
        }
    }

    @Override
    public void writeToNbt(NbtCompound tag) {
        tag.putString("rpgClass", rpgClass != null ? rpgClass.name() : "");
        tag.putInt("level", level);
        tag.putInt("xp", xp);
        tag.putInt("mana", mana);
        tag.putInt("maxMana", maxMana);
        tag.putInt("skillPoints", skillPoints);
        tag.putBoolean("unbreakableAvailable", unbreakableAvailable);
        tag.putBoolean("resurrectionAvailable", resurrectionAvailable);
        tag.putBoolean("sacredGroundActive", sacredGroundActive);
        tag.putLong("sacredGroundExpiry", sacredGroundExpiry);
        NbtList skillList = new NbtList();
        for (Skill s : unlockedSkills) {
            skillList.add(NbtString.of(s.name()));
        }
        tag.put("unlockedSkills", skillList);
    }
}