package kustomenkumbrance;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

public class EncumbranceNetworking {

    public static void register() {
        PayloadTypeRegistry.playS2C().register(
                EncumbrancePayload.ID,
                EncumbrancePayload.CODEC
        );
    }
}
