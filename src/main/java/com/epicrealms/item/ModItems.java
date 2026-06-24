package com.epicrealms.item;

import com.epicrealms.EpicRealms;
import com.epicrealms.item.weapon.*;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

import java.util.function.Function;

public class ModItems {

    public static final Item ARCANE_STAFF = register("arcane_staff",
            MagicStaffItem::new,
            new Item.Settings().maxCount(1).rarity(Rarity.UNCOMMON));

    public static final Item KNIGHT_BLADE = register("knight_blade",
            KnightBladeItem::new,
            new Item.Settings().maxCount(1).rarity(Rarity.UNCOMMON));

    public static final Item HUNTER_BOW = register("hunter_bow",
            HunterBowItem::new,
            new Item.Settings().maxCount(1).rarity(Rarity.UNCOMMON));

    public static final Item ROGUES_DAGGER = register("rogues_dagger",
            RoguesDaggerItem::new,
            new Item.Settings().maxCount(1).rarity(Rarity.UNCOMMON));

    public static final Item PALADIN_MACE = register("paladin_mace",
            PaladinMaceItem::new,
            new Item.Settings().maxCount(1).rarity(Rarity.UNCOMMON));

    public static final Item FOUNDING_STONE = register("founding_stone",
            FoundingStoneItem::new,
            new Item.Settings().maxCount(1).rarity(Rarity.RARE));

    public static final RegistryKey<ItemGroup> GROUP_KEY = RegistryKey.of(
            RegistryKeys.ITEM_GROUP, Identifier.of(EpicRealms.MOD_ID, "epic_realms"));

    private static <T extends Item> T register(String name, Function<Item.Settings, T> factory, Item.Settings settings) {
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, Identifier.of(EpicRealms.MOD_ID, name));
        T item = factory.apply(settings.registryKey(key));
        Registry.register(Registries.ITEM, key, item);
        return item;
    }

    public static void initialize() {
        Registry.register(Registries.ITEM_GROUP, GROUP_KEY, FabricItemGroup.builder()
                .displayName(Text.literal("§6Epic Realms RPG"))
                .icon(() -> new ItemStack(ARCANE_STAFF))
                .entries((ctx, entries) -> {
                    entries.add(ARCANE_STAFF);
                    entries.add(KNIGHT_BLADE);
                    entries.add(HUNTER_BOW);
                    entries.add(ROGUES_DAGGER);
                    entries.add(PALADIN_MACE);
                    entries.add(FOUNDING_STONE);
                })
                .build());
    }
}