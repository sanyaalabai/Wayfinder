package dev.nitron.wayfinder.networking.c2s;

import dev.nitron.wayfinder.Wayfinder;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record SignalScopeSyncC2SPayload(float gain, int frequency) implements CustomPayload {
    public static final Identifier SIGNAL_SCOPE_SYNC_PAYLOAD = Identifier.of(Wayfinder.MOD_ID, "signal_scope_sync_payload");
    public static final Id<SignalScopeSyncC2SPayload> ID = new Id<>(SIGNAL_SCOPE_SYNC_PAYLOAD);

    public static final PacketCodec<RegistryByteBuf, SignalScopeSyncC2SPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.FLOAT, SignalScopeSyncC2SPayload::gain,
            PacketCodecs.VAR_INT, SignalScopeSyncC2SPayload::frequency,
            SignalScopeSyncC2SPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
