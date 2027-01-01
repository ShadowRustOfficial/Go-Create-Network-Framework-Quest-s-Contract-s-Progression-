# Uploaded Modpack JAR Audit — 1 January 2027

## Archive coverage

The six uploaded archives were opened and their JAR entries inspected directly.

| Archive | JAR files |
|---|---:|
| Mods 1.zip | 76 |
| Mods 2.zip | 35 |
| Mods 3.zip | 50 |
| Mods 4.zip | 39 |
| Mods 5.zip | 31 |
| Mods 6.zip | 19 |
| **Total** | **250** |

Correction: the archive-level scan found 250 JAR entries across the six ZIP files. The first pass found 246 outer mod metadata entries. A fresh recursive scan parsed all 250 outer JARs plus 135 nested Jar-in-Jar archives (385 JARs total) and identified 300 distinct mod IDs in metadata. The six ZIPs are the authoritative uploaded set for this audit.

Target environment remains Minecraft 1.21.1, NeoForge 21.1.269 and Java 21, as established by the prior Server Test 2027 manifest and integration lock.

## Required dependency gaps

The recursive NeoForge metadata audit initially found three dependency gaps in the six archives. The user has since supplied all three dependencies. They have been validated and added to the staged pack:

| Added JAR | Declared mod/loader | Version | Compatibility check |
|---|---|---:|---|
| `FarmersDelight-1.21.1-1.3.4.jar` | `farmersdelight` | 1.3.4 | Requires NeoForge `[21.1.219,)` and Minecraft 1.21.1; target is NeoForge 21.1.269 |
| `superbwarfare-0.8.9.2-hotfix-mc1.21.1-e0c2b27f.jar` | `superbwarfare` | 0.8.9.2 | Requires NeoForge `[21.1.203,)`, Minecraft 1.21.1 and Kotlin for Forge loader `[5.8.0,)` |
| `kotlinforforge-5.14.0-all.jar` | Kotlin for Forge loader/library | 5.14.0 | Satisfies Superb Warfare's `[5.8.0,)` loader range and Tempad's `[5.3.0,)` dependency range |

The dependency closure audit now passes: no missing mandatory NeoForge mod IDs remain in the staged 254-JAR set (250 pack JARs, these three supplied dependencies, and the Go Create framework JAR). The recursive scan parses 341 metadata entries and identifies 304 distinct mod IDs. It reports no duplicate outer mod IDs.

The Kotlin for Forge artifact is a library/loader JAR and declares `FMLModType: LIBRARY`, rather than a normal `mods.toml` mod ID. Its version compatibility is therefore checked against the actual loader ranges declared by Superb Warfare and Tempad, not by expecting a separate `kotlinforforge` mod ID in the normal metadata table.

### Bundled-library version review

The recursive scan also found multiple Jar-in-Jar copies of several libraries at different versions. Examples include Flywheel (1.0.6 and 1.0.7-49), Ponder (1.0.82, 1.0.87 and 1.0.92), and Sable Companion (1.5.0 and 1.6.0). These are embedded dependency candidates, not duplicate outer mod files; NeoForge Jar-in-Jar metadata determines which compatible copy is selected. The metadata-only dependency audit does not prove that every bundled-library selection is conflict-free. The full dedicated-server launch must watch for JarJar resolution errors, class-loading errors and mixin failures.


## Nested dependencies verified as present

The recursive scan found nested runtime mod IDs including aeronautics, offroad, simulated, dimensional_sable, flywheel, ponder, esl, biolith, apollib, xaerolib, commonnetworking, forgeconfigapiport, supermartijn642configlib, compat_manager and constants_manager. This means the Aeronautics bundle and other bundled libraries do satisfy several dependencies that appear missing when only the outer JAR filenames are checked.

In particular:
- Create Aeronautics 1.3.3 supplies the nested Aeronautics/Simulated/Offroad runtime components used by its addons.
- The Cosmonautics JAR contains the dimensional_sable runtime dependency identified by its metadata.
- Create and its addons have bundled dependency IDs that must be included in the recursive audit rather than judged by top-level filenames alone.

## Modpack framework integration lock retained

The existing integration work remains pinned to the prior exact API versions:
- MineColonies 1.1.1448-1.21.1
- MCA Reborn 7.8.8+1.21.1
- MCA x MineColonies Integration 1.0.9-Hotfix
- Create 6.0.10
- Create Aeronautics 1.3.3
- Sable 2.0.7 and Sable Companion 1.6.0
- Simple Enemy 1.21.1-0.1.6-hotfix.1
- SBW: Combined Arms 0.1.9 (Superb Warfare 0.8.9.2 is now supplied and present)
- TaCZ 1.1.8-hotfix-r7
- Create Big Cannons 5.11.7
- JEI 19.76.1.484
- Ponder 1.0.82

## Progression-content policy

The new chapter catalogue is in docs/MODPACK_QUEST_CHAPTERS.md. It preserves the existing six-era systems and describes tasks only where the mod's own description/showcase supports the feature. A chapter is not to be enabled in the live UI until the framework has a server-side completion validator or an explicitly staff-verified build objective. A mod with a missing required dependency must not expose live quests.

## Notes

- The six archives contain a mix of gameplay mods, addons, client utilities, libraries and compatibility layers. Not every JAR should receive a quest chapter; library and client-only presentation mods are dependencies, not player progression systems.
- The modpack contains FTB Quests, FTB Library and FTB Teams. The current Go Create interface and JEI objective category remain the framework's presentation path; FTB Quests integration is a separate future task and must avoid creating duplicate progression state.
- This audit is based on the uploaded binaries' NeoForge metadata and nested JAR metadata. It does not claim a complete live client/server launch test of the entire pack.


## Runtime test scope

The GitHub Actions workflow builds against the pinned pack API JARs, runs the metadata audit, and starts the NeoForge development dedicated server to smoke-test framework/mixin loading. This validates the framework build and its dedicated-server startup path, but it is **not** a complete launch of the full 250-JAR modpack.

The six uploaded mod archives and three subsequently supplied dependency JARs are available in the local validation workspace. The dependency closure audit now passes. The full pack launch test still requires the NeoForge 21.1.269 dedicated-server distribution and the complete pack runtime; the existing GitHub Actions run only launches the framework development server. Do not describe that CI smoke test as a full modpack launch.
