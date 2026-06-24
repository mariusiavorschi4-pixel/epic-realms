package com.epicrealms.item.weapon;

import com.epicrealms.component.ModComponents;
import com.epicrealms.component.PlayerRPGComponent;
import com.epicrealms.rpg.RPGClass;
import com.epicrealms.rpg.Skill;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.FireballEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class MagicStaffItem extends Item {

    private static final int ARCANE_BOLT_MANA = 10;
    private static final int BLINK_MANA = 25;
    private static final long COOLDOWN_MS = 1500;

    public MagicStaffItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        PlayerRPGComponent rpg = ModComponents.PLAYER_RPG.get(user);
        if (rpg.getRPGClass() != RPGClass.WIZARD) {
            user.sendMessage(Text.literal("§cOnly Wizards can wield the Arcane Staff!"), true);
            return ActionResult.FAIL;
        }

        if (world instanceof ServerWorld serverWorld) {
            if (user.isSneaking()) {
                handleBlink(serverWorld, user, rpg);
            } else {
                handleArcaneBolt(serverWorld, user, rpg);
            }
        }
        return ActionResult.SUCCESS;
    }

    private void handleArcaneBolt(ServerWorld world, PlayerEntity user, PlayerRPGComponent rpg) {
        if (!rpg.hasSkill(Skill.ARCANE_BOLT)) {
            user.sendMessage(Text.literal("§cUnlock Arcane Bolt to use this ability!"), true);
            return;
        }
        if (rpg.isSkillOnCooldown(Skill.ARCANE_BOLT)) {
            user.sendMessage(Text.literal("§eArcane Bolt is on cooldown!"), true);
            return;
        }
        int bolts = rpg.hasSkill(Skill.ARCANE_STORM) ? 3 : 1;
        if (rpg.getMana() < ARCANE_BOLT_MANA * bolts) {
            user.sendMessage(Text.literal("§cNot enough mana!"), true);
            return;
        }
        rpg.setMana(rpg.getMana() - ARCANE_BOLT_MANA * bolts);
        rpg.setSkillCooldown(Skill.ARCANE_BOLT, System.currentTimeMillis() + COOLDOWN_MS);

        Vec3d look = user.getRotationVecClient();
        Vec3d pos = user.getEyePos();

        for (int i = 0; i < bolts; i++) {
            double spreadX = bolts > 1 ? (i - 1) * 0.4 : 0;
            FireballEntity fireball = new FireballEntity(world, user,
                    new Vec3d(look.x + spreadX, look.y, look.z + spreadX * 0.3), 1);
            fireball.setPosition(pos.x, pos.y, pos.z);
            world.spawnEntity(fireball);
        }
        world.playSound(null, user.getBlockPos(), SoundEvents.ENTITY_BLAZE_SHOOT,
                SoundCategory.PLAYERS, 0.8f, 1.2f);
    }

    private void handleBlink(ServerWorld world, PlayerEntity user, PlayerRPGComponent rpg) {
        if (!rpg.hasSkill(Skill.BLINK)) {
            user.sendMessage(Text.literal("§cUnlock Blink to teleport!"), true);
            return;
        }
        if (rpg.isSkillOnCooldown(Skill.BLINK)) {
            user.sendMessage(Text.literal("§eBlink is on cooldown!"), true);
            return;
        }
        if (rpg.getMana() < BLINK_MANA) {
            user.sendMessage(Text.literal("§cNot enough mana!"), true);
            return;
        }
        rpg.setMana(rpg.getMana() - BLINK_MANA);
        rpg.setSkillCooldown(Skill.BLINK, System.currentTimeMillis() + 5000L);

        Vec3d look = user.getRotationVecClient().normalize();
        Vec3d dest = user.getEyePos().add(look.multiply(8));
        user.requestTeleport(dest.x, dest.y - 1, dest.z);
        world.playSound(null, user.getBlockPos(), SoundEvents.ENTITY_ENDERMAN_TELEPORT,
                SoundCategory.PLAYERS, 0.8f, 1.0f);
    }

    @Override
    public Text getName(ItemStack stack) {
        return Text.literal("§5Arcane Staff");
    }
}