package com.epicrealms.event;

import com.epicrealms.component.ModComponents;
import com.epicrealms.component.PlayerRPGComponent;
import com.epicrealms.rpg.Skill;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class CombatHandler {

    private static final Set<UUID> processingManaShield = new HashSet<>();

    public static void initialize() {
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (entity instanceof ServerPlayerEntity player) {
                PlayerRPGComponent rpg = ModComponents.PLAYER_RPG.get(player);

                // MANA_SHIELD: Wizard absorbs 70% of damage with mana
                if (rpg.hasSkill(Skill.MANA_SHIELD) && !processingManaShield.contains(player.getUuid())) {
                    int manaCost = (int) (amount * 5);
                    if (rpg.getMana() >= manaCost) {
                        rpg.setMana(rpg.getMana() - manaCost);
                        float reducedDamage = amount * 0.3f;
                        if (reducedDamage > 0.5f) {
                            processingManaShield.add(player.getUuid());
                            if (player.getEntityWorld() instanceof ServerWorld sw) {
                                player.damage(sw, source, reducedDamage);
                            }
                            processingManaShield.remove(player.getUuid());
                        }
                        return false;
                    }
                }
            }
            return true;
        });

        // UNBREAKABLE / RESURRECTION: Prevent fatal damage once per life
        ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) -> {
            if (entity instanceof ServerPlayerEntity player) {
                PlayerRPGComponent rpg = ModComponents.PLAYER_RPG.get(player);
                if (rpg.hasSkill(Skill.UNBREAKABLE) && rpg.isUnbreakableAvailable()) {
                    rpg.setUnbreakableAvailable(false);
                    player.setHealth(2.0f);
                    player.sendMessage(net.minecraft.text.Text.literal("§7Unbreakable saved your life!"), true);
                    return false;
                }
                if (rpg.hasSkill(Skill.RESURRECTION) && rpg.isResurrectionAvailable()) {
                    rpg.setResurrectionAvailable(false);
                    player.setHealth(20.0f);
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 200, 1));
                    player.sendMessage(net.minecraft.text.Text.literal("§eResurrection! You rise again!"), true);
                    return false;
                }
            }
            return true;
        });

        // DEATH_MARK / POISON_BLADE: on kill effects
        ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register((world, entity, killed) -> {
            if (!(entity instanceof ServerPlayerEntity player)) return;
            PlayerRPGComponent rpg = ModComponents.PLAYER_RPG.get(player);

            // POISON_BLADE: Spread poison to nearby mobs on kill
            if (rpg.hasSkill(Skill.POISON_BLADE)) {
                world.getEntitiesByClass(LivingEntity.class,
                        killed.getBoundingBox().expand(4), e -> e != player && e.isAlive())
                        .forEach(e -> e.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 80, 1)));
            }
        });

        // BACKSTAB + POISON_BLADE on hit
        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDmg, dmgTaken, blocked) -> {
            if (source.getAttacker() instanceof ServerPlayerEntity attacker) {
                PlayerRPGComponent rpg = ModComponents.PLAYER_RPG.get(attacker);

                // POISON_BLADE: Poison on hit
                if (rpg.hasSkill(Skill.POISON_BLADE) && entity.isAlive()) {
                    entity.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 60, 1));
                }

                // DEATH_MARK: Execute below 20% HP
                if (rpg.hasSkill(Skill.DEATH_MARK) && entity.getHealth() < entity.getMaxHealth() * 0.2f) {
                    if (entity.getEntityWorld() instanceof ServerWorld sw) {
                        entity.damage(sw, sw.getDamageSources().playerAttack(attacker), entity.getMaxHealth());
                    }
                }

                // HOLY_STRIKE passive: bonus damage to undead
                if (rpg.hasSkill(Skill.HOLY_STRIKE) &&
                        (entity instanceof net.minecraft.entity.mob.ZombieEntity ||
                         entity instanceof net.minecraft.entity.mob.SkeletonEntity) &&
                        entity.isAlive()) {
                    if (entity.getEntityWorld() instanceof ServerWorld sw) {
                        entity.damage(sw, sw.getDamageSources().playerAttack(attacker), 4.0f);
                    }
                }
            }
        });
    }
}