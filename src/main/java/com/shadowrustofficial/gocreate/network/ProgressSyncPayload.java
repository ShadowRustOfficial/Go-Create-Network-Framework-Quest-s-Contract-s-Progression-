package com.shadowrustofficial.gocreate.network;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import io.netty.buffer.ByteBuf;
import java.util.List;

public record ProgressSyncPayload(
    int eraTier,
    List<String> completed,
    List<String> discoveries,
    ContractData contract
) implements CustomPacketPayload {
    public static final Type<ProgressSyncPayload> TYPE =
        new Type<>(ResourceLocation.fromNamespaceAndPath("gocreate_civilisation", "progress_sync"));

    public record ContractData(String id, boolean complete, boolean accepted, boolean declined, int progress, int target) {
        public static final StreamCodec<ByteBuf, ContractData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, ContractData::id,
            ByteBufCodecs.BOOL, ContractData::complete,
            ByteBufCodecs.BOOL, ContractData::accepted,
            ByteBufCodecs.BOOL, ContractData::declined,
            ByteBufCodecs.VAR_INT, ContractData::progress,
            ByteBufCodecs.VAR_INT, ContractData::target,
            ContractData::new
        );
        public ContractData { id = id == null ? "" : id; }
    }

    public static final StreamCodec<ByteBuf, ProgressSyncPayload> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT, ProgressSyncPayload::eraTier,
        ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), ProgressSyncPayload::completed,
        ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), ProgressSyncPayload::discoveries,
        ContractData.STREAM_CODEC, ProgressSyncPayload::contract,
        ProgressSyncPayload::new
    );

    public ProgressSyncPayload {
        completed = List.copyOf(completed);
        discoveries = List.copyOf(discoveries);
        contract = contract == null ? new ContractData("", false, false, false, 0, 0) : contract;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
