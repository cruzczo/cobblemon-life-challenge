package com.cobblelife.challenge.net;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Servidor -> cliente: estado propio de ese jugador. */
public record SyncPayload(String name, int lives, int max, String region) implements CustomPayload {
    public static final Id<SyncPayload> ID = new Id<>(Identifier.of("cobblemon_life_challenge", "sync"));
    public static final PacketCodec<RegistryByteBuf, SyncPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.STRING, SyncPayload::name,
            PacketCodecs.VAR_INT, SyncPayload::lives,
            PacketCodecs.VAR_INT, SyncPayload::max,
            PacketCodecs.STRING, SyncPayload::region,
            SyncPayload::new);

    @Override public Id<? extends CustomPayload> getId() { return ID; }
}
