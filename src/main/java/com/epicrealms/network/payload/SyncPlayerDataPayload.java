package com.epicrealms.network.payload;

import com.epicrealms.EpicRealms;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record SyncPlayerDataPayload(
        String className,
        int level,
        int xp,
        int xpToNext,
        int mana,
        int maxMana,
        int skillPoints,
        String unlockedSkills
) implements CustomPayload {

    public static final CustomPayload.Id<SyncPlayerDataPayload> ID =
            new CustomPayload.Id<>(Identifier.of(EpicRealms.MOD_ID, "sync_player_data"));

    public static final PacketCodec<RegistryByteBuf, SyncPlayerDataPayload> CODEC =
            PacketCodec.tuple(
                    PacketCodecs.STRING, SyncPlayerDataPayload::className,
                    PacketCodecs.INTEGER, SyncPlayerDataPayload::level,
                    PacketCodecs.INTEGER, SyncPlayerDataPayload::xp,
                    PacketCodecs.INTEGER, SyncPlayerDataPayload::xpToNext,
                    PacketCodecs.INTEGER, SyncPlayerDataPayload::mana,
                    PacketCodecs.INTEGER, SyncPlayerDataPayload::maxMana,
                    PacketCodecs.INTEGER, SyncPlayerDataPayload::skillPoints,
                    PacketCodecs.STRING, SyncPlayerDataPayload::unlockedSkills,
                    SyncPlayerDataPayload::new);

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() { return ID; }
}