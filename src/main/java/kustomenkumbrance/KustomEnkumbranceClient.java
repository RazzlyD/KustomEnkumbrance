package kustomenkumbrance;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class KustomEnkumbranceClient implements ClientModInitializer {
    public static int currentEncumbranceScore = 0;

    @Override
    public void onInitializeClient() {
        EncumbranceTooltip.register();
        EncumbranceHud.register();

        ClientPlayNetworking.registerGlobalReceiver(
                EncumbrancePayload.ID,
                (payload, context) -> {
                    context.client().execute(() -> {
                        currentEncumbranceScore = payload.score();
                    });
                }
        );
    }
}