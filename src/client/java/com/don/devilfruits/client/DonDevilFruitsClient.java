package com.don.devilfruits.client;

import com.don.devilfruits.content.Skills;
import com.don.devilfruits.net.Network;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

public class DonDevilFruitsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Keys.init();
        ClientPlayNetworking.registerGlobalReceiver(Network.Sync.TYPE,
                (payload, context) -> ClientState.accept(payload));
        ClientPlayNetworking.registerGlobalReceiver(Network.Play.TYPE,
                (payload, context) -> Animations.start(context.client(), payload));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            ClientState.clear();
            Animations.clear();
        });
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            ClientState.tick(client.isPaused());
            // noi tai leo tuong: di chuyen cua nguoi choi do client quyet dinh
            if (client.player != null && ClientState.data != null && client.player.horizontalCollision) {
                var kit = Skills.get(ClientState.data.fruit());
                if (kit != null && kit.passive().contains("climb")) {
                    var v = client.player.getDeltaMovement();
                    client.player.setDeltaMovement(v.x, client.player.isShiftKeyDown() ? 0 : 0.2, v.z);
                }
            }
        });
        HudRenderCallback.EVENT.register((graphics, delta) -> Hud.render(graphics));
    }
}
