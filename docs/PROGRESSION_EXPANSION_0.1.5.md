# Progression Expansion 0.1.5

## Scope
This expansion adds mod-specific production milestones and staff-inspected construction projects to the existing quest registry. It retains the existing progression IDs and save data.

## New objective groups
- Industrial stockpiles: Create, TFMG, Create New Age, Create Diesel Generators.
- Logistics stockpiles: Steam 'n' Rails and Create Vibrant Vaults.
- Aviation and naval manufacturing: Aeronautics, Aeroworks, radar addon and Create Submarine.
- Spaceflight manufacturing: Cosmonautics.
- Military supply: Superb Warfare and TaCZ, behind the optional Total War module.
- Staff-inspected construction: passenger aircraft, cargo aircraft, fighter aircraft, air fleet, cargo vessel, submarine fleet, naval task force, strategic military complex and a future capital spacecraft project.

Crafting objectives use server-side ItemCrafted events and mod namespace filters. They count crafted outputs, not inventory ownership or machine output. Where a quest requires a complex assembled vehicle or fleet, it uses the existing operator verification workflow rather than pretending a block event can validate a working craft.

## Staff verification
Staff projects are marked with the STAFF_VERIFY trigger and cannot complete from ordinary gameplay events. Operators can approve a submitted project using:

`/gocreate admin verify <player> <objective_id>`

The objective must be available, enabled and have its prerequisites completed. Projects remain unavailable if their required mod is absent. The Star Wars capital ship project is intentionally hidden until a mod with the `starwars` mod ID is installed.

## Civilisation statistics
The Civilisation tab now places a statistics section below shared colony objectives. It displays:
- Shared colony milestone count.
- Player discovery count (explicitly labelled as personal).
- Player Aeronautics claim sublevel count, claimed area and leaderboard rank.
- Top recorded machine production for the linked colony.

Colony machine production is persisted in world saved data. Claims and discoveries are player-specific records and are labelled accordingly; they are not misrepresented as shared colony totals.

## Validation notes
The catalogue is gated by required mod IDs and server configuration. Crafting counts are namespace-based rather than exact item-registry requirements, so they measure production of a mod's items, not a specific named recipe. Complex construction remains staff-inspected. Full 250-JAR modpack launch validation is still separate from the GitHub CI dedicated-server smoke test.
