package com.epicrealms.component;

import com.epicrealms.village.VillageData;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;

import java.util.*;

public class VillageWorldComponentImpl implements VillageWorldComponent {

    private final Map<UUID, VillageData> villages = new HashMap<>();

    @Override
    public void addVillage(VillageData village) {
        villages.put(village.getId(), village);
    }

    @Override
    public Optional<VillageData> getVillage(UUID id) {
        return Optional.ofNullable(villages.get(id));
    }

    @Override
    public Optional<VillageData> getVillageByOwner(UUID ownerUuid) {
        return villages.values().stream()
                .filter(v -> v.getOwner().equals(ownerUuid))
                .findFirst();
    }

    @Override
    public void removeVillage(UUID id) {
        villages.remove(id);
    }

    @Override
    public Collection<VillageData> getAllVillages() {
        return Collections.unmodifiableCollection(villages.values());
    }

    @Override
    public void markDirty() {}

    @Override
    public void readFromNbt(NbtCompound tag) {
        villages.clear();
        NbtList list = tag.getListOrEmpty("villages");
        for (int i = 0; i < list.size(); i++) {
            NbtCompound entry = list.getCompound(i).orElse(new NbtCompound());
            VillageData v = VillageData.fromNbt(entry);
            if (v != null) villages.put(v.getId(), v);
        }
    }

    @Override
    public void writeToNbt(NbtCompound tag) {
        NbtList list = new NbtList();
        for (VillageData v : villages.values()) {
            list.add(v.toNbt());
        }
        tag.put("villages", list);
    }
}