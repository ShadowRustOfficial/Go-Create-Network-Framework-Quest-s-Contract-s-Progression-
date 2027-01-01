package com.shadowrustofficial.gocreate.integration.minecolonies;

import com.minecolonies.api.colony.IColony;
import com.minecolonies.api.colony.IColonyManager;
import com.minecolonies.api.colony.permissions.Action;
import com.shadowrustofficial.gocreate.contracts.DailyContractService;
import com.shadowrustofficial.gocreate.network.ProgressSyncService;
import com.shadowrustofficial.gocreate.persistence.CivilisationProgress;
import com.shadowrustofficial.gocreate.persistence.GoCreateWorldData;
import com.shadowrustofficial.gocreate.progression.ObjectiveDefinition;
import com.shadowrustofficial.gocreate.progression.ObjectiveRegistry;
import com.shadowrustofficial.gocreate.progression.ObjectiveService;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import java.util.Optional;

/** Read-only adapter against MineColonies 1.1.1448's 1.21.1 public API. */
public final class MineColoniesBridge {
    private MineColoniesBridge() {}

    public static Optional<ColonySnapshot> findOwnedColony(ServerPlayer player) {
        IColony colony = IColonyManager.getInstance().getIColonyByOwner(player.server.overworld(), player);
        return Optional.ofNullable(colony).map(MineColoniesBridge::snapshot);
    }

    public static Optional<ColonySnapshot> findColonyAt(ServerLevel level, BlockPos pos) {
        IColony colony = IColonyManager.getInstance().getColonyByPosFromWorld(level, pos);
        return Optional.ofNullable(colony).map(MineColoniesBridge::snapshot);
    }

    /** Owners have access anywhere; colony members need MineColonies PLACE_BLOCKS permission in that colony. */
    public static Optional<ColonySnapshot> findAccessibleColony(ServerPlayer player) {
        Optional<ColonySnapshot> owned = findOwnedColony(player);
        if (owned.isPresent()) return owned;
        IColony current = IColonyManager.getInstance()
            .getColonyByPosFromWorld(player.serverLevel(), player.blockPosition());
        if (current == null || !current.getPermissions().hasPermission(player, Action.PLACE_BLOCKS)) {
            return Optional.empty();
        }
        return Optional.of(snapshot(current));
    }

    public static boolean canContributeToColony(ServerPlayer player) {
        return findAccessibleColony(player).isPresent();
    }

    public static boolean isInsideColony(ServerLevel level, BlockPos pos) {
        IColony colony = IColonyManager.getInstance().getColonyByPosFromWorld(level, pos);
        return colony != null && colony.isCoordInColony(level, pos);
    }

    /** Updates shared colony milestones and mirrors shared industrial progress to the colony owner. */
    public static boolean refreshProgress(ServerPlayer player) {
        Optional<ColonySnapshot> owned = findOwnedColony(player);
        Optional<ColonySnapshot> colony = findAccessibleColony(player);
        if (colony.isEmpty()) return false;
        if (owned.isPresent()) {
            com.shadowrustofficial.gocreate.event.QuestProgressEvents.recordColonyExists(player);
        }

        GoCreateWorldData data = GoCreateWorldData.get(player.server);
        CivilisationProgress civilisation = data.getOrCreateCivilisation(colony.get().colonyId());
        ObjectiveService.completeCivilisation(data, civilisation, "gocreate.t0.first_steps");

        var personal = data.getOrCreate(player.getUUID());
        if (personal.isComplete("gocreate.t0.explore_surroundings")) {
            ObjectiveService.completeCivilisation(data, civilisation, "gocreate.t0.explore_surroundings");
        }

        boolean sharedCompleted = false;
        if (civilisation.isComplete("gocreate.t0.explore_surroundings")) {
            sharedCompleted = ObjectiveService.completeCivilisation(data, civilisation,
                "gocreate.t1.establish_settlement").completed();
        }
        if (civilisation.isComplete("gocreate.t1.establish_settlement")) {
            DailyContractService.recordProgress(player, "colony", 1);
        }

        boolean personalCompleted = false;
        boolean personalProgressChanged = false;
        if (owned.isPresent()) {
            if (personal.isComplete("gocreate.t0.explore_surroundings")) {
                personalCompleted |= ObjectiveService.completeWithReward(data, player,
                    "gocreate.t1.establish_settlement").completed();
            }

            ObjectiveDefinition industry = ObjectiveRegistry.get("gocreate.t2.begin_industry").orElseThrow();
            ObjectiveDefinition advanced = ObjectiveRegistry.get("gocreate.t3.advanced_industry").orElseThrow();

            if (!personal.isComplete(industry.id())
                && personal.objectiveProgress(industry.id()) != civilisation.objectiveProgress(industry.id())) {
                personal.setObjectiveProgress(industry.id(),
                    civilisation.objectiveProgress(industry.id()), industry.targetCount());
                personalProgressChanged = true;
            }
            if (!personal.isComplete(advanced.id())
                && personal.objectiveProgress(advanced.id()) != civilisation.objectiveProgress(advanced.id())) {
                personal.setObjectiveProgress(advanced.id(),
                    civilisation.objectiveProgress(advanced.id()), advanced.targetCount());
                personalProgressChanged = true;
            }

            if (civilisation.isComplete(industry.id()) && personal.isComplete("gocreate.t1.establish_settlement")) {
                personalCompleted |= ObjectiveService.completeWithReward(data, player, industry.id()).completed();
            }
            if (civilisation.isComplete(advanced.id()) && personal.isComplete(industry.id())) {
                personalCompleted |= ObjectiveService.completeWithReward(data, player, advanced.id()).completed();
            }
        }

        if (personalProgressChanged) data.markDirtyData();
        // Called on a throttled server tick; sync the shared colony snapshot for members and owners.
        ProgressSyncService.sync(player);
        return sharedCompleted || personalCompleted || personalProgressChanged;
    }

    private static ColonySnapshot snapshot(IColony colony) {
        return new ColonySnapshot(colony.getID(), colony.getName(), colony.getCenter().immutable(),
            colony.getDimension().location().toString());
    }

    public record ColonySnapshot(int colonyId, String name, BlockPos center, String dimension) {}
}
