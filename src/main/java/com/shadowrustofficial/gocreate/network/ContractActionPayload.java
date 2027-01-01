package com.shadowrustofficial.gocreate.network;

import com.shadowrustofficial.gocreate.contracts.DailyContractService;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import io.netty.buffer.ByteBuf;

/**
 * Explicit client-to-server actions for the trader message interface.
 * All contract state changes are validated and persisted by the server.
 */
public record ContractActionPayload(Action action) implements CustomPacketPayload {
    public enum Action {
        ACCEPT, DECLINE, DELIVER
    }

    public static final Type<ContractActionPayload> TYPE =
        new Type<>(ResourceLocation.fromNamespaceAndPath("gocreate_civilisation", "contract_action"));

    public static final StreamCodec<ByteBuf, ContractActionPayload> STREAM_CODEC =
        StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            payload -> payload.action().ordinal(),
            ordinal -> new ContractActionPayload(Action.values()[Math.max(0,
                Math.min(Action.values().length - 1, ordinal))])
        );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ContractActionPayload payload,
                              net.neoforged.neoforge.network.handling.IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            boolean success = switch (payload.action()) {
                case ACCEPT -> {
                    DailyContractService.issueIfDue(player);
                    yield DailyContractService.accept(player);
                }
                case DECLINE -> {
                    DailyContractService.issueIfDue(player);
                    yield DailyContractService.decline(player);
                }
                case DELIVER -> DailyContractService.deliverItems(player);
            };
            if (!success) {
                player.sendSystemMessage(Component.literal(switch (payload.action()) {
                    case ACCEPT -> "This offer is no longer available. Reopen Messages to refresh it.";
                    case DECLINE -> "This offer can no longer be declined.";
                    case DELIVER -> "The delivery could not be completed. Check the required goods and contract status.";
                }));
            }
            ProgressSyncService.sync(player);
        });
    }
}