package com.epicrealms.village;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;

import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;

public class VillageData {

    private final UUID id;
    private final UUID owner;
    private String name;
    private final BlockPos center;
    private int villagerCount;
    private int maxVillagers;
    private final Map<BuildingType, Integer> buildings;

    public VillageData(UUID id, UUID owner, String name, BlockPos center) {
        this.id = id;
        this.owner = owner;
        this.name = name;
        this.center = center;
        this.villagerCount = 1;
        this.maxVillagers = 5;
        this.buildings = new EnumMap<>(BuildingType.class);
    }

    public UUID getId() { return id; }
    public UUID getOwner() { return owner; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public BlockPos getCenter() { return center; }
    public int getVillagerCount() { return villagerCount; }
    public int getMaxVillagers() { return maxVillagers; }
    public Map<BuildingType, Integer> getBuildings() { return buildings; }

    public int getBuildingCount(BuildingType type) {
        return buildings.getOrDefault(type, 0);
    }

    public void addBuilding(BuildingType type) {
        buildings.merge(type, 1, Integer::sum);
        if (type == BuildingType.HOUSE) {
            maxVillagers += 3;
        }
    }

    public NbtCompound toNbt() {
        NbtCompound tag = new NbtCompound();
        tag.putUuid("id", id);
        tag.putUuid("owner", owner);
        tag.putString("name", name);
        tag.putInt("cx", center.getX());
        tag.putInt("cy", center.getY());
        tag.putInt("cz", center.getZ());
        tag.putInt("villagerCount", villagerCount);
        tag.putInt("maxVillagers", maxVillagers);
        NbtCompound bldg = new NbtCompound();
        for (Map.Entry<BuildingType, Integer> e : buildings.entrySet()) {
            bldg.putInt(e.getKey().name(), e.getValue());
        }
        tag.put("buildings", bldg);
        return tag;
    }

    public static VillageData fromNbt(NbtCompound tag) {
        if (!tag.contains("id")) return null;
        UUID id = tag.getUuid("id").orElse(UUID.randomUUID());
        UUID owner = tag.getUuid("owner").orElse(UUID.randomUUID());
        String name = tag.getString("name", "Village");
        int cx = tag.getInt("cx", 0);
        int cy = tag.getInt("cy", 64);
        int cz = tag.getInt("cz", 0);
        VillageData v = new VillageData(id, owner, name, new BlockPos(cx, cy, cz));
        v.villagerCount = tag.getInt("villagerCount", 1);
        v.maxVillagers = tag.getInt("maxVillagers", 5);
        NbtCompound bldg = tag.getCompoundOrEmpty("buildings");
        for (BuildingType bt : BuildingType.values()) {
            int count = bldg.getInt(bt.name(), 0);
            if (count > 0) v.buildings.put(bt, count);
        }
        return v;
    }
}