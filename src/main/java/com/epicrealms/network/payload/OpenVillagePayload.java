package com.epicrealms.network.payload;

import com.epicrealms.EpicRealms;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record OpenVillagePayload(NbtCompound villageNbt) implements CustomPayload {

    public static final CustomPayload.Id<OpenVillagePayload> ID =
            new CustomPayload.Id<>(Identifier.of(EpicRealms.MOD_ID, "open_village"));

    public static final PacketCodec<RegistryByteBuf, OpenVillagePayload> CODEC =
            PacketCodec.tuple(PacketCodecs.NBT_COMPOUND, OpenVillagePayload::villageNbt, OpenVillagePayload::new);

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() { return ID; }
}