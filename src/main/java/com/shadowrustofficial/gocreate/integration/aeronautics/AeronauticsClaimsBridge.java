package com.shadowrustofficial.gocreate.integration.aeronautics;

import com.google.gson.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import java.nio.file.*;
import java.util.*;

/**
 * Optional, command/export based bridge to Create Aeronautics: Claims (Mapter).
 * Mirrors the proven Player Dominance integration: request the claimed-sublevel
 * dump, then aggregate active claims by owner UUID.
 */
public final class AeronauticsClaimsBridge {
    public record ClaimSummary(String owner, UUID ownerUuid, int subLevelCount, long totalSize) {}
    private static volatile Map<UUID, ClaimSummary> summaries = Map.of();
    private static volatile List<ClaimSummary> leaderboard = List.of();
    private static long lastRefresh = Long.MIN_VALUE;
    private static boolean warned;
    private static final long REFRESH_INTERVAL_TICKS = 1200L;
    private AeronauticsClaimsBridge() {}

    public static boolean isLoaded() {
        var mods = net.neoforged.fml.ModList.get();
        return mods.isLoaded("aeronautics_claims") || mods.isLoaded("aeronauticsclaims")
            || mods.isLoaded("aeroclaims");
    }

    public static void refreshIfDue(MinecraftServer server) {
        if (server == null || !isLoaded()) return;
        long now = server.overworld().getGameTime();
        if (lastRefresh != Long.MIN_VALUE && now - lastRefresh < REFRESH_INTERVAL_TICKS) return;
        lastRefresh = now;
        try {
            server.getCommands().performPrefixedCommand(
                server.createCommandSourceStack().withSuppressedOutput(),
                "aeroclaims sublevels claimed dump");
            Path dump = server.getWorldPath(LevelResource.ROOT).resolve("aeroclaims/claimed_sublevels.json");
            if (!Files.isRegularFile(dump)) {
                if (!warned) {
                    warned = true;
                    server.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                        "[Go Create] Aeronautics Claims export not found: " + dump));
                }
                return;
            }
            List<JsonObject> entries = extractEntries(JsonParser.parseString(Files.readString(dump)));
            Map<UUID, ClaimSummary> totals = new HashMap<>();
            boolean recognised = false;
            for (JsonObject entry : entries) {
                if (entry.has("active") && !entry.get("active").getAsBoolean()) continue;
                String owner = firstString(entry, "owner", "ownerName", "nickname", "player", "playerName");
                UUID uuid = firstUuid(entry, "ownerUuid", "owner_uuid", "ownerId");
                if (owner == null && uuid == null) continue;
                UUID key = uuid != null ? uuid : UUID.nameUUIDFromBytes(owner.getBytes(java.nio.charset.StandardCharsets.UTF_8));
                long size = firstLong(entry, "blocksUsed", "size", "blocks", "blockCount", "claimSize");
                ClaimSummary previous = totals.get(key);
                totals.put(key, new ClaimSummary(owner != null ? owner : previous == null ? "Unknown" : previous.owner(),
                    key, previous == null ? 1 : previous.subLevelCount() + 1,
                    size + (previous == null ? 0 : previous.totalSize())));
                recognised = true;
            }
            if (!entries.isEmpty() && !recognised && !warned) {
                warned = true;
                server.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                    "[Go Create] Aeronautics Claims export schema was not recognised; claim statistics are hidden."));
                return;
            }
            List<ClaimSummary> sorted = new ArrayList<>(totals.values());
            sorted.sort(Comparator.comparingInt(ClaimSummary::subLevelCount).reversed()
                .thenComparing(Comparator.comparingLong(ClaimSummary::totalSize).reversed()));
            summaries = Map.copyOf(totals);
            leaderboard = List.copyOf(sorted);
            warned = false;
        } catch (Exception exception) {
            if (!warned) {
                warned = true;
                server.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                    "[Go Create] Aeronautics Claims sync failed: " + exception.getMessage()));
            }
        }
    }

    public static ClaimSummary forPlayer(UUID playerId) {
        return summaries.getOrDefault(playerId, new ClaimSummary("", playerId, 0, 0));
    }
    public static int rank(UUID playerId) {
        ClaimSummary summary = summaries.get(playerId);
        if (summary == null || summary.subLevelCount() == 0) return 0;
        for (int i = 0; i < leaderboard.size(); i++)
            if (playerId.equals(leaderboard.get(i).ownerUuid())) return i + 1;
        return 0;
    }
    public static List<ClaimSummary> leaderboard() { return leaderboard; }

    private static List<JsonObject> extractEntries(JsonElement root) {
        List<JsonObject> result = new ArrayList<>();
        if (root == null || root.isJsonNull()) return result;
        if (root.isJsonArray()) {
            for (JsonElement value : root.getAsJsonArray()) if (value.isJsonObject()) result.add(value.getAsJsonObject());
            return result;
        }
        if (!root.isJsonObject()) return result;
        JsonObject object = root.getAsJsonObject();
        for (String key : List.of("sublevels", "subLevels", "subLevelList", "claims", "data", "entries")) {
            JsonElement value = object.get(key);
            if (value != null && value.isJsonArray()) {
                for (JsonElement item : value.getAsJsonArray()) if (item.isJsonObject()) result.add(item.getAsJsonObject());
                return result;
            }
        }
        for (var entry : object.entrySet()) if (entry.getValue().isJsonObject()) result.add(entry.getValue().getAsJsonObject());
        return result;
    }
    private static String firstString(JsonObject object, String... keys) {
        for (String key : keys) try {
            JsonElement value = object.get(key);
            if (value != null && !value.isJsonNull()) return value.getAsString();
        } catch (RuntimeException ignored) {}
        return null;
    }
    private static UUID firstUuid(JsonObject object, String... keys) {
        String value = firstString(object, keys);
        try { return value == null ? null : UUID.fromString(value); }
        catch (IllegalArgumentException ignored) { return null; }
    }
    private static long firstLong(JsonObject object, String... keys) {
        for (String key : keys) try {
            JsonElement value = object.get(key);
            if (value != null && !value.isJsonNull()) return value.getAsLong();
        } catch (RuntimeException ignored) {}
        return 0L;
    }
}
