package com.cobblelife.challenge;

import com.cobblelife.challenge.data.LifeState;
import com.cobblelife.challenge.data.PlayerLife;
import com.cobblelife.challenge.net.SyncPayload;
import com.cobblemon.mod.common.api.Priority;
import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.cobblemon.mod.common.api.events.CobblemonEvents;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import com.cobblemon.mod.common.battles.actor.PlayerBattleActor;
import kotlin.Unit;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class LifeChallengeMod implements ModInitializer {
    public static MinecraftServer SERVER;
    /** Anti-duplicado: (batalla|pokemon) -> tick del ultimo debilitamiento contabilizado. */
    private static final Map<String, Long> RECENT = new HashMap<>();

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playS2C().register(SyncPayload.ID, SyncPayload.CODEC);

        ServerLifecycleEvents.SERVER_STARTED.register(s -> SERVER = s);
        ServerLifecycleEvents.SERVER_STOPPING.register(s -> { LifeState.get(s).markDirty(); RECENT.clear(); });
        ServerLifecycleEvents.SERVER_STOPPED.register(s -> SERVER = null);

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity p = handler.getPlayer();
            LifeState.get(server).rememberName(p.getUuid(), p.getGameProfile().getName());
            sync(p);
        });

        Commands.register();

        // Un solo punto de conteo: BATTLE_FAINTED (salvajes, NPC y PvP). Solo cuenta si el
        // Pokemon debilitado pertenece a un actor JUGADOR; salvajes/NPC se ignoran.
        CobblemonEvents.BATTLE_FAINTED.subscribe(Priority.NORMAL, event -> {
            if (SERVER == null) return Unit.INSTANCE;
            BattlePokemon killed = event.getKilled();
            BattleActor actor = killed.getActor();
            if (!(actor instanceof PlayerBattleActor pba)) return Unit.INSTANCE;
            UUID owner = pba.getUuid();
            String key = event.getBattle().getBattleId() + "|" + killed.getUuid();
            long now = SERVER.getTicks();
            Long last = RECENT.put(key, now);
            if (last != null && last == now) return Unit.INSTANCE; // evento repetido en el mismo tick
            if (RECENT.size() > 512) RECENT.entrySet().removeIf(e -> now - e.getValue() > 200);
            SERVER.execute(() -> loseLife(owner, killed.getOriginalPokemon().getDisplayName(false).getString()));
            return Unit.INSTANCE;
        });
    }

    public static void loseLife(UUID id, String pokemonName) {
        LifeState st = LifeState.get(SERVER);
        PlayerLife l = st.of(id);
        int before = l.lives;
        l.loseOne();
        st.markDirty();
        ServerPlayerEntity p = SERVER.getPlayerManager().getPlayer(id);
        if (p != null) {
            sync(p);
            p.sendMessage(Text.literal("💔 " + pokemonName + " se debilitó: perdés 1 vida (" + before + " → " + l.lives + ").")
                    .formatted(Formatting.RED), false);
            if (l.lives == 0) p.sendMessage(Text.literal("¡Te quedaste sin vidas!").formatted(Formatting.DARK_RED, Formatting.BOLD), false);
        }
    }

    public static void sync(ServerPlayerEntity p) {
        PlayerLife l = LifeState.get(p.getServer()).of(p.getUuid());
        ServerPlayNetworking.send(p, new SyncPayload(p.getGameProfile().getName(), l.lives, PlayerLife.MAX_LIVES, l.region.display));
    }
}
