package com.epicrealms.command;

import com.epicrealms.component.ModComponents;
import com.epicrealms.component.PlayerRPGComponent;
import com.epicrealms.component.VillageWorldComponent;
import com.epicrealms.network.ModNetworking;
import com.epicrealms.rpg.RPGClass;
import com.epicrealms.village.VillageData;
import com.mojang.brigadier.Command;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.Optional;

public class RPGCommands {

    public static void initialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {

            dispatcher.register(CommandManager.literal("rpg")
                    .then(CommandManager.literal("class")
                            .executes(ctx -> {
                                ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                                PlayerRPGComponent rpg = ModComponents.PLAYER_RPG.get(player);
                                if (!rpg.hasChosen()) {
                                    ctx.getSource().sendFeedback(() ->
                                            Text.literal("§cYou haven't chosen a class yet!"), false);
                                } else {
                                    RPGClass c = rpg.getRPGClass();
                                    ctx.getSource().sendFeedback(() ->
                                            Text.literal("§7Class: §" + colorCode(c) + c.getDisplayName() +
                                                    " §7| Level: §e" + rpg.getLevel() +
                                                    " §7| XP: §b" + rpg.getXp() + "/" + rpg.getXpToNextLevel()), false);
                                }
                                return Command.SINGLE_SUCCESS;
                            }))
                    .then(CommandManager.literal("skills")
                            .executes(ctx -> {
                                ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                                ModNetworking.sendSync(player);
                                // The skill screen is opened client-side via keybinding after sync
                                ctx.getSource().sendFeedback(() ->
                                        Text.literal("§7Press §eK §7to open your skill tree."), false);
                                return Command.SINGLE_SUCCESS;
                            }))
                    .then(CommandManager.literal("stats")
                            .executes(ctx -> {
                                ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                                PlayerRPGComponent rpg = ModComponents.PLAYER_RPG.get(player);
                                ctx.getSource().sendFeedback(() ->
                                        Text.literal("§6=== RPG Stats ===\n" +
                                                "§7Class: §f" + (rpg.hasChosen() ? rpg.getRPGClass().getDisplayName() : "None") + "\n" +
                                                "§7Level: §e" + rpg.getLevel() + "\n" +
                                                "§7XP: §b" + rpg.getXp() + "/" + rpg.getXpToNextLevel() + "\n" +
                                                "§7Mana: §9" + rpg.getMana() + "/" + rpg.getMaxMana() + "\n" +
                                                "§7Skill Points: §a" + rpg.getSkillPoints() + "\n" +
                                                "§7Skills Unlocked: §d" + rpg.getUnlockedSkills().size()), false);
                                return Command.SINGLE_SUCCESS;
                            })));

            dispatcher.register(CommandManager.literal("village")
                    .executes(ctx -> {
                        ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                        VillageWorldComponent wc = ModComponents.VILLAGE_WORLD.get(player.getServerWorld());
                        Optional<VillageData> village = wc.getVillageByOwner(player.getUuid());
                        if (village.isEmpty()) {
                            ctx.getSource().sendFeedback(() ->
                                    Text.literal("§cYou don't have a village yet! Use the Village Founding Stone to found one."), false);
                        } else {
                            ModNetworking.sendOpenVillage(player, village.get());
                        }
                        return Command.SINGLE_SUCCESS;
                    }));

            // Admin commands
            dispatcher.register(CommandManager.literal("rpgadmin")
                    .requires(src -> src.hasPermissionLevel(2))
                    .then(CommandManager.literal("reset")
                            .then(CommandManager.argument("target", EntityArgumentType.player())
                                    .executes(ctx -> {
                                        ServerPlayerEntity target = EntityArgumentType.getPlayer(ctx, "target");
                                        PlayerRPGComponent rpg = ModComponents.PLAYER_RPG.get(target);
                                        rpg.setRPGClass(null);
                                        ModNetworking.sendOpenClassSelect(target);
                                        ctx.getSource().sendFeedback(() ->
                                                Text.literal("§aReset " + target.getName().getString() + "'s RPG data."), true);
                                        return Command.SINGLE_SUCCESS;
                                    })))
                    .then(CommandManager.literal("addxp")
                            .then(CommandManager.argument("target", EntityArgumentType.player())
                                    .then(CommandManager.argument("amount",
                                            com.mojang.brigadier.arguments.IntegerArgumentType.integer(1))
                                            .executes(ctx -> {
                                                ServerPlayerEntity target = EntityArgumentType.getPlayer(ctx, "target");
                                                int amount = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "amount");
                                                ModComponents.PLAYER_RPG.get(target).addXp(amount);
                                                ModNetworking.sendSync(target);
                                                ctx.getSource().sendFeedback(() ->
                                                        Text.literal("§aAdded " + amount + " XP to " + target.getName().getString()), true);
                                                return Command.SINGLE_SUCCESS;
                                            })))));
        });
    }

    private static char colorCode(RPGClass c) {
        return switch (c) {
            case WIZARD -> 'c';
            case KNIGHT -> '7';
            case ARCHER -> 'a';
            case ROGUE -> 'd';
            case PALADIN -> 'e';
        };
    }
}