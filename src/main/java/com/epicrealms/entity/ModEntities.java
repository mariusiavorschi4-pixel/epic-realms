package com.epicrealms.entity;

import com.epicrealms.EpicRealms;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

public class ModEntities {

    public static final RegistryKey<EntityType<?>> ORC_WARRIOR_KEY = RegistryKey.of(
            RegistryKeys.ENTITY_TYPE, Identifier.of(EpicRealms.MOD_ID, "orc_warrior"));

    public static final RegistryKey<EntityType<?>> SHADOW_WRAITH_KEY = RegistryKey.of(
            RegistryKeys.ENTITY_TYPE, Identifier.of(EpicRealms.MOD_ID, "shadow_wraith"));

    public static final EntityType<OrcWarriorEntity> ORC_WARRIOR = Registry.register(
            Registries.ENTITY_TYPE, ORC_WARRIOR_KEY,
            EntityType.Builder.create(OrcWarriorEntity::new, SpawnGroup.MONSTER)
                    .dimensions(0.8f, 1.9f)
                    .build(ORC_WARRIOR_KEY));

    public static final EntityType<ShadowWraithBossEntity> SHADOW_WRAITH = Registry.register(
            Registries.ENTITY_TYPE, SHADOW_WRAITH_KEY,
            EntityType.Builder.create(ShadowWraithBossEntity::new, SpawnGroup.MONSTER)
                    .dimensions(0.9f, 2.2f)
                    .build(SHADOW_WRAITH_KEY));

    public static void initialize() {
        FabricDefaultAttributeRegistry.register(ORC_WARRIOR, OrcWarriorEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(SHADOW_WRAITH, ShadowWraithBossEntity.createAttributes());

        net.fabricmc.fabric.api.biome.v1.BiomeModifications.addSpawn(
                net.fabricmc.fabric.api.biome.v1.BiomeSelectors.foundInOverworld(),
                SpawnGroup.MONSTER, ORC_WARRIOR, 15, 2, 4);
    }
}