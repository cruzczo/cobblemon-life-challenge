package com.cobblelife.challenge;

import com.cobblelife.challenge.data.LifeState;
import com.cobblelife.challenge.data.PlayerLife;
import com.cobblelife.challenge.data.Region;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.command.CommandSource;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.Arrays;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

public final class Commands {
    private static final SuggestionProvider<ServerCommandSource> REGIONS = (c, b) ->
            CommandSource.suggestMatching(Arrays.stream(Region.values()).map(r -> r.display), b);

    private static boolean admin(ServerCommandSource s) { return s.hasPermissionLevel(2); }

    public static void register() {
        CommandRegistrationCallback.EVENT.register((d, access, env) -> {
            d.register(literal("vidas")
                .executes(c -> show(c))
                .then(literal("liga")
                    .then(argument("region", StringArgumentType.word()).suggests(REGIONS)
                        .executes(Commands::liga)))
                .then(literal("region")
                    .executes(c -> showRegion(c))
                    // /vidas region <region>  (propia)   |   /vidas region <jugador> <region>  (admin)
                    .then(argument("a", StringArgumentType.word()).suggests(REGIONS)
                        .executes(c -> setOwnRegion(c))
                        .then(argument("b", StringArgumentType.word()).suggests(REGIONS)
                            .requires(Commands::admin)
                            .executes(c -> setRegionOf(c)))))
                .then(literal("set").requires(Commands::admin)
                    .then(argument("jugador", EntityArgumentType.player())
                        .then(argument("cantidad", IntegerArgumentType.integer(0, PlayerLife.MAX_LIVES))
                            .executes(c -> adminLives(c, 0)))))
                .then(literal("add").requires(Commands::admin)
                    .then(argument("jugador", EntityArgumentType.player())
                        .then(argument("cantidad", IntegerArgumentType.integer(0, 1000))
                            .executes(c -> adminLives(c, 1)))))
                .then(literal("remove").requires(Commands::admin)
                    .then(argument("jugador", EntityArgumentType.player())
                        .then(argument("cantidad", IntegerArgumentType.integer(0, 1000))
                            .executes(c -> adminLives(c, 2)))))
                .then(literal("reset").requires(Commands::admin)
                    .then(argument("jugador", EntityArgumentType.player())
                        .executes(Commands::reset))));
        });
    }

    private static PlayerLife of(ServerPlayerEntity p) { return LifeState.get(p.getServer()).of(p.getUuid()); }
    private static void done(ServerPlayerEntity p) { LifeState.get(p.getServer()).markDirty(); LifeChallengeMod.sync(p); }
    private static void msg(CommandContext<ServerCommandSource> c, String t, Formatting f) {
        c.getSource().sendFeedback(() -> Text.literal(t).formatted(f), false);
    }

    private static int show(CommandContext<ServerCommandSource> c) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayerEntity p = c.getSource().getPlayerOrThrow();
        PlayerLife l = of(p);
        msg(c, "Vidas: " + l.lives + " / " + PlayerLife.MAX_LIVES + " — Región: " + l.region.display, Formatting.AQUA);
        return l.lives;
    }

    private static int showRegion(CommandContext<ServerCommandSource> c) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        PlayerLife l = of(c.getSource().getPlayerOrThrow());
        msg(c, "Región actual: " + l.region.display, Formatting.AQUA);
        return 1;
    }

    private static int setOwnRegion(CommandContext<ServerCommandSource> c) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayerEntity p = c.getSource().getPlayerOrThrow();
        var r = Region.parse(StringArgumentType.getString(c, "a"));
        if (r.isEmpty()) { msg(c, "Región inválida.", Formatting.RED); return 0; }
        of(p).region = r.get(); done(p);
        msg(c, "Región actual: " + r.get().display + " (no otorga vidas).", Formatting.GREEN);
        return 1;
    }

    private static int setRegionOf(CommandContext<ServerCommandSource> c) {
        ServerPlayerEntity t = c.getSource().getServer().getPlayerManager().getPlayer(StringArgumentType.getString(c, "a"));
        var r = Region.parse(StringArgumentType.getString(c, "b"));
        if (t == null) { msg(c, "Jugador no encontrado (debe estar conectado).", Formatting.RED); return 0; }
        if (r.isEmpty()) { msg(c, "Región inválida.", Formatting.RED); return 0; }
        of(t).region = r.get(); done(t);
        msg(c, "Región de " + t.getGameProfile().getName() + ": " + r.get().display, Formatting.GREEN);
        return 1;
    }

    private static int liga(CommandContext<ServerCommandSource> c) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayerEntity p = c.getSource().getPlayerOrThrow();
        var r = Region.parse(StringArgumentType.getString(c, "region"));
        if (r.isEmpty()) { msg(c, "Región inválida. Opciones: Kanto, Johto, Hoenn, Sinnoh, Unova, Kalos, Alola, Galar, Paldea.", Formatting.RED); return 0; }
        PlayerLife l = of(p);
        int before = l.lives;
        if (!l.claimLeague(r.get())) {
            msg(c, "Ya completaste la Liga de " + r.get().display + ": la recompensa ya fue reclamada.", Formatting.YELLOW);
            return 0;
        }
        done(p);
        msg(c, "🏆 ¡Liga de " + r.get().display + " completada! Vidas: " + before + " → " + l.lives
                + " (máx. " + PlayerLife.MAX_LIVES + ").", Formatting.GOLD);
        return l.lives;
    }

    private static int adminLives(CommandContext<ServerCommandSource> c, int mode) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayerEntity t = EntityArgumentType.getPlayer(c, "jugador");
        int n = IntegerArgumentType.getInteger(c, "cantidad");
        PlayerLife l = of(t);
        int before = l.lives;
        switch (mode) { case 0 -> l.set(n); case 1 -> l.add(n); default -> l.remove(n); }
        done(t);
        msg(c, t.getGameProfile().getName() + ": " + before + " → " + l.lives + " vidas.", Formatting.GREEN);
        return l.lives;
    }

    private static int reset(CommandContext<ServerCommandSource> c) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayerEntity t = EntityArgumentType.getPlayer(c, "jugador");
        of(t).reset(); done(t);
        msg(c, t.getGameProfile().getName() + " reiniciado: 20 vidas y regiones completadas borradas.", Formatting.GREEN);
        return 1;
    }
}
