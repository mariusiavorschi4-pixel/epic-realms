package com.epicrealms.network.payload;

import com.epicrealms.EpicRealms;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record UnlockSkillPayload(String skillName) implements CustomPayload {

    public static final CustomPayload.Id<UnlockSkillPayload> ID =
            new CustomPayload.Id<>(Identifier.of(EpicRealms.MOD_ID, "unlock_skill"));

    public static final PacketCodec<RegistryByteBuf, UnlockSkillPayload> CODEC =
            PacketCodec.tuple(PacketCodecs.STRING, UnlockSkillPayload::skillName, UnlockSkillPayload::new);

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() { return ID; }
}