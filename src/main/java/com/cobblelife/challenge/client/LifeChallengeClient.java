package com.cobblelife.challenge.client;

import com.cobblelife.challenge.net.SyncPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

public class LifeChallengeClient implements ClientModInitializer {
    private static SyncPayload data = null;

    private static final Identifier EMPTY = Identifier.ofVanilla("hud/heart/container");
    private static final Identifier FULL = Identifier.ofVanilla("hud/heart/full");
    private static final Identifier HALF = Identifier.ofVanilla("hud/heart/half");

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(SyncPayload.ID, (p, ctx) -> ctx.client().execute(() -> data = p));
        ClientPlayConnectionEvents.DISCONNECT.register((h, c) -> data = null);
        HudRenderCallback.EVENT.register(LifeChallengeClient::render);
    }

        private static void render(DrawContext g, net.minecraft.client.render.RenderTickCounter tick) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (data == null || mc.options.hudHidden || mc.getDebugHud().shouldShowDebugHud()) return;
        boolean dead = data.lives() <= 0;
        String name = data.name();
        String lives = dead ? "0 / " + data.max() + " VIDAS — SIN VIDAS" : data.lives() + " / " + data.max() + " VIDAS";
        String region = "REGIÓN: " + data.region().toUpperCase(java.util.Locale.ROOT);
        int hearts = data.max() / 2;
        int blockW = Math.max(hearts * 9, Math.max(mc.textRenderer.getWidth(name),
                Math.max(mc.textRenderer.getWidth(lives), mc.textRenderer.getWidth(region))));
        int x = g.getScaledWindowWidth() - blockW - 6;
        int y = 212; // <- altura: subí o bajá este número para ajustar respecto al mapa
        g.drawTextWithShadow(mc.textRenderer, name, x, y, 0xFFFFFF);
        y += 11;
        for (int i = 0; i < hearts; i++) {
            int hx = x + i * 9;
            g.drawGuiTexture(EMPTY, hx, y, 9, 9);
            int rest = data.lives() - i * 2;
            if (rest >= 2) g.drawGuiTexture(FULL, hx, y, 9, 9);
            else if (rest == 1) g.drawGuiTexture(HALF, hx, y, 9, 9);
        }
        y += 11;
        g.drawTextWithShadow(mc.textRenderer, lives, x, y, dead ? 0xFF4040 : 0xFFFFFF);
        y += 11;
        g.drawTextWithShadow(mc.textRenderer, region, x, y, 0xFFD060);
    }
}
