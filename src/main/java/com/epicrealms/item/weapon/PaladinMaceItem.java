package com.epicrealms.item.weapon;

import com.epicrealms.component.ModComponents;
import com.epicrealms.component.PlayerRPGComponent;
import com.epicrealms.rpg.RPGClass;
import com.epicrealms.rpg.Skill;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

import java.util.List;

public class PaladinMaceItem extends Item {

    public PaladinMaceItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        PlayerRPGComponent rpg = ModComponents.PLAYER_RPG.get(user);
        if (rpg.getRPGClass() != RPGClass.PALADIN) {
            user.sendMessage(Text.literal("§cOnly Paladins can wield the Holy Mace!"), true);
            return ActionResult.FAIL;
        }
        if (!world.isClient()) {
            if (user.isSneaking()) {
                handleSacredGround(world, user, rpg);
            } else {
                handleHolyStrike(world, user, rpg);
            }
        }
        return ActionResult.SUCCESS;
    }

    private void handleHolyStrike(World world, PlayerEntity user, PlayerRPGComponent rpg) {
        if (!rpg.hasSkill(Skill.HOLY_STRIKE)) {
            user.sendMessage(Text.literal("§cUnlock Holy Strike first!"), true);
            return;
        }
        if (rpg.isSkillOnCooldown(Skill.HOLY_STRIKE)) {
            user.sendMessage(Text.literal("§eHoly Strike is on cooldown!"), true);
            return;
        }
        rpg.setSkillCooldown(Skill.HOLY_STRIKE, System.currentTimeMillis() + 4000L);

        if (world instanceof ServerWorld serverWorld) {
            List<LivingEntity> nearby = world.getEntitiesByClass(LivingEntity.class,
                    Box.of(user.getPos(), 6, 4, 6),
                    e -> e != user);
            if (!nearby.isEmpty()) {
                LivingEntity target = nearby.get(0);
                serverWorld.spawnEntity(
                        net.minecraft.entity.effect.LightningEntity.create(serverWorld, target.getBlockPos(), true, user));
                target.damage(serverWorld,
                        serverWorld.getDamageSources().lightningBolt(), 8.0f);
            }
        }
        world.playSound(null, user.getBlockPos(), SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER,
                SoundCategory.PLAYERS, 0.6f, 1.5f);
    }

    private void handleSacredGround(World world, PlayerEntity user, PlayerRPGComponent rpg) {
        if (!rpg.hasSkill(Skill.SACRED_GROUND)) {
            user.sendMessage(Text.literal("§cUnlock Sacred Ground first!"), true);
            return;
        }
        if (rpg.isSkillOnCooldown(Skill.SACRED_GROUND)) {
            user.sendMessage(Text.literal("§eSacred Ground is on cooldown!"), true);
            return;
        }
        rpg.setSkillCooldown(Skill.SACRED_GROUND, System.currentTimeMillis() + 30000L);
        rpg.setSacredGroundActive(true);
        rpg.setSacredGroundExpiry(System.currentTimeMillis() + 15000L);
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 300, 1));
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 300, 1));
        world.playSound(null, user.getBlockPos(), SoundEvents.BLOCK_BEACON_ACTIVATE,
                SoundCategory.PLAYERS, 1.0f, 1.0f);
        user.sendMessage(Text.literal("§eSacred Ground activated!"), true);
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.literal("§7Paladin class weapon"));
        tooltip.add(Text.literal("§7Right-click: Holy Strike (smite nearby enemy)"));
        tooltip.add(Text.literal("§7Sneak+Right-click: Sacred Ground"));
    }

    @Override
    public Text getName(ItemStack stack) {
        return Text.literal("§eHoly Mace");
    }
}