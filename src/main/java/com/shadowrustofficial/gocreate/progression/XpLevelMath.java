package com.shadowrustofficial.gocreate.progression;

import java.util.Locale;

/** Minecraft's nonlinear total-XP curve, used to show the approximate level impact of a point cost. */
public final class XpLevelMath {
    private XpLevelMath() {}

    public static long totalXpForLevel(int level) {
        long safe = Math.max(0, level);
        if (safe <= 16) return safe * safe + 6L * safe;
        if (safe <= 31) return (5L * safe * safe - 81L * safe + 720L) / 2L;
        return (9L * safe * safe - 325L * safe + 4440L) / 2L;
    }

    public static double levelAtTotalXp(int totalXp) {
        long xp = Math.max(0, totalXp);
        int low = 0, high = 100_000;
        while (low + 1 < high) {
            int middle = low + (high - low) / 2;
            if (totalXpForLevel(middle) <= xp) low = middle;
            else high = middle;
        }
        long start = totalXpForLevel(low);
        long next = totalXpForLevel(low + 1);
        return low + (xp - start) / (double) Math.max(1L, next - start);
    }

    public static double levelsLost(int currentTotalXp, int pointCost) {
        int before = Math.max(0, currentTotalXp);
        int after = Math.max(0, before - Math.max(0, pointCost));
        return Math.max(0.0, levelAtTotalXp(before) - levelAtTotalXp(after));
    }

    public static String formatLevelLoss(int currentTotalXp, int pointCost) {
        return String.format(Locale.ROOT, "%.1f", levelsLost(currentTotalXp, pointCost));
    }
}
