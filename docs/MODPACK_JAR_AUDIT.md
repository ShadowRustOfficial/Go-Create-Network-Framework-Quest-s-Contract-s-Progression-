# Uploaded Modpack JAR Audit — 31 December 2026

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

The recursive NeoForge metadata audit inspected the outer JARs and nested Jar-in-Jar mods. The following required runtime mod IDs were not found anywhere in the six uploaded archives:

| Dependent mod | Missing required mod ID | Impact |
|---|---|---|
| Hands-On Delight | farmersdelight | Hands-On Delight cannot load |
| Apocalypse Delight | farmersdelight | Apocalypse Delight cannot load |
| Jade Farmer's Delight Compat | farmersdelight | Compatibility addon cannot load |
| SBW: Combined Arms | superbwarfare | Combined Arms cannot load |
| Tempad | kotlinforforge | Tempad cannot load |

Please supply compatible JARs for Farmer's Delight, Superb Warfare and Kotlin for Forge before treating those features as available. The earlier manifest-based lock identified Superb Warfare 0.8.9.2, but that JAR is not present in the six newly uploaded archives.

The 93-quest catalogue declares 88 distinct required mod IDs. A comparison against the recursively parsed metadata found 85 present and exactly three missing: `farmersdelight`, `superbwarfare` and `kotlinforforge`. No other quest dependency IDs were absent from the uploaded archives.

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
- SBW: Combined Arms 0.1.9 (its required Superb Warfare dependency is absent from the new upload set)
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

The six uploaded mod archives are conversation attachments in the development workspace and are not available as inputs to the GitHub Actions runner. The full pack launch test therefore remains an explicit final validation step on a machine with the complete Server Test 2027 instance installed. Do not describe the CI smoke test as a full modpack launch.
