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
import net.minecraft.world.World;

import java.util.List;

public class KnightBladeItem extends Item {

    public KnightBladeItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        PlayerRPGComponent rpg = ModComponents.PLAYER_RPG.get(user);
        if (rpg.getRPGClass() != RPGClass.KNIGHT) {
            user.sendMessage(Text.literal("§cOnly Knights can wield this blade!"), true);
            return ActionResult.FAIL;
        }
        if (!world.isClient()) {
            if (user.isSneaking()) {
                handleCharge(world, user, rpg);
            } else {
                handleBattleCry(world, user, rpg);
            }
        }
        return ActionResult.SUCCESS;
    }

    private void handleBattleCry(World world, PlayerEntity user, PlayerRPGComponent rpg) {
        if (!rpg.hasSkill(Skill.BATTLE_CRY)) {
            user.sendMessage(Text.literal("§cUnlock Battle Cry to use this ability!"), true);
            return;
        }
        if (rpg.isSkillOnCooldown(Skill.BATTLE_CRY)) {
            user.sendMessage(Text.literal("§eBattle Cry is on cooldown!"), true);
            return;
        }
        rpg.setSkillCooldown(Skill.BATTLE_CRY, System.currentTimeMillis() + 15000L);
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 200, 1));
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 200, 1));
        world.playSound(null, user.getBlockPos(), SoundEvents.ENTITY_RAVAGER_ROAR,
                SoundCategory.PLAYERS, 1.0f, 1.0f);
        user.sendMessage(Text.literal("§6Battle Cry! Strength and Speed granted!"), true);
    }

    private void handleCharge(World world, PlayerEntity user, PlayerRPGComponent rpg) {
        if (!rpg.hasSkill(Skill.CHARGE)) {
            user.sendMessage(Text.literal("§cUnlock Charge to use this ability!"), true);
            return;
        }
        if (rpg.isSkillOnCooldown(Skill.CHARGE)) {
            user.sendMessage(Text.literal("§eCharge is on cooldown!"), true);
            return;
        }
        rpg.setSkillCooldown(Skill.CHARGE, System.currentTimeMillis() + 8000L);
        net.minecraft.util.math.Vec3d look = user.getRotationVecClient().normalize().multiply(2.5);
        user.setVelocity(look.x, 0.4, look.z);
        world.playSound(null, user.getBlockPos(), SoundEvents.ENTITY_IRON_GOLEM_STEP,
                SoundCategory.PLAYERS, 1.0f, 0.8f);
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.literal("§7Knight class weapon"));
        tooltip.add(Text.literal("§7Right-click: Battle Cry"));
        tooltip.add(Text.literal("§7Sneak+Right-click: Charge"));
    }

    @Override
    public Text getName(ItemStack stack) {
        return Text.literal("§7Knight's Blade");
    }
}