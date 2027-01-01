package com.shadowrustofficial.gocreate.network;

import com.shadowrustofficial.gocreate.config.FrameworkConfig;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ConfigActionPayload(String key, boolean enabled) implements CustomPacketPayload {
    public static final Type<ConfigActionPayload> TYPE =
        new Type<>(ResourceLocation.fromNamespaceAndPath("gocreate_civilisation", "config_action"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ConfigActionPayload> STREAM_CODEC =
        StreamCodec.of((buf, payload) -> { buf.writeUtf(payload.key(), 64); buf.writeBoolean(payload.enabled()); },
            buf -> new ConfigActionPayload(buf.readUtf(64), buf.readBoolean()));

    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void handle(ConfigActionPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            if (!player.hasPermissions(2)) {
                player.sendSystemMessage(net.minecraft.network.chat.Component.literal("You need operator permission to change framework settings."));
                return;
            }
            var value = switch (payload.key()) {
                case "coreProgression" -> FrameworkConfig.ENABLE_CORE_PROGRESSION;
                case "discovery" -> FrameworkConfig.ENABLE_DISCOVERY;
                case "dailyContracts" -> FrameworkConfig.ENABLE_DAILY_CONTRACTS;
                case "manufacturing" -> FrameworkConfig.ENABLE_MANUFACTURING;
                case "totalWarAndDomination" -> FrameworkConfig.ENABLE_TOTAL_WAR;
                case "militaryIntegrations" -> FrameworkConfig.ENABLE_MILITARY_INTEGRATION;
                default -> null;
            };
            if (value == null) {
                player.sendSystemMessage(net.minecraft.network.chat.Component.literal("Unknown framework setting."));
                return;
            }
            value.set(payload.enabled());
            FrameworkConfig.SPEC.save();
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                "Framework setting " + payload.key() + " set to " + payload.enabled() + "."));
            com.shadowrustofficial.gocreate.network.ProgressSyncService.sync(player);
        });
    }
}
