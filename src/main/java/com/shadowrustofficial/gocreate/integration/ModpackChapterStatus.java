package com.shadowrustofficial.gocreate.integration;

import com.shadowrustofficial.gocreate.progression.ObjectiveRegistry;
import com.shadowrustofficial.gocreate.progression.QuestContentRegistry;
import com.shadowrustofficial.gocreate.config.FrameworkConfig;
import net.neoforged.fml.ModList;

import java.util.*;
import java.util.stream.Collectors;

/** Reports chapter availability from the same dependency metadata used by the client UI and server validators. */
public final class ModpackChapterStatus {
    private ModpackChapterStatus() {}

    public static String report() {
        ObjectiveRegistry.bootstrapDefaults();
        Map<String, List<QuestContentRegistry.Details>> chapters = new LinkedHashMap<>();
        for (var entry : QuestContentRegistry.all()) {
            chapters.computeIfAbsent(entry.getValue().chapter(), ignored -> new ArrayList<>()).add(entry.getValue());
        }
        return chapters.entrySet().stream().map(entry -> {
            Set<String> missing = entry.getValue().stream()
                .flatMap(details -> details.requiredMods().stream())
                .filter(id -> !ModList.get().isLoaded(id))
                .collect(Collectors.toCollection(TreeSet::new));
            boolean anyAvailable = entry.getValue().stream().anyMatch(QuestContentRegistry::available);
            boolean moduleDisabled = entry.getValue().stream().allMatch(QuestContentRegistry.Details::totalWar)
                && (!FrameworkConfig.ENABLE_TOTAL_WAR.get() || !FrameworkConfig.ENABLE_MILITARY_INTEGRATION.get());
            String state = moduleDisabled ? "DISABLED"
                : missing.isEmpty() ? "AVAILABLE" : anyAvailable ? "PARTIAL" : "UNAVAILABLE";
            return entry.getKey() + "=" + state
                + (missing.isEmpty() ? "" : " (missing: " + String.join(",", missing) + ")");
        }).collect(Collectors.joining("; "));
    }

    public static boolean isAvailable(String chapterName) {
        ObjectiveRegistry.bootstrapDefaults();
        var chapterTasks = QuestContentRegistry.all().stream()
            .filter(entry -> entry.getValue().chapter().equals(chapterName))
            .map(Map.Entry::getValue).toList();
        if (chapterTasks.isEmpty()) return false;
        if (chapterTasks.stream().allMatch(QuestContentRegistry.Details::totalWar)
            && (!FrameworkConfig.ENABLE_TOTAL_WAR.get() || !FrameworkConfig.ENABLE_MILITARY_INTEGRATION.get())) return false;
        return chapterTasks.stream().anyMatch(QuestContentRegistry::available);
    }
}
