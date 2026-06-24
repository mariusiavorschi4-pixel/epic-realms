package com.epicrealms.item.weapon;

import com.epicrealms.component.ModComponents;
import com.epicrealms.component.PlayerRPGComponent;
import com.epicrealms.rpg.RPGClass;
import com.epicrealms.rpg.Skill;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.List;

public class RoguesDaggerItem extends Item {

    public RoguesDaggerItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        PlayerRPGComponent rpg = ModComponents.PLAYER_RPG.get(user);
        if (rpg.getRPGClass() != RPGClass.ROGUE) {
            user.sendMessage(Text.literal("§cOnly Rogues can wield this dagger!"), true);
            return ActionResult.FAIL;
        }
        if (!world.isClient()) {
            if (user.isSneaking()) {
                handleShadowCloak(world, user, rpg);
            } else {
                handleQuickStrike(world, user, rpg);
            }
        }
        return ActionResult.SUCCESS;
    }

    private void handleShadowCloak(World world, PlayerEntity user, PlayerRPGComponent rpg) {
        if (!rpg.hasSkill(Skill.SHADOW_CLOAK)) {
            user.sendMessage(Text.literal("§cUnlock Shadow Cloak first!"), true);
            return;
        }
        if (rpg.isSkillOnCooldown(Skill.SHADOW_CLOAK)) {
            user.sendMessage(Text.literal("§eShadow Cloak is on cooldown!"), true);
            return;
        }
        rpg.setSkillCooldown(Skill.SHADOW_CLOAK, System.currentTimeMillis() + 15000L);
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.INVISIBILITY, 100, 0));
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 100, 1));
        world.playSound(null, user.getBlockPos(), SoundEvents.ENTITY_ENDERMAN_TELEPORT,
                SoundCategory.PLAYERS, 0.5f, 1.5f);
        user.sendMessage(Text.literal("§dShadow Cloak activated!"), true);
    }

    private void handleQuickStrike(World world, PlayerEntity user, PlayerRPGComponent rpg) {
        if (rpg.hasSkill(Skill.BACKSTAB)) {
            user.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 20, 1, true, false));
        }
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.literal("§7Rogue class weapon"));
        tooltip.add(Text.literal("§7Right-click: Quick Strike (Backstab if skilled)"));
        tooltip.add(Text.literal("§7Sneak+Right-click: Shadow Cloak"));
    }

    @Override
    public Text getName(ItemStack stack) {
        return Text.literal("§dRogue's Dagger");
    }
}