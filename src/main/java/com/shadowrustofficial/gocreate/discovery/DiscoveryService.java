package com.shadowrustofficial.gocreate.discovery;

import com.shadowrustofficial.gocreate.contracts.DailyContractService;
import com.shadowrustofficial.gocreate.config.FrameworkConfig;
import com.shadowrustofficial.gocreate.integration.minecolonies.MineColoniesBridge;
import com.shadowrustofficial.gocreate.network.ProgressSyncService;
import com.shadowrustofficial.gocreate.persistence.CivilisationProgress;
import com.shadowrustofficial.gocreate.persistence.GoCreateWorldData;
import com.shadowrustofficial.gocreate.persistence.PlayerProgress;
import com.shadowrustofficial.gocreate.progression.ObjectiveService;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.neoforged.fml.ModList;

public final class DiscoveryService {
    private DiscoveryService() {}

    /** Structure/location adapters must validate the discovery server-side before calling. */
    public static boolean discover(ServerPlayer player, ResourceLocation id, String displayName) {
        if (player == null || player.level().isClientSide() || !FrameworkConfig.ENABLE_DISCOVERY.get()) return false;
        GoCreateWorldData data = GoCreateWorldData.get(player.server);
        PlayerProgress progress = data.getOrCreate(player.getUUID());
        if (!progress.discover(id.toString())) return false;
        data.markDirtyData();
        com.shadowrustofficial.gocreate.event.QuestProgressEvents.recordDiscovery(player, id.getNamespace());

        // Present discoveries as a styled vanilla title overlay rather than chat spam.
        player.connection.send(new ClientboundSetTitlesAnimationPacket(10, 65, 20));
        player.connection.send(new ClientboundSetTitleTextPacket(
            Component.literal("✦  DISCOVERY UNLOCKED  ✦")
                .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)));
        player.connection.send(new ClientboundSetSubtitleTextPacket(
            Component.literal(displayName == null || displayName.isBlank() ? "Unknown Location" : displayName)
                .withStyle(ChatFormatting.AQUA, ChatFormatting.ITALIC)));
        player.playNotifySound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 0.8f, 1.1f);
        DailyContractService.recordProgress(player, "discovery", 1);
        if (FrameworkConfig.ENABLE_CORE_PROGRESSION.get()) {
            ObjectiveService.addProgress(data, player, "gocreate.t0.explore_surroundings", 1);
            ObjectiveService.addProgress(data, player, "gocreate.optional.explorer", 1);
        }

        if (FrameworkConfig.ENABLE_CORE_PROGRESSION.get() && ModList.get().isLoaded("minecolonies")) {
            MineColoniesBridge.findAccessibleColony(player).ifPresent(colony -> {
                CivilisationProgress civilisation = data.getOrCreateCivilisation(colony.colonyId());
                civilisation.discover(id.toString());
                ObjectiveService.completeCivilisation(data, civilisation, "gocreate.t0.first_steps");
                ObjectiveService.addCivilisationProgress(data, civilisation,
                    "gocreate.t0.explore_surroundings", 1);
                data.markDirtyData();
            });
        }

        ProgressSyncService.sync(player);
        return true;
    }
}
