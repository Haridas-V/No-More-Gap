package fr.xerneas02.nomoregap.network;

import fr.xerneas02.nomoregap.block.entity.CompositeBlockEntity;
import fr.xerneas02.nomoregap.network.payload.AddPartPayload;
import fr.xerneas02.nomoregap.network.payload.RemovePartPayload;
import fr.xerneas02.nomoregap.network.payload.SyncCompositePayload;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Payload schemas are registered here. The client-to-server intents stay disabled:
 * the server remains authoritative and chooses the BlockState, mirroring the
 * upstream Fabric builds. Multiplayer synchronisation of composites uses the
 * vanilla block-entity update packet; {@link SyncCompositePayload} is available
 * for explicit full-cell resyncs.
 */
public final class NoMoreGapNetworking {
    private NoMoreGapNetworking() {}

    @SubscribeEvent
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToClient(SyncCompositePayload.TYPE, SyncCompositePayload.CODEC, NoMoreGapNetworking::handleSync);
        registrar.playToServer(AddPartPayload.TYPE, AddPartPayload.CODEC, (payload, context) -> { });
        registrar.playToServer(RemovePartPayload.TYPE, RemovePartPayload.CODEC, (payload, context) -> { });
    }

    private static void handleSync(SyncCompositePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player().level().getBlockEntity(payload.pos()) instanceof CompositeBlockEntity composite
                    && composite.revision() != payload.revision()) {
                composite.replaceParts(payload.parts());
            }
        });
    }
}
