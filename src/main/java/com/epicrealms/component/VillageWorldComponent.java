package com.epicrealms.component;

import com.epicrealms.village.VillageData;
import org.ladysnake.cca.api.v3.component.ComponentV3;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public interface VillageWorldComponent extends ComponentV3 {

    void addVillage(VillageData village);
    Optional<VillageData> getVillage(UUID id);
    Optional<VillageData> getVillageByOwner(UUID ownerUuid);
    void removeVillage(UUID id);
    Collection<VillageData> getAllVillages();
    void markDirty();
}