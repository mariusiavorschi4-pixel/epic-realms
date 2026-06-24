package com.epicrealms.item;

import com.epicrealms.component.ModComponents;
import com.epicrealms.component.PlayerRPGComponent;
import com.epicrealms.component.VillageWorldComponent;
import com.epicrealms.network.ModNetworking;
import com.epicrealms.village.VillageData;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;

import java.util.UUID;

public class FoundingStoneItem extends Item {

    public FoundingStoneItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        PlayerEntity user = context.getPlayer();
        if (user == null) return ActionResult.PASS;
        if (context.getWorld().isClient()) return ActionResult.SUCCESS;

        ServerPlayerEntity player = (ServerPlayerEntity) user;
        VillageWorldComponent villageComponent = ModComponents.VILLAGE_WORLD.get(context.getWorld());

        if (villageComponent.getVillageByOwner(player.getUuid()).isPresent()) {
            player.sendMessage(Text.literal("§cYou already own a village! Use /village to manage it."), false);
            return ActionResult.FAIL;
        }

        BlockPos pos = context.getBlockPos().up();
        UUID villageId = UUID.randomUUID();
        String villageName = player.getName().getString() + "'s Village";
        VillageData village = new VillageData(villageId, player.getUuid(), villageName, pos);
        villageComponent.addVillage(village);

        context.getStack().decrementUnlessCreative(1, player);

        player.sendMessage(Text.literal("§aVillage \"" + villageName + "\" founded! Use /village to manage it."), false);
        context.getWorld().playSound(null, pos, SoundEvents.BLOCK_BEACON_ACTIVATE,
                SoundCategory.PLAYERS, 1.0f, 0.8f);

        ModNetworking.sendOpenVillage(player, village);
        return ActionResult.SUCCESS;
    }

    @Override
    public Text getName(ItemStack stack) {
        return Text.literal("§6Village Founding Stone");
    }
}