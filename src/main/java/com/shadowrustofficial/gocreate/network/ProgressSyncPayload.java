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
    List<String> objectiveProgress,
    CivilisationData civilisation,
    ClientStateData clientState
) implements CustomPacketPayload {
    public static final Type<ProgressSyncPayload> TYPE =
        new Type<>(ResourceLocation.fromNamespaceAndPath("gocreate_civilisation", "progress_sync"));

    public record CivilisationData(int colonyId, int eraTier, List<String> completed, List<String> objectiveProgress) {
        public static final StreamCodec<ByteBuf, CivilisationData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, CivilisationData::colonyId,
            ByteBufCodecs.VAR_INT, CivilisationData::eraTier,
            ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), CivilisationData::completed,
            ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), CivilisationData::objectiveProgress,
            CivilisationData::new
        );
        public CivilisationData {
            completed = List.copyOf(completed);
            objectiveProgress = List.copyOf(objectiveProgress);
        }
        public static CivilisationData none() { return new CivilisationData(-1, 0, List.of(), List.of()); }
    }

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
        public static ContractData none() { return new ContractData("", false, false, false, 0, 0); }
    }

    public record ModuleData(int flags, boolean canManageConfig) {
        public static final StreamCodec<ByteBuf, ModuleData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ModuleData::flags,
            ByteBufCodecs.BOOL, ModuleData::canManageConfig,
            ModuleData::new
        );
        public boolean totalWarEnabled() { return (flags & 1) != 0; }
        public boolean militaryIntegrationEnabled() { return (flags & 2) != 0; }
        public boolean coreProgression() { return (flags & 4) != 0; }
        public boolean discovery() { return (flags & 8) != 0; }
        public boolean dailyContracts() { return (flags & 16) != 0; }
        public boolean manufacturing() { return (flags & 32) != 0; }
        public static ModuleData none() { return new ModuleData(60, false); }
    }

    public record ClaimData(int subLevels, long totalArea, int rank, String owner) {
        public static final StreamCodec<ByteBuf, ClaimData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ClaimData::subLevels,
            ByteBufCodecs.VAR_LONG, ClaimData::totalArea,
            ByteBufCodecs.VAR_INT, ClaimData::rank,
            ByteBufCodecs.STRING_UTF8, ClaimData::owner,
            ClaimData::new
        );
        public ClaimData { owner = owner == null ? "" : owner; }
        public static ClaimData none() { return new ClaimData(0, 0L, 0, ""); }
    }

    public record ClaimProductionData(ClaimData claims, List<String> machineProduction, List<String> colonyProduction) {
        public static final StreamCodec<ByteBuf, ClaimProductionData> STREAM_CODEC = StreamCodec.composite(
            ClaimData.STREAM_CODEC, ClaimProductionData::claims,
            ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), ClaimProductionData::machineProduction,
            ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), ClaimProductionData::colonyProduction,
            ClaimProductionData::new
        );
        public ClaimProductionData {
            claims = claims == null ? ClaimData.none() : claims;
            machineProduction = machineProduction == null ? List.of() : List.copyOf(machineProduction);
            colonyProduction = colonyProduction == null ? List.of() : List.copyOf(colonyProduction);
        }
    }

    public record ClientStateData(ContractData contract, ModuleData modules, List<String> availableQuests,
                                  List<String> nearbyResidents, ClaimData claims,
                                  List<String> machineProduction, List<String> colonyProduction) {
        public static final StreamCodec<ByteBuf, ClientStateData> STREAM_CODEC = StreamCodec.composite(
            ContractData.STREAM_CODEC, ClientStateData::contract,
            ModuleData.STREAM_CODEC, ClientStateData::modules,
            ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), ClientStateData::availableQuests,
            ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), ClientStateData::nearbyResidents,
            ClaimProductionData.STREAM_CODEC,
            state -> new ClaimProductionData(state.claims(), state.machineProduction(), state.colonyProduction()),
            (contract, modules, quests, residents, production) -> new ClientStateData(
                contract, modules, quests, residents, production.claims(),
                production.machineProduction(), production.colonyProduction())
        );
        public ClientStateData {
            contract = contract == null ? ContractData.none() : contract;
            modules = modules == null ? ModuleData.none() : modules;
            availableQuests = availableQuests == null ? List.of() : List.copyOf(availableQuests);
            nearbyResidents = nearbyResidents == null ? List.of() : List.copyOf(nearbyResidents);
            claims = claims == null ? ClaimData.none() : claims;
            machineProduction = machineProduction == null ? List.of() : List.copyOf(machineProduction);
            colonyProduction = colonyProduction == null ? List.of() : List.copyOf(colonyProduction);
        }
        public static ClientStateData none() {
            return new ClientStateData(ContractData.none(), ModuleData.none(), List.of(), List.of(),
                ClaimData.none(), List.of(), List.of());
        }
    }

    public static final StreamCodec<ByteBuf, ProgressSyncPayload> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT, ProgressSyncPayload::eraTier,
        ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), ProgressSyncPayload::completed,
        ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), ProgressSyncPayload::discoveries,
        ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), ProgressSyncPayload::objectiveProgress,
        CivilisationData.STREAM_CODEC, ProgressSyncPayload::civilisation,
        ClientStateData.STREAM_CODEC, ProgressSyncPayload::clientState,
        ProgressSyncPayload::new
    );

    public ProgressSyncPayload {
        completed = List.copyOf(completed);
        discoveries = List.copyOf(discoveries);
        objectiveProgress = List.copyOf(objectiveProgress);
        civilisation = civilisation == null ? CivilisationData.none() : civilisation;
        clientState = clientState == null ? ClientStateData.none() : clientState;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
