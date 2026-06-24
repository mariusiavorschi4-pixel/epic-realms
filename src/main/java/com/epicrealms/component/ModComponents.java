package com.epicrealms.component;

import com.epicrealms.EpicRealms;
import net.minecraft.util.Identifier;
import org.ladysnake.cca.api.v3.component.ComponentKey;
import org.ladysnake.cca.api.v3.component.ComponentRegistryV3;
import org.ladysnake.cca.api.v3.entity.EntityComponentFactoryRegistry;
import org.ladysnake.cca.api.v3.entity.EntityComponentInitializer;
import org.ladysnake.cca.api.v3.entity.RespawnCopyStrategy;
import org.ladysnake.cca.api.v3.world.WorldComponentFactoryRegistry;
import org.ladysnake.cca.api.v3.world.WorldComponentInitializer;

public class ModComponents implements EntityComponentInitializer, WorldComponentInitializer {

    public static final ComponentKey<PlayerRPGComponent> PLAYER_RPG =
            ComponentRegistryV3.INSTANCE.getOrCreate(
                    Identifier.of(EpicRealms.MOD_ID, "player_rpg"),
                    PlayerRPGComponent.class);

    public static final ComponentKey<VillageWorldComponent> VILLAGE_WORLD =
            ComponentRegistryV3.INSTANCE.getOrCreate(
                    Identifier.of(EpicRealms.MOD_ID, "village_world"),
                    VillageWorldComponent.class);

    @Override
    public void registerEntityComponentFactories(EntityComponentFactoryRegistry registry) {
        registry.registerForPlayers(
                PLAYER_RPG,
                PlayerRPGComponentImpl::new,
                RespawnCopyStrategy.ALWAYS_COPY);
    }

    @Override
    public void registerWorldComponentFactories(WorldComponentFactoryRegistry registry) {
        registry.register(VILLAGE_WORLD, world -> new VillageWorldComponentImpl());
    }
}