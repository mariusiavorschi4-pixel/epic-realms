package com.epicrealms.network.payload;

import com.epicrealms.EpicRealms;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record OpenClassSelectPayload() implements CustomPayload {

    public static final CustomPayload.Id<OpenClassSelectPayload> ID =
            new CustomPayload.Id<>(Identifier.of(EpicRealms.MOD_ID, "open_class_select"));

    public static final PacketCodec<RegistryByteBuf, OpenClassSelectPayload> CODEC =
            PacketCodec.unit(new OpenClassSelectPayload());

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() { return ID; }
}