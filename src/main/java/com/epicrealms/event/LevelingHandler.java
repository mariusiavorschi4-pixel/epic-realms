package com.epicrealms.event;

import com.epicrealms.component.ModComponents;
import com.epicrealms.component.PlayerRPGComponent;
import com.epicrealms.network.ModNetworking;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.*;
import net.minecraft.server.network.ServerPlayerEntity;

public class LevelingHandler {

    public static void initialize() {
        ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register((world, entity, killed) -> {
            if (!(entity instanceof ServerPlayerEntity player)) return;
            PlayerRPGComponent rpg = ModComponents.PLAYER_RPG.get(player);
            if (!rpg.hasChosen()) return;

            int xp = getXpForMob(killed);
            if (xp > 0) {
                int prevLevel = rpg.getLevel();
                rpg.addXp(xp);
                if (rpg.getLevel() > prevLevel) {
                    player.sendMessage(net.minecraft.text.Text.literal(
                            "§6Level Up! You are now level " + rpg.getLevel() +
                            "! §e+" + (rpg.getLevel() - prevLevel) + " skill point(s)!"), false);
                }
                ModNetworking.sendSync(player);
            }
        });

        // Reset once-per-life abilities on respawn
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            PlayerRPGComponent rpg = ModComponents.PLAYER_RPG.get(newPlayer);
            rpg.setUnbreakableAvailable(true);
            rpg.setResurrectionAvailable(true);
            ModNetworking.sendSync(newPlayer);
        });
    }

    private static int getXpForMob(Entity entity) {
        if (entity instanceof com.epicrealms.entity.ShadowWraithBossEntity) return 500;
        if (entity instanceof com.epicrealms.entity.OrcWarriorEntity) return 40;
        if (entity instanceof EnderDragonEntity) return 300;
        if (entity instanceof WitherEntity) return 200;
        if (entity instanceof ElderGuardianEntity) return 100;
        if (entity instanceof ZombieEntity || entity instanceof SkeletonEntity) return 10;
        if (entity instanceof CreeperEntity || entity instanceof SpiderEntity) return 15;
        if (entity instanceof EndermanEntity) return 20;
        return 5;
    }
}