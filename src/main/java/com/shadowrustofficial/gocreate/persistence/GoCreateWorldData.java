package com.shadowrustofficial.gocreate.persistence;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class GoCreateWorldData extends SavedData {
    private static final String DATA_NAME = "gocreate_civilisation_framework";
    public static final Factory<GoCreateWorldData> FACTORY =
            new Factory<>(GoCreateWorldData::new, GoCreateWorldData::load, DataFixTypes.LEVEL);

    private final Map<UUID, PlayerProgress> players = new HashMap<>();

    public GoCreateWorldData() {}

    public static GoCreateWorldData load(CompoundTag tag, HolderLookup.Provider registries) {
        GoCreateWorldData data = new GoCreateWorldData();
        ListTag playerList = tag.getList("Players", Tag.TAG_COMPOUND);
        for (int i = 0; i < playerList.size(); i++) {
            CompoundTag playerTag = playerList.getCompound(i);
            try {
                UUID id = playerTag.getUUID("UUID");
                PlayerProgress progress = new PlayerProgress(id);
                progress.setEraTier(playerTag.getInt("EraTier"));
                ListTag completed = playerTag.getList("CompletedObjectives", Tag.TAG_STRING);
                java.util.List<String> ids = new java.util.ArrayList<>();
                for (int j = 0; j < completed.size(); j++) ids.add(completed.getString(j));
                progress.loadCompleted(ids);
                data.players.put(id, progress);
            } catch (IllegalArgumentException ignored) {
                // Ignore malformed individual player records rather than corrupting the whole save.
            }
        }
        return data;
    }

    public PlayerProgress getOrCreate(UUID playerId) {
        return players.computeIfAbsent(playerId, PlayerProgress::new);
    }

    public void markDirtyData() {
        setDirty();
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag playerList = new ListTag();
        for (PlayerProgress progress : players.values()) {
            CompoundTag playerTag = new CompoundTag();
            playerTag.putUUID("UUID", progress.playerId());
            playerTag.putInt("EraTier", progress.eraTier());
            ListTag completed = new ListTag();
            progress.completedObjectives().forEach(id -> completed.add(StringTag.valueOf(id)));
            playerTag.put("CompletedObjectives", completed);
            playerList.add(playerTag);
        }
        tag.put("Players", playerList);
        return tag;
    }

    public static GoCreateWorldData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, DATA_NAME);
    }
}
