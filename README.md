# Go Create: Civilisation Framework

A server-authoritative civilisation progression framework for Minecraft 1.21.1 on NeoForge.

## Project status

Initial project foundation. The first implementation establishes the mod entry point, server configuration, persistent world data, objective definitions, player progression records, and a basic command interface.

The project is intentionally modular. Optional integrations (MineColonies, MCA Reborn, Create, Simple Enemy, SBW Combined Arms, JEI and others) must be added behind safe, optional integration boundaries after their installed APIs and versions have been verified.

## Requirements

- Minecraft 1.21.1
- Java 21
- NeoForge 21.1.234 or newer (subject to confirmation against the server's exact runtime)
- Gradle 8.8+ (wrapper to be added when the project is built against the selected MDK)

## Build

```bash
gradle build
```

The distributable mod JAR is produced under `build/libs/`.

## Initial commands

- `/gocreate status` — view your framework progression.
- `/gocreate objectives` — list registered objectives.

## Architecture

- `progression` — eras, objective definitions and player progress.
- `persistence` — world-level saved data.
- `command` — initial operator/player command interface.
- `config` — server configuration.
- `integration` — optional mod bridges (added after API audit).

## Design rules

- Server owns all progression state and completion decisions.
- Player progression and civilisation progression remain distinct.
- Optional integrations must not become hard dependencies.
- No progression is granted from client-reported state.
- Objective definitions use stable identifiers for save compatibility.
