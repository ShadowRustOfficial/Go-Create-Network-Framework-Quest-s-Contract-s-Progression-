package com.shadowrustofficial.gocreate.network;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class FrameworkNetwork {
    private FrameworkNetwork() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("3");
        registrar.playToClient(ProgressSyncPayload.TYPE, ProgressSyncPayload.STREAM_CODEC,
            (payload, context) -> context.enqueueWork(() -> ProgressSyncCache.apply(payload)));
        registrar.playToServer(ContractActionPayload.TYPE, ContractActionPayload.STREAM_CODEC,
            ContractActionPayload::handle);
        registrar.playToServer(ConfigActionPayload.TYPE, ConfigActionPayload.STREAM_CODEC,
            ConfigActionPayload::handle);
    }
}