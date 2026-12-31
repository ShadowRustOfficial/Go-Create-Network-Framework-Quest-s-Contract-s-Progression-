package com.shadowrustofficial.gocreate.integration;

import net.neoforged.fml.ModList;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Runtime availability for the Server Test 2027 content chapters.
 *
 * This class deliberately uses mod IDs only: optional addons never become hard
 * class-loading dependencies of the framework. A chapter is available only
 * when every required mod ID for that chapter is loaded.
 */
public final class ModpackChapterStatus {
    private ModpackChapterStatus() {}

    private record Chapter(String name, List<String> requiredMods) {}

    private static final List<Chapter> CHAPTERS = List.of(
        new Chapter("MineColonies settlement", List.of("minecolonies")),
        new Chapter("MCA residents", List.of("mca")),
        new Chapter("MCA-MineColonies bridge", List.of("mca", "minecolonies", "mcaminecolonies")),
        new Chapter("Create foundations", List.of("create")),
        new Chapter("Heavy industry", List.of("create", "tfmg")),
        new Chapter("Diesel generators", List.of("createdieselgenerators")),
        new Chapter("Liquid fuel", List.of("createliquidfuel")),
        new Chapter("Create resource generators", List.of("createcobblestone")),
        new Chapter("Bulk processing", List.of("create_dragons_plus")),
        new Chapter("Electrical engineering", List.of("create_new_age")),
        new Chapter("Railways", List.of("railways", "createrailwaysnavigator")),
        new Chapter("Hypertube transit", List.of("create_hypertube")),
        new Chapter("Mobile packages", List.of("create_mobile_packages")),
        new Chapter("Power loaders", List.of("create_power_loader")),
        new Chapter("Steam railway physics", List.of("loconautics", "railways", "sable", "simulated")),
        new Chapter("Loconautics trains", List.of("loconautics", "sable", "simulated")),
        new Chapter("Aeronautics", List.of("aeronautics_bundled", "sable", "simulated")),
        new Chapter("Aeroworks flight controls", List.of("aeroworks", "aeronautics_bundled")),
        new Chapter("Simulated thrusters", List.of("create_simulated_thrusters", "aeronautics_bundled")),
        new Chapter("Riftborne", List.of("create_riftborne", "aeronautics_bundled", "dimensional_sable")),
        new Chapter("WarZone drones", List.of("warzonedrones")),
        new Chapter("Jetstream flight", List.of("createjetstreams", "aeronautics_bundled", "sable")),
        new Chapter("Deep Seas", List.of("create_submarine", "aeronautics_bundled", "sable", "simulated")),
        new Chapter("Cosmonautics", List.of("rocketnautics", "aeronautics_bundled", "dimensional_sable")),
        new Chapter("Artillery engineering", List.of("createbigcannons", "ritchiesprojectilelib")),
        new Chapter("CBC enhanced shells", List.of("createbigcannons", "cbc_enhanced_shells")),
        new Chapter("TaCZ equipment", List.of("tacz")),
        new Chapter("Simple Enemy", List.of("simpleenemymod")),
        new Chapter("Combined Arms", List.of("tacz_sewv", "superbwarfare")),
        new Chapter("Faction governance", List.of("factionfriction")),
        new Chapter("Claims and parties", List.of("openpartiesandclaims")),
        new Chapter("Kaleidoscope cooking", List.of("kaleidoscope_cookery")),
        new Chapter("Create commerce", List.of("numismatics", "trading_floor", "create_winery")),
        new Chapter("Undead nights", List.of("undeadnights")),
        new Chapter("Hands-On cooking", List.of("handson_delight", "farmersdelight")),
        new Chapter("Hands-On fishing", List.of("handson_fishing")),
        new Chapter("Waystones travel", List.of("waystones")),
        new Chapter("Tempad travel", List.of("tempad", "kotlinforforge")),
        new Chapter("Ancient structures", List.of("ancientstructures")),
        new Chapter("Integrated dungeons", List.of("idas")),
        new Chapter("Storage systems", List.of("sophisticatedbackpacks", "sophisticatedstorage")),
        new Chapter("Construction and decoration", List.of("quark", "blocksyouneed_luna", "rechiseled"))
    );

    public static String report() {
        return CHAPTERS.stream().map(chapter -> {
            List<String> missing = chapter.requiredMods().stream()
                .filter(id -> !ModList.get().isLoaded(id)).toList();
            return chapter.name() + "=" + (missing.isEmpty() ? "AVAILABLE" : "MISSING[" + String.join(",", missing) + "]");
        }).collect(Collectors.joining("; "));
    }

    public static boolean isAvailable(String chapterName) {
        return CHAPTERS.stream().filter(chapter -> chapter.name().equals(chapterName))
            .findFirst().map(chapter -> chapter.requiredMods().stream().allMatch(id -> ModList.get().isLoaded(id)))
            .orElse(false);
    }
}
