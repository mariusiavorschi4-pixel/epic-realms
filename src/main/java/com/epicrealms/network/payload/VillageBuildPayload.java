package com.epicrealms.network.payload;

import com.epicrealms.EpicRealms;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record VillageBuildPayload(String buildingType) implements CustomPayload {

    public static final CustomPayload.Id<VillageBuildPayload> ID =
            new CustomPayload.Id<>(Identifier.of(EpicRealms.MOD_ID, "village_build"));

    public static final PacketCodec<RegistryByteBuf, VillageBuildPayload> CODEC =
            PacketCodec.tuple(PacketCodecs.STRING, VillageBuildPayload::buildingType, VillageBuildPayload::new);

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() { return ID; }
}