
package kustomenkumbrance;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record EncumbrancePayload(int score) implements CustomPayload {

    public static final Id<EncumbrancePayload> ID =
            new Id<>(Identifier.of("kustomenkumbrance", "encumbrance"));

    public static final PacketCodec<RegistryByteBuf, EncumbrancePayload> CODEC =
            PacketCodec.tuple(
                    PacketCodecs.VAR_INT,
                    EncumbrancePayload::score,
                    EncumbrancePayload::new
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
