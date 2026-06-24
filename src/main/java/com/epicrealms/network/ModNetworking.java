package com.epicrealms.network;

import com.epicrealms.component.ModComponents;
import com.epicrealms.component.PlayerRPGComponent;
import com.epicrealms.component.VillageWorldComponent;
import com.epicrealms.network.payload.*;
import com.epicrealms.rpg.RPGClass;
import com.epicrealms.rpg.Skill;
import com.epicrealms.village.BuildingType;
import com.epicrealms.village.VillageData;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.item.ItemStack;

import java.util.Optional;
import java.util.stream.Collectors;

public class ModNetworking {

    public static void initialize() {
        PayloadTypeRegistry.playS2C().register(OpenClassSelectPayload.ID, OpenClassSelectPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(SyncPlayerDataPayload.ID, SyncPlayerDataPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(OpenVillagePayload.ID, OpenVillagePayload.CODEC);
        PayloadTypeRegistry.playC2S().register(SelectClassPayload.ID, SelectClassPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(UnlockSkillPayload.ID, UnlockSkillPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(VillageBuildPayload.ID, VillageBuildPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(SelectClassPayload.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            RPGClass chosen = RPGClass.fromName(payload.className());
            if (chosen == null) return;
            PlayerRPGComponent rpg = ModComponents.PLAYER_RPG.get(player);
            if (rpg.hasChosen()) {
                player.sendMessage(Text.literal("§cYou have already chosen a class!"), false);
                return;
            }
            rpg.setRPGClass(chosen);
            player.sendMessage(Text.literal("§aYou are now a " + chosen.getDisplayName() + "! Your journey begins!"), false);
            sendSync(player);
        });

        ServerPlayNetworking.registerGlobalReceiver(UnlockSkillPayload.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            Skill skill = Skill.fromName(payload.skillName());
            if (skill == null) return;
            PlayerRPGComponent rpg = ModComponents.PLAYER_RPG.get(player);
            if (rpg.unlockSkill(skill)) {
                player.sendMessage(Text.literal("§aUnlocked: " + skill.getDisplayName() + "!"), false);
                sendSync(player);
            } else {
                player.sendMessage(Text.literal("§cCannot unlock that skill right now."), false);
            }
        });

        ServerPlayNetworking.registerGlobalReceiver(VillageBuildPayload.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            BuildingType type = BuildingType.fromName(payload.buildingType());
            if (type == null) return;

            VillageWorldComponent worldComp = ModComponents.VILLAGE_WORLD.get(player.getServerWorld());
            Optional<VillageData> maybeVillage = worldComp.getVillageByOwner(player.getUuid());
            if (maybeVillage.isEmpty()) {
                player.sendMessage(Text.literal("§cYou don't have a village!"), false);
                return;
            }
            VillageData village = maybeVillage.get();

            if (!consumeResources(player, type)) {
                player.sendMessage(Text.literal("§cNot enough resources! Need: " + type.getCostString()), false);
                return;
            }
            village.addBuilding(type);
            player.sendMessage(Text.literal("§a" + type.getDisplayName() + " built! " + type.getDescription()), false);
            sendOpenVillage(player, village);
        });
    }

    private static boolean consumeResources(ServerPlayerEntity player, BuildingType type) {
        if (type.getWoodCost() > 0 && !hasItem(player, Items.OAK_LOG, type.getWoodCost())) return false;
        if (type.getIronCost() > 0 && !hasItem(player, Items.IRON_INGOT, type.getIronCost())) return false;
        if (type.getEmeraldCost() > 0 && !hasItem(player, Items.EMERALD, type.getEmeraldCost())) return false;
        if (type.getStoneCost() > 0 && !hasItem(player, Items.COBBLESTONE, type.getStoneCost())) return false;
        removeItem(player, Items.OAK_LOG, type.getWoodCost());
        removeItem(player, Items.IRON_INGOT, type.getIronCost());
        removeItem(player, Items.EMERALD, type.getEmeraldCost());
        removeItem(player, Items.COBBLESTONE, type.getStoneCost());
        return true;
    }

    private static boolean hasItem(ServerPlayerEntity player, net.minecraft.item.Item item, int count) {
        return player.getInventory().count(item) >= count;
    }

    private static void removeItem(ServerPlayerEntity player, net.minecraft.item.Item item, int count) {
        if (count <= 0) return;
        player.getInventory().remove(stack -> stack.isOf(item), count, player.playerScreenHandler.getCraftingInput());
    }

    public static void sendOpenClassSelect(ServerPlayerEntity player) {
        ServerPlayNetworking.send(player, new OpenClassSelectPayload());
    }

    public static void sendSync(ServerPlayerEntity player) {
        PlayerRPGComponent rpg = ModComponents.PLAYER_RPG.get(player);
        String skills = rpg.getUnlockedSkills().stream()
                .map(Enum::name).collect(Collectors.joining(","));
        ServerPlayNetworking.send(player, new SyncPlayerDataPayload(
                rpg.getRPGClass() != null ? rpg.getRPGClass().name() : "",
                rpg.getLevel(),
                rpg.getXp(),
                rpg.getXpToNextLevel(),
                rpg.getMana(),
                rpg.getMaxMana(),
                rpg.getSkillPoints(),
                skills));
    }

    public static void sendOpenVillage(ServerPlayerEntity player, VillageData village) {
        ServerPlayNetworking.send(player, new OpenVillagePayload(village.toNbt()));
    }
}