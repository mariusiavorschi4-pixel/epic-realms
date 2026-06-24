package com.epicrealms.item.weapon;

import com.epicrealms.component.ModComponents;
import com.epicrealms.component.PlayerRPGComponent;
import com.epicrealms.rpg.RPGClass;
import com.epicrealms.rpg.Skill;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.SmallFireballEntity;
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

public class HunterBowItem extends Item {

    public HunterBowItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        PlayerRPGComponent rpg = ModComponents.PLAYER_RPG.get(user);
        if (rpg.getRPGClass() != RPGClass.ARCHER) {
            user.sendMessage(Text.literal("§cOnly Archers can wield the Hunter's Bow!"), true);
            return ActionResult.FAIL;
        }
        if (!world.isClient()) {
            if (user.isSneaking()) {
                handleShadowStep(world, user, rpg);
            } else if (rpg.hasSkill(Skill.RAIN_OF_ARROWS) && !rpg.isSkillOnCooldown(Skill.RAIN_OF_ARROWS)) {
                handleRainOfArrows(world, user, rpg);
            } else if (rpg.hasSkill(Skill.EXPLOSIVE_SHOT) && !rpg.isSkillOnCooldown(Skill.EXPLOSIVE_SHOT)) {
                handleExplosiveShot(world, user, rpg);
            } else {
                fireArrow(world, user, rpg.hasSkill(Skill.EAGLE_EYE) ? 3.0f : 2.5f);
            }
        }
        return ActionResult.SUCCESS;
    }

    private void fireArrow(World world, PlayerEntity user, float velocity) {
        ArrowEntity arrow = new ArrowEntity(world, user, ItemStack.EMPTY, null);
        arrow.setVelocity(user, user.getPitch(), user.getYaw(), 0f, velocity, 0.5f);
        world.spawnEntity(arrow);
        world.playSound(null, user.getBlockPos(), SoundEvents.ENTITY_ARROW_SHOOT,
                SoundCategory.PLAYERS, 1.0f, 1.0f);
    }

    private void handleRainOfArrows(World world, PlayerEntity user, PlayerRPGComponent rpg) {
        rpg.setSkillCooldown(Skill.RAIN_OF_ARROWS, System.currentTimeMillis() + 12000L);
        for (int i = -2; i <= 2; i++) {
            ArrowEntity arrow = new ArrowEntity(world, user, ItemStack.EMPTY, null);
            arrow.setVelocity(user, user.getPitch() - 5 + i * 5, user.getYaw() + i * 8, 0f, 2.5f, 0.5f);
            world.spawnEntity(arrow);
        }
        world.playSound(null, user.getBlockPos(), SoundEvents.ENTITY_ARROW_SHOOT,
                SoundCategory.PLAYERS, 1.0f, 0.8f);
        user.sendMessage(Text.literal("§aRain of Arrows!"), true);
    }

    private void handleExplosiveShot(World world, PlayerEntity user, PlayerRPGComponent rpg) {
        rpg.setSkillCooldown(Skill.EXPLOSIVE_SHOT, System.currentTimeMillis() + 6000L);
        Vec3d look = user.getRotationVecClient();
        Vec3d eye = user.getEyePos();
        SmallFireballEntity fireball = new SmallFireballEntity(world, user,
                new Vec3d(look.x, look.y, look.z), 3);
        fireball.setPosition(eye.x, eye.y, eye.z);
        world.spawnEntity(fireball);
        world.playSound(null, user.getBlockPos(), SoundEvents.ENTITY_BLAZE_SHOOT,
                SoundCategory.PLAYERS, 0.8f, 1.5f);
    }

    private void handleShadowStep(World world, PlayerEntity user, PlayerRPGComponent rpg) {
        if (!rpg.hasSkill(Skill.SHADOW_STEP)) {
            user.sendMessage(Text.literal("§cUnlock Shadow Step first!"), true);
            return;
        }
        if (rpg.isSkillOnCooldown(Skill.SHADOW_STEP)) {
            user.sendMessage(Text.literal("§eShadow Step is on cooldown!"), true);
            return;
        }
        rpg.setSkillCooldown(Skill.SHADOW_STEP, System.currentTimeMillis() + 5000L);
        Vec3d look = user.getRotationVecClient().normalize().multiply(-4);
        user.requestTeleport(user.getX() + look.x, user.getY(), user.getZ() + look.z);
        world.playSound(null, user.getBlockPos(), SoundEvents.ENTITY_ENDERMAN_TELEPORT,
                SoundCategory.PLAYERS, 0.6f, 1.4f);
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.literal("§7Archer class weapon"));
        tooltip.add(Text.literal("§7Right-click: Fire arrows / skills"));
        tooltip.add(Text.literal("§7Sneak+Right-click: Shadow Step"));
    }

    @Override
    public Text getName(ItemStack stack) {
        return Text.literal("§aHunter's Bow");
    }
}