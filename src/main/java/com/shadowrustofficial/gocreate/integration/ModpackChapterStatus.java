package com.shadowrustofficial.gocreate.integration;

import com.shadowrustofficial.gocreate.config.FrameworkConfig;
import com.shadowrustofficial.gocreate.progression.ObjectiveRegistry;
import com.shadowrustofficial.gocreate.progression.QuestContentRegistry;
import net.neoforged.fml.ModList;

import java.util.*;
import java.util.stream.Collectors;

/** Reports chapter availability from the same dependency and module gates used by the quest UI and validators. */
public final class ModpackChapterStatus {
    private ModpackChapterStatus() {}

    public static String report() {
        ObjectiveRegistry.bootstrapDefaults();
        Map<String, List<Map.Entry<String, QuestContentRegistry.Details>>> chapters = new LinkedHashMap<>();
        for (var entry : QuestContentRegistry.all()) {
            chapters.computeIfAbsent(entry.getValue().chapter(), ignored -> new ArrayList<>()).add(entry);
        }
        return chapters.entrySet().stream().map(entry -> {
            Set<String> missing = entry.getValue().stream()
                .flatMap(item -> item.getValue().requiredMods().stream())
                .filter(id -> !ModList.get().isLoaded(id))
                .collect(Collectors.toCollection(TreeSet::new));
            boolean anyAvailable = entry.getValue().stream().anyMatch(ModpackChapterStatus::isQuestEnabled);
            boolean anyDisabled = entry.getValue().stream().anyMatch(item ->
                (item.getValue().totalWar() && !FrameworkConfig.ENABLE_TOTAL_WAR.get())
                    || (QuestContentRegistry.requiresMilitaryIntegration(item.getKey())
                        && !FrameworkConfig.ENABLE_MILITARY_INTEGRATION.get()));
            String state = anyAvailable
                ? (!missing.isEmpty() || anyDisabled ? "PARTIAL" : "AVAILABLE")
                : anyDisabled ? "DISABLED" : "UNAVAILABLE";
            return entry.getKey() + "=" + state
                + (missing.isEmpty() ? "" : " (missing: " + String.join(",", missing) + ")");
        }).collect(Collectors.joining("; "));
    }

    private static boolean isQuestEnabled(Map.Entry<String, QuestContentRegistry.Details> entry) {
        QuestContentRegistry.Details details = entry.getValue();
        return QuestContentRegistry.available(details)
            && (!details.totalWar() || FrameworkConfig.ENABLE_TOTAL_WAR.get())
            && (!QuestContentRegistry.requiresMilitaryIntegration(entry.getKey())
                || FrameworkConfig.ENABLE_MILITARY_INTEGRATION.get());
    }

    public static boolean isAvailable(String chapterName) {
        ObjectiveRegistry.bootstrapDefaults();
        return QuestContentRegistry.all().stream()
            .filter(entry -> entry.getValue().chapter().equals(chapterName))
            .anyMatch(ModpackChapterStatus::isQuestEnabled);
    }
}
