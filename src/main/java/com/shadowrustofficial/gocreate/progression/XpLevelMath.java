package com.shadowrustofficial.gocreate.progression;

import net.minecraft.server.level.ServerPlayer;
import java.util.Locale;

/** Minecraft's nonlinear XP curve, including the player's current progress within their level. */
public final class XpLevelMath {
    private XpLevelMath() {}

    public static long totalXpForLevel(int level) {
        long safe = Math.max(0, level);
        if (safe <= 16) return safe * safe + 6L * safe;
        if (safe <= 31) return (5L * safe * safe - 81L * safe + 720L) / 2L;
        return (9L * safe * safe - 325L * safe + 4440L) / 2L;
    }

    public static int xpNeededForNextLevel(int level) {
        int safe = Math.max(0, level);
        if (safe >= 30) return 112 + (safe - 30) * 9;
        if (safe >= 15) return 37 + (safe - 15) * 5;
        return 7 + safe * 2;
    }

    /** Current spendable XP points; unlike the cached totalExperience field this follows the live XP bar. */
    public static int currentTotalXp(ServerPlayer player) {
        if (player == null) return 0;
        long levelStart = totalXpForLevel(player.experienceLevel);
        long withinLevel = (long) Math.floor(
            Math.max(0.0f, Math.min(0.999999f, player.experienceProgress))
                * xpNeededForNextLevel(player.experienceLevel));
        return (int) Math.min(Integer.MAX_VALUE, levelStart + withinLevel);
    }

    public static double levelAtTotalXp(long totalXp) {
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

    public static double levelsLost(long currentTotalXp, int pointCost) {
        long before = Math.max(0, currentTotalXp);
        long after = Math.max(0, before - Math.max(0, pointCost));
        return Math.max(0.0, levelAtTotalXp(before) - levelAtTotalXp(after));
    }

    public static String formatLevelLoss(long currentTotalXp, int pointCost) {
        return String.format(Locale.ROOT, "%.1f", levelsLost(currentTotalXp, pointCost));
    }
}
