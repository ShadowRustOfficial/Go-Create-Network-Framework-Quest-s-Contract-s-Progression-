package com.shadowrustofficial.gocreate.persistence;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import java.util.*;

public final class GoCreateWorldData extends SavedData {
    private static final String NAME = "gocreate_civilisation_framework";
    public static final Factory<GoCreateWorldData> FACTORY =
        new Factory<>(GoCreateWorldData::new, GoCreateWorldData::load, DataFixTypes.LEVEL);
    private final Map<UUID, PlayerProgress> players = new HashMap<>();
    private final Map<String, Long> machineProduction = new HashMap<>();
    private final Map<Integer, Map<String, Long>> colonyMachineProduction = new HashMap<>();

    public GoCreateWorldData() {}

    public static GoCreateWorldData load(CompoundTag tag, HolderLookup.Provider regs) {
        GoCreateWorldData data = new GoCreateWorldData();
        ListTag list = tag.getList("Players", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag n = list.getCompound(i);
            try {
                UUID id = n.getUUID("UUID");
                PlayerProgress p = new PlayerProgress(id);
                p.setEraTier(n.getInt("EraTier"));
                ListTag objectives = n.getList("CompletedObjectives", Tag.TAG_STRING);
                List<String> completed = new ArrayList<>();
                for (int j = 0; j < objectives.size(); j++) completed.add(objectives.getString(j));
                p.loadCompleted(completed);
                ListTag discoveries = n.getList("Discoveries", Tag.TAG_STRING);
                List<String> found = new ArrayList<>();
                for (int j = 0; j < discoveries.size(); j++) found.add(discoveries.getString(j));
                p.loadDiscoveries(found);
                CompoundTag production = n.getCompound("Production");
                Map<String, Long> prod = new HashMap<>();
                for (String key : production.getAllKeys()) prod.put(key, production.getLong(key));
                p.loadProduction(prod);
                p.loadContract(n.getLong("ContractDay"), n.getString("ActiveContract"),
                    n.getBoolean("ContractComplete"), n.getBoolean("ContractAccepted"),
                    n.getBoolean("ContractDeclined"), n.getInt("ContractProgress"));
                data.players.put(id, p);
            } catch (IllegalArgumentException ignored) {}
        }

        CompoundTag global = tag.getCompound("MachineProduction");
        for (String key : global.getAllKeys()) data.machineProduction.put(key, global.getLong(key));
        ListTag colonyList = tag.getList("ColonyMachineProduction", Tag.TAG_COMPOUND);
        for (int i = 0; i < colonyList.size(); i++) {
            CompoundTag colony = colonyList.getCompound(i);
            CompoundTag items = colony.getCompound("Items");
            Map<String, Long> counts = new HashMap<>();
            for (String key : items.getAllKeys()) counts.put(key, items.getLong(key));
            data.colonyMachineProduction.put(colony.getInt("ColonyId"), counts);
        }
        return data;
    }

    public PlayerProgress getOrCreate(UUID id) {
        PlayerProgress p = players.get(id);
        if (p == null) {
            p = new PlayerProgress(id);
            players.put(id, p);
            setDirty();
        }
        return p;
    }

    public Collection<PlayerProgress> allPlayers() {
        return Collections.unmodifiableCollection(players.values());
    }

    public void recordMachineProduction(String itemId, int amount, Integer colonyId) {
        if (itemId == null || itemId.isBlank() || amount <= 0) return;
        machineProduction.merge(itemId, (long) amount, Long::sum);
        if (colonyId != null) colonyMachineProduction.computeIfAbsent(colonyId, ignored -> new HashMap<>())
            .merge(itemId, (long) amount, Long::sum);
        setDirty();
    }

    public long machineProduced(String itemId) { return machineProduction.getOrDefault(itemId, 0L); }
    public long colonyMachineProduced(int colonyId, String itemId) {
        return colonyMachineProduction.getOrDefault(colonyId, Map.of()).getOrDefault(itemId, 0L);
    }
    public Map<String, Long> colonyMachineProduction(int colonyId) {
        return Collections.unmodifiableMap(colonyMachineProduction.getOrDefault(colonyId, Map.of()));
    }
    public void markDirtyData() { setDirty(); }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider regs) {
        ListTag list = new ListTag();
        for (PlayerProgress p : players.values()) {
            CompoundTag n = new CompoundTag();
            n.putUUID("UUID", p.playerId());
            n.putInt("EraTier", p.eraTier());
            ListTag objectives = new ListTag();
            p.completedObjectives().forEach(id -> objectives.add(StringTag.valueOf(id)));
            n.put("CompletedObjectives", objectives);
            ListTag discoveries = new ListTag();
            p.discoveries().forEach(id -> discoveries.add(StringTag.valueOf(id)));
            n.put("Discoveries", discoveries);
            CompoundTag production = new CompoundTag();
            p.production().forEach(production::putLong);
            n.put("Production", production);
            n.putLong("ContractDay", p.contractDay());
            n.putString("ActiveContract", p.activeContract());
            n.putBoolean("ContractComplete", p.contractComplete());
            n.putBoolean("ContractAccepted", p.contractAccepted());
            n.putBoolean("ContractDeclined", p.contractDeclined());
            n.putInt("ContractProgress", p.contractProgress());
            list.add(n);
        }
        tag.put("Players", list);

        CompoundTag global = new CompoundTag();
        machineProduction.forEach(global::putLong);
        tag.put("MachineProduction", global);
        ListTag colonyList = new ListTag();
        for (Map.Entry<Integer, Map<String, Long>> entry : colonyMachineProduction.entrySet()) {
            CompoundTag colony = new CompoundTag();
            colony.putInt("ColonyId", entry.getKey());
            CompoundTag items = new CompoundTag();
            entry.getValue().forEach(items::putLong);
            colony.put("Items", items);
            colonyList.add(colony);
        }
        tag.put("ColonyMachineProduction", colonyList);
        return tag;
    }

    public static GoCreateWorldData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, NAME);
    }
}
