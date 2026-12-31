# Server Test 2027 — Modpack Quest Chapters

This is the first source-grounded content pass for the expanded Go Create: Civilisation Framework. It extends, and does not replace, the existing six-era progression, stable objective IDs, separate personal and MineColonies civilisation progress, XP skips, discovery journal, daily contacts, technology gates, JEI category and optional Total War module.

## Content rules

- Quest content is based only on the installed mods' own descriptions and showcases.
- When a showcase does not state a recipe or exact control sequence, the quest directs the player to the mod's own in-game guide, JEI or Ponder information instead of inventing steps.
- Library, performance, visual, sound and configuration-only mods do not receive artificial progression quests.
- Warfare remains optional and never gates the core civilisation eras.
- A quest is not enabled in-game until it has a server-side validator or is explicitly a staff-verified build task. The framework must not silently auto-complete unverified tasks.

## Existing systems retained

The current mod already has six eras: Survival & Exploration; Settlement & Agriculture; Early Industrialisation; Advanced Industry; Aeronautics & Advanced Engineering; Interplanetary Civilisation. It retains server-authoritative player and colony progress, prerequisite checks, XP-point skips, rewards, persistence, structure and Sable sublevel discoveries, daily contacts, Create Basin output tracking, player crafting tracking, server-side technology gates, MineColonies/MCA/Create/Aeronautics/Sable/Cosmonautics/Simple Enemy/Combined Arms/JEI adapters, and optional Total War & Domination (off by default).

## Chapter 1 — Founding a Settlement
**Mod:** MineColonies | **Era:** Settlement & Agriculture | **Core**

1. **Choose the settlement site.** Travel to the chosen location and place a MineColonies Town Hall. The Town Hall is the administrative centre and claims the colony's territory.
2. **Raise the first building.** Use the colony's building system to establish the first required building and begin developing the settlement.
3. **Bring in the workforce.** Establish worker facilities and assign citizens to roles offered by the colony. The MineColonies description lists Builders, Farmers, Fishers, Foresters, Guards, Miners, Smelters, Bakers, Cooks and Couriers.
4. **Establish logistics.** Build a Warehouse and develop the colony's storage and courier infrastructure.
5. **Develop civic services.** Expand with specialist buildings such as a House, Barracks, Library, University and School.
6. **Secure the settlement.** Develop the colony's defensive capability and guards. This is not a PvP requirement.

Sources: https://minecolonies.org/ and https://www.curseforge.com/minecraft/mc-mods/minecolonies

## Chapter 2 — The People of the Settlement
**Mods:** MCA Reborn; MCA x MineColonies Integration | **Era:** Settlement & Agriculture | **Optional roleplay**

1. **Meet the residents.** Find an MCA resident and use the available interaction options to speak with them.
2. **Build rapport.** Use the resident interaction options, including chatting and gifting, to build a relationship.
3. **Understand the residents.** Get to know residents as individuals; MCA describes personalities and moods as part of its relationship system.
4. **Build a family.** Once the relationship has developed sufficiently, pursue marriage through MCA's own interaction system.
5. **Support the next generation.** If the family has children, complete the chores and activities MCA provides, including farming or lumber work.
6. **Connect the village systems.** Establish a MineColonies settlement and use the MCA x MineColonies bridge as intended. MineColonies remains responsible for colony AI, jobs, building and pathfinding; MCA supplies resident presentation and social systems. The framework must not duplicate this bridge.

Sources: https://www.curseforge.com/minecraft/mc-mods/minecraft-comes-alive-reborn and https://www.curseforge.com/minecraft/mc-mods/mca-x-minecolonies-integration

## Chapter 3 — Mechanical Foundations
**Mod:** Create | **Era:** Early Industrialisation | **Core**

1. **Study the machinery.** Open the Create Ponder scenes for the components needed for the first machine.
2. **Establish rotational power.** Build a working Create power source and connect it to a machine using the in-game Ponder guidance.
3. **Build a first production line.** Connect the required Create components into a working contraption that processes an item.
4. **Automate a repeatable process.** Use Create's mechanical systems to make a process repeatable rather than relying on manual crafting.
5. **Bring production into the colony.** Operate a Create Basin production setup inside the MineColonies colony so output can contribute to the shared industrial ledger.

Source: Create's installed-version documentation and Ponder scenes. No unverified recipe or fixed machine design is prescribed.

## Chapter 4 — Railways and Logistics
**Mods:** Create: Steam 'n' Rails; Create Railways Navigator; Create: Loconautics; Create: Threaded Trains | **Era:** Early Industrialisation → Advanced Industry

1. **Lay a rail route.** Build a connected Create railway between two useful locations.
2. **Improve the trackwork.** Use one of Steam 'n' Rails' additional rail types in the route.
3. **Control a junction.** Install a semaphore at a railway junction and use it as part of the rail network.
4. **Add a conductor.** Construct a conductor and use its train-summoning whistle.
5. **Connect rolling stock.** Use the coupling block to connect or separate two trains.
6. **Find a route.** Use the Create Railways Navigator to search between two stations and review the departure times, delays and journey details.
7. **Set up station information.** Use its advanced displays to show platform, line and delay information, or the next stop and terminus on a train display.
8. **Improve the schedule.** Use a Train Separation Instruction, Prioritized Destination Instruction or Schedule Sections to organise the route.
9. **Build a physics-based train.** With Loconautics installed, build a Create train using its Sable-based carriage system. Explore the bogeys, knuckle couplers, locomotive instrument panel, turntables, hoses, schedules or train mail described by the mod.
10. **Run a freight connection.** Establish a working rail connection between a settlement and an industrial site.

Sources: https://modrinth.com/mod/create-steam-n-rails; Loconautics showcase https://modrinth.com/mod/loconautics; Create Railways Navigator JAR description.

## Chapter 5 — Heavy Industry and Refining
**Mods:** Create: The Factory Must Grow; Create Diesel Generators; Create Liquid Fuel; Create Factory; Create Ultimate Factory | **Era:** Advanced Industry | **Core industry branch**

1. **Establish an industrial works.** Build a dedicated factory area using the industrial blocks available in the installed addons.
2. **Work with oil.** Follow the installed TFMG in-game recipe and Ponder guidance to process oil through its refining system.
3. **Produce industrial materials.** Use the mod's documented processing chains to produce one of its added materials, such as steel, aluminium, lead or sulfur.
4. **Build an engine installation.** Construct one of the diesel, gasoline or LPG engine systems described by TFMG, using its documented cylinder configuration.
5. **Introduce electrical distribution.** Use the TFMG voltage system and its electrical components to distribute power through the factory.
6. **Expand automation.** Use Create: Ultimate Factory's additional automation recipes to extend an existing production line.
7. **Document the factory.** Record the production line and its output as part of the civilisation's industrial capability.

Sources: https://www.curseforge.com/minecraft/mc-mods/create-industry and https://github.com/DrMango14/Create-The_Factory_Must_Grow. Exact recipe chains must be read from the installed version's JEI/Ponder data.

## Chapter 6 — Electrical Engineering
**Mod:** Create: New Age | **Era:** Advanced Industry | **Optional**

1. **Generate electricity.** Build an electricity generator using the large spinning copper coils and magnets described by Create: New Age.
2. **Connect the output.** Connect the generator to the electrical system using the addon's documented components.
3. **Put electricity to work.** Build and operate one of the motors provided by the addon.
4. **Expand the installation.** Add another electrical component and document how it is connected to the first system.

Source: https://modrinth.com/project/create-new-age

## Chapter 7 — Airships, Aircraft and Flight Systems
**Mods:** Create Aeronautics; Create: Aeroworks; Create: Flight Control; Create Aeronautics Toolgun; Create Aeronautics Transmission & Linkage; Create Simulated Thrusters; More Propulsion; Create: Jetstreams; Aeronautics tracking addons | **Era:** Aeronautics & Advanced Engineering | **Core aviation branch**

1. **Learn simulated contraptions.** Use the Create Aeronautics assembly and interaction tools to build a first physics contraption.
2. **Build a flying vehicle.** Assemble a plane, drone or hot-air balloon using the Aeronautics systems.
3. **Test powered flight.** Operate the vehicle and confirm that its propulsion system moves the contraption as intended.
4. **Add flight stabilisation.** Install an Aeroworks gyroscope, provide rotational energy and check its status. The mod describes Off, Unstable and Steady states; adjust the number or RPM of gyroscopes until the ship reports a stable configuration.
5. **Fit pilot controls.** Install a joystick or modular controller and configure a control module supported by the installed Aeroworks version.
6. **Configure the flight computer.** Place engines and control components so the flight computer can distribute thrust according to each engine's position and orientation. Use the system to keep the craft level, hold a fixed pitch/roll/yaw or altitude, and stabilise it against external disturbances. Check the integrated HUD for real-time flight information.
7. **Reach the jetstream.** Use Create: Jetstreams' /jetstream status command to check flight mode and entry altitude, then reach the configured jetstream boundary.
8. **Log the vehicle.** Use the installed Aeronautics tracking/map addon to record the vehicle where its own showcase supports that function.

Sources: https://modrinth.com/mod/create-aeronautics; https://www.curseforge.com/minecraft/mc-mods/create-aeroworks; https://www.curseforge.com/minecraft/mc-mods/create-jetstreams

## Chapter 8 — Deep Seas and Submersible Engineering
**Mod:** Create Deep Seas (Create Submarine, High Seas and The Abyss modules) | **Era:** Aeronautics & Advanced Engineering | **Optional**

1. **Study the submersible systems.** Use the installed mod's in-game guidance to understand its submarine components.
2. **Build a submarine.** Assemble a physics-based submarine using Create and Sable systems.
3. **Prepare life support.** Install and check the oxygen supply described by Deep Seas.
4. **Account for pressure.** Use the mod's pressure system and prepare the submarine for the intended depth.
5. **Pilot the submarine.** Operate the completed submarine in water and return safely.
6. **Explore surface transport.** Build and pilot a boat using the High Seas content included in the same mod.

Sources: https://modrinth.com/project/create-deep-seas and https://www.curseforge.com/minecraft/mc-mods/create-deep-seas

## Chapter 9 — Spaceflight and Interplanetary Civilisation
**Mods:** Create: Cosmonautics; Cosmonautics Warp Drive; Create Cosmonautics Expansion | **Era:** Interplanetary Civilisation | **Core endgame**

1. **Establish a space programme.** Prepare a dedicated engineering site for rocket construction and testing.
2. **Develop rocket propulsion.** Use the rocket engines provided by Cosmonautics and select an engine suited to the flight requirement.
3. **Build the rocket systems.** Use the mod's documented components and the in-game recipe/JEI information to assemble the vehicle.
4. **Plan the flight.** Use the mod's orbital mechanics and celestial-body information when preparing the journey.
5. **Deploy a Sputnik probe.** Build and deploy the Sputnik probe, then use its Lua programming system for rocket control.
6. **Reach the Moon.** Complete a successful journey to the Moon dimension.
7. **Explore deep space.** Reach the Deep Space dimension and record the civilisation's interplanetary milestone.
8. **Develop the programme further.** Explore the Warp Drive and Expansion addons only where their installed-version documentation confirms the relevant systems.

Source: https://www.curseforge.com/minecraft/mc-mods/create-cosmonautics. The framework's audited dimension keys are rocketnautics:moon and rocketnautics:deep_space.

## Chapter 10 — Artillery Engineering
**Mods:** Create Big Cannons; CBC Military Supplement; CBC Enhanced Shells; Ritchie's Projectile Library | **Era:** Advanced Industry | **Optional military engineering**

1. **Study the cannon system.** Review Create Big Cannons Ponder/JEI information for the cannon materials and construction components available in this pack.
2. **Build a multiblock cannon.** Assemble a cannon from the available cannon blocks and material tier.
3. **Build the loading mechanism.** Use Create kinetic components to construct the cannon's loading and aiming mechanisms.
4. **Prepare ammunition.** Select a projectile and the appropriate fuze item for its intended behaviour.
5. **Test the weapon safely.** Test the cannon in a designated range or approved server test area.
6. **Develop advanced shells.** If CBC Enhanced Shells is installed and loaded, compare its Mk.II, Mk.III and Mk.IV shell variants.
7. **Explore military supplements.** Use only the additional shell content actually provided by the installed CBC Military Supplement version.

Sources: https://modrinth.com/mod/create-big-cannons; CBC Enhanced Shells installed JAR description. This chapter is optional and never gates core civilisation progress.

## Chapter 11 — Infantry Equipment and Tactical Readiness
**Mods:** TaCZ; Better Combat; Better Mob Combat: Reimagined; Simple Enemy; SBW: Combined Arms; Superb Warfare | **Era:** Advanced Industry | **Optional military branch**

1. **Set up a training area.** Establish a designated training range away from protected settlements.
2. **Learn the weapon system.** Use TaCZ's documented gun crafting system and its exclusive workbench to obtain a weapon.
3. **Configure equipment.** Open the weapon attachment interface and fit an attachment supported by the selected weapon.
4. **Practise handling.** Use the weapon's firing, reloading and inspection animations in the training area.
5. **Command a unit.** Obtain a player-owned Simple Enemy commandable unit and issue a supported order through the framework's military command integration.
6. **Organise a platoon.** Where Combined Arms is loaded, inspect the platoon information provided by its own integration.
7. **Use vehicles responsibly.** Explore the Combined Arms and Superb Warfare vehicle systems only when both dependencies are installed and loaded.

Sources: https://modrinth.com/mod/timeless-and-classics-zero; Simple Enemy and Combined Arms installed project descriptions. No PvP kill target is required.

## Chapter 12 — Factions, Claims and Diplomacy
**Mods:** Faction Friction; Open Parties and Claims; Opac Bonus Claims; Aeronautics Claims | **Era:** Settlement & Agriculture → Optional Total War

1. **Form a faction.** Use the Faction Table, choose a faction name, acronym and colour, and create its flag.
2. **Invite members.** Invite other players and assign faction ranks using the faction permission manager.
3. **Claim territory.** Use the faction map to select chunks and establish the faction's territory.
4. **Establish a party.** Use Open Parties and Claims to create a party and invite members where the server uses its party system.
5. **Set protection expectations.** Review the server's claim and party permissions before expanding territory.
6. **Open diplomacy.** Use faction messages and alliances to communicate with other factions.
7. **Declare a war (optional).** Submit a written reason through the faction system.
8. **Conduct a siege (optional).** Place a Siege Camp next to enemy land and follow the faction system's scoring and victory rules.

Sources: https://www.curseforge.com/minecraft/mc-mods/faction-friction; Open Parties and Claims installed JAR description. The framework's Total War module remains disabled by default and independent of core progression.

## Chapter 13 — Farming, Food and Cooking
**Mods:** Kaleidoscope Cookery; Hands-On Delight; Hands-On Fishing; Hands-On Vanilla; Apocalypse Delight | **Era:** Settlement & Agriculture | **Optional provisioning branch**

1. **Establish food production.** Develop a reliable supply of food ingredients for the settlement.
2. **Learn the cooking system.** Use Kaleidoscope Cookery's cooking equipment and in-game recipe information to prepare a dish.
3. **Cook by hand.** When the required Farmer's Delight dependency is installed, use Hands-On Delight's interactive cooking stations and follow the recipe shown by the station.
4. **Build a fishing rod.** Hold a rod blank and press Shift + right-click; fit a reel, line, float, hook and bait to assemble the rod.
5. **Catch a fish.** Cast the completed rod into water, wait for a fish to take the bait and reel it in against its runs.
6. **Explore additional food interactions.** Use Hands-On Vanilla and compatible food stations supported by the installed version.

Sources: https://modrinth.com/mod/kaleidoscope-cookery; https://www.curseforge.com/minecraft/mc-mods/hands-on-fishing; https://modrinth.com/mod/handson-delight

**Dependency warning:** the uploaded JAR set does not contain the required farmersdelight mod ID. Hands-On Delight, Apocalypse Delight and Jade Farmer's Delight Compat cannot be treated as usable until a compatible Farmer's Delight JAR is supplied and the pack dependency audit passes.

## Chapter 14 — Exploration and Discoveries
**Mods:** Ancient Structures; Integrated Dungeons and Structures; Explorify; Formations; Integrated Stronghold; Structures; Structures+; Hollowmarch; ZCT Cities | **Era:** Survival & Exploration

1. **Begin a field journal.** Leave the settlement and discover a generated structure.
2. **Explore ancient architecture.** Locate and explore one of the handcrafted ancient civilisation structures provided by Ancient Structures.
3. **Explore an integrated dungeon.** Locate an Integrated Dungeons and Structures site and investigate its rooms and loot.
4. **Map the region.** Use the installed mapping tools to record the location and route back to the settlement.
5. **Report the discovery.** Register the structure through the framework's discovery journal.
6. **Continue the expedition.** Discover additional structures and record distinct locations.

Sources: https://modrinth.com/mod/ancient-structures; https://modrinth.com/project/idas. For the other structure mods, exact individual objectives remain pending their own showcase/description review; the framework must not invent structure names or loot.

## Chapter 15 — Wayfinding and Long-Distance Travel
**Mods:** Waystones; Tempad; JourneyMap; Xaero's World Map; MapFrontiers; JourneyMap Shared Maps | **Era:** Survival & Exploration → Advanced Industry | **Optional**

1. **Activate a waystone.** Find or place a waystone and activate it.
2. **Connect two locations.** Travel between activated waystones using the available waystone travel method.
3. **Prepare a portable route.** Use a Warp Scroll or rechargeable Warp Stone to travel as described by Waystones.
4. **Create a Timedoor marker.** Use the Tempad's Timedoor Projector and Marker to set a travel location.
5. **Travel through a Timedoor.** Use the Tempad to travel to the saved location.
6. **Share a location.** Use the Location Broadcaster and Screening Device to allow another player to travel to you, using its filtering options.
7. **Maintain the map.** Record settlements, stations and discovered structures using the installed mapping tools.

Sources: https://modrinth.com/mod/waystones; https://modrinth.com/project/tempad

## Chapter 16 — Commerce and Industrial Trade
**Mods:** Create: Numismatics; Create: Trading Floor; Create: Winery | **Era:** Early Industrialisation → Advanced Industry | **Optional**

1. **Establish a currency supply.** Use the Numismatics coin system and its six denominations: Spur, Bevel, Sprocket, Cog, Crown and Sun.
2. **Open a bank account.** Use a Bank Terminal to deposit and withdraw coins. Create a Bank Card to access the account through supported blocks.
3. **Open a player-run shop.** Place and configure a Vendor to buy or sell items. Use an ID Card to give a business partner access to protected business blocks.
4. **Automate a deposit.** Set a price on a Depositor and connect its redstone pulse to a Create contraption or signal system.
5. **Automate villager trading.** Build a Create: Trading Floor Trading Depot and use its belts, chutes, filters, goggles and display links to automate trading with villagers over the day.
6. **Establish a winery.** Find red or white grapes in plains or forest biomes, use a Mechanical Press to make grape pomace or apple must, then use the Wine Cellar to automate wine or cider production.
7. **Expand the beverage range.** Use the Wine Cellar to produce red wine, white wine, rosé or cider, following the installed recipe information.
8. **Record trade activity.** Keep a record of the goods produced and exchanged by the settlement.

Sources: Numismatics showcase https://www.curseforge.com/minecraft/mc-mods/numismatics; Trading Floor showcase https://modrinth.com/project/create-trading-floor; Winery showcase https://www.curseforge.com/minecraft/mc-mods/create-winery.

## Chapter 17 — Storage and Supply Management
**Mods:** Sophisticated Backpacks; Sophisticated Storage; Sophisticated Storage Create Integration; Sophisticated Backpacks Create Integration | **Era:** Settlement & Agriculture → Advanced Industry | **Optional**

1. **Build a portable pack.** Craft a Sophisticated Backpack, choose its main and accent colours, and wear it or place it in the world.
2. **Expand capacity.** Upgrade the backpack through its available tiers and fit a functional upgrade.
3. **Automate collection.** Configure a Pickup Upgrade or Magnet Upgrade with a filter, then test the backpack's collection behaviour.
4. **Establish fixed storage.** Build a Sophisticated Storage block and use a Tier Upgrade by right-clicking the storage block with the upgrade item.
5. **Customise storage.** Add an upgrade through the storage GUI or by right-clicking the block with the upgrade item. Use the Pickup Upgrade to collect matching items using its filter.
6. **Connect storage to industry.** Explore the installed Sophisticated Storage/Create integration and use the supported Create interaction shown by that addon.
7. **Organise supplies.** Maintain separate supplies for building, production and settlement operations.

Sources: Sophisticated Backpacks showcase https://modrinth.com/mod/sophisticated-backpacks; Sophisticated Storage showcase https://www.curseforge.com/minecraft/mc-mods/sophisticated-storage.

## Chapter 18 — Construction and Civil Engineering
**Mods:** Quark; Blocks You Need; Copycats; Rechiseled; Rechiseled: Create; FramedBlocks; Create Deco; Create Encased; Design n' Decor; Domum Ornamentum; Refurbished Furniture; Interiors; Dawn of Time Builder; Create Rustic Structures; Create Easy Structures; Create Structures Arise | **Era:** Settlement & Agriculture → Advanced Industry | **Optional**

1. **Design a civic building.** Choose a building project that supports the settlement.
2. **Make custom block variants.** Craft a Rechiseled chisel, right-click to open its screen, place a block in the interface and choose a decorative variant. Use the chisel in-world to exchange placed blocks for variants.
3. **Use the Architects Cutter.** Craft a Domum Ornamentum Architects Cutter, place the requested materials in it, choose the skinned block type and collect the finished block.
4. **Expand the palette.** Use Blocks You Need blocks and JEI to find the unique recipes for the industrial, steampunk, sci-fi, vanilla-plus and other available themes.
5. **Add Create casings.** Use Create Encased to apply casing options to shafts, cogwheels and pipes.
6. **Add furniture and appliances.** Furnish the interior with Refurbished Furniture blocks. Where the appliance uses the mod's electricity system, provide power through its generators and use the available switches and lights.
7. **Add civic amenities.** Explore the furniture mod's mailbox item-delivery system and computer block/apps.
8. **Use Quark's building options.** Explore its configurable building modules, including Japanese and industrial-style blocks, vertical slabs and wood-type variants where enabled.
9. **Document the finished project.** Record the building in the civilisation's project journal.

Sources: Rechiseled showcase https://modrinth.com/mod/rechiseled; Domum Ornamentum showcase https://www.curseforge.com/minecraft/mc-mods/domum-ornamentum; Blocks You Need showcase https://www.curseforge.com/minecraft/mc-mods/blocks-you-need; Create Encased showcase https://www.curseforge.com/minecraft/mc-mods/create-encased; Refurbished Furniture showcase https://www.curseforge.com/minecraft/mc-mods/refurbished-furniture; Quark showcase https://www.curseforge.com/minecraft/mc-mods/quark. Other listed building addons remain subject to their own source review.

## Chapter 19 — Survival, Combat and Night Operations
**Mods:** UndeadNights; Better Combat; Better Mob Combat: Reimagined; Armor of the Ages; Armour and weapon addons | **Era:** Survival & Exploration → Optional defence branch

1. **Prepare a defended outpost.** Establish a safe, supplied location away from the main settlement.
2. **Train with the installed combat system.** Use the combat controls and equipment documented by the installed mods.
3. **Prepare suitable equipment.** Use the installed armour and equipment content as described by its own in-game guide.
4. **Defend the outpost.** Complete a server-approved defence activity without requiring player-versus-player combat.

Detailed encounter rules, enemy waves and item requirements are not authored until the relevant showcases/descriptions are checked.

## Chapter 20 — Riftborne and Gravity Engineering
**Mod:** Create Riftborne | **Era:** Aeronautics & Advanced Engineering | **Optional advanced branch**

1. **Prepare a Rift-capable aircraft.** Build an Aeronautics ship that can carry the Rift Engine multiblock.
2. **Install the Rift Engine.** Build the multiblock onto the ship, mark an anchor, charge the engine and perform a jump across the world.
3. **Develop stress generation.** Use the A.P.E.X. Unit to capture an anomaly and generate stress for the wider Riftborne technology branch.
4. **Create a stasis field.** Use the Stasis Core to cancel a ship's weight so it can hover.
5. **Control gravity.** Use the gravity tools to project fields that lift, pin or fling ships, players or mobs in a designated test area.
6. **Explore the Rift.** Enter the hostile Rift dimension only after the expedition is prepared.

Source: Create Riftborne showcase https://www.curseforge.com/minecraft/mc-mods/create-riftborne. This is an optional branch and does not gate the core aviation or space programme.

## Chapter 21 — Propulsion, Refining and Industrial Utilities
**Mods:** Create: Simulated Thrusters; Create Diesel Generators; Create: Liquid Fuel; Create Cobblestone; Create: Dragons Plus | **Era:** Advanced Industry → Aeronautics

1. **Install a redstone thruster.** Place a Create: Simulated Thrusters Redstone Thruster on an aircraft, supply rotational force and control it with a redstone signal. Adjust the signal strength and kinetic speed to change its output.
2. **Test a fuelled thruster.** Install a Blaze Thruster and supply blaze fuel. Compare the low-grade, standard and superheated fuel grades described by the mod.
3. **Establish oil handling.** Use the Create Diesel Generators content to work with its pumpjacks, oil barrels, canisters and fuels. Follow the installed version's Ponder scenes and JEI recipes for the exact processing sequence.
4. **Build a generator.** Construct and operate one of the compact diesel engines/generators described by the addon, then explore its available engine upgrades.
5. **Use liquid fuel with Create.** Feed a supported fluid fuel into a Blaze Burner using Create: Liquid Fuel.
6. **Build a resource generator.** Craft a Create Cobblestone mechanical generator, set its output type by clicking it with a valid item, connect the required SU and test one of the supported outputs: cobblestone, stone, basalt, limestone or scoria.
7. **Automate bulk processing.** Use Create: Dragons Plus with an Encased Fan to bulk-colour items using dye fluids, bulk-freeze using Powder Snow, or bulk-end using a Dragon Head or Dragon's Breath fluid.

Sources: Create: Simulated Thrusters https://www.curseforge.com/minecraft/mc-mods/create-simulated-thrusters; Create Diesel Generators https://www.curseforge.com/minecraft/mc-mods/create-diesel-generators; Create: Liquid Fuel https://www.curseforge.com/minecraft/mc-mods/create-liquid-fuel; Create Cobblestone https://www.curseforge.com/minecraft/mc-mods/create-cobblestone; Create: Dragons Plus https://modrinth.com/mod/create-dragons-plus.

## Chapter 22 — Package Delivery and Persistent Logistics
**Mods:** Create: Mobile Packages; Create: Power Loader | **Era:** Advanced Industry | **Optional logistics branch**

1. **Prepare a package delivery.** Use Create's package system and the Mobile Packages addon to set up delivery of a Create package directly to a player.
2. **Install a local chunk loader.** Build an Andesite chunk loader and use it to load a single chunk.
3. **Expand the loading area.** Build a Brass chunk loader and configure its loading range from 1×1 up to 5×5 chunks.
4. **Load a transport route.** Attach a Power Loader to a Train Station or install it on a train/contraption as supported by the addon.
5. **Control loading.** Use the server configuration and in-game contraption controls to toggle loading where supported.
6. **Document the logistics route.** Record which package destinations and industrial sites rely on persistent loading.

Sources: Create: Mobile Packages description https://www.curseforge.com/minecraft/mc-mods/create-mobile-packages; Create: Power Loader showcase https://www.curseforge.com/minecraft/mc-mods/create-power-loader.

## Chapter 23 — Hypertube Transit
**Mod:** Create: Hypertubes | **Era:** Early Industrialisation → Advanced Industry | **Optional transport branch**

1. **Lay a tube route.** Build a continuous hypertube route between two locations.
2. **Install an entrance.** Place a Hypertube Entrance at the start of the route.
3. **Power the entrance.** Supply the entrance with a cogwheel as described by the mod.
4. **Set the entrance mode.** Use a wrench to select the preferred entrance mode.
5. **Travel the route.** Enter the tube and ride it to the destination.
6. **Extend the network.** Add curves or longer straight sections to connect additional sites.

Source: Create: Hypertubes showcase https://modrinth.com/mod/hypertube. The mod is marked as actively developed; treat this as an optional feature and retest after version updates.

## Chapter 24 — Drone Operations
**Mod:** WarZone Drones | **Era:** Aeronautics & Advanced Engineering | **Optional reconnaissance branch**

1. **Build a drone.** Use the 3D workbench to assemble a drone from the available parts.
2. **Prepare the pilot equipment.** Equip the FPV goggles and establish a live video link to the drone.
3. **Configure the fleet.** Explore the five drone types and the effect of different parts on how they fly.
4. **Prepare recovery.** Set up charging stations and landing pads that can call drones home.
5. **Test remote flight.** Pilot the drone using the FPV view and monitor the displayed battery, link, speed, height and return information.
6. **Explore specialist equipment.** Use the available jammers, capture nets and modules where appropriate to the drone being tested.

Source: WarZone Drones showcase https://www.curseforge.com/minecraft/mc-mods/warzone-drones. Any destructive payload or PvP use remains subject to server rules and is not a core progression requirement.

## Chapter 25 — Source Review Queue
The following installed mods are recognised by the uploaded JAR audit but do not yet have enough showcase/description detail in the first source pass to receive a feature-specific quest without inventing mechanics. They remain available in gameplay; this is a review queue, not a claim that they are unsupported.

- Create: Riftborne; Create: Cobblestone; Create: Mobile Packages; Create: Hypertube; Create: Threaded Trains; Create: Escalated; Create: Dragons Plus; Create: Vibrant Vaults; Create: Enchantment Industry; Create: Power Loader; Create: Diesel Generators; Create: Liquid Fuel; Create: TNT; Create: Dynamic Village; Create: Weather2 compatibility.
- Sable Trees; Sable Ragdolls; Sable BlueMap; Sable View Distance; WaystonesSable; SK33 Aeronautics Tracker; Aeronautics Claims; WarZone Drones; Reactions; Visceral; Veinminer; Touch'n Motion; Physics Mod; Weather2; Cool Rain; Thunderhead; Tornado Physics.
- Other structure, decoration, storage, furniture, audio, map, animation, utility and compatibility addons whose exact showcase descriptions have not yet been reviewed.

## Quest completion and implementation status

The existing framework automatically validates its current objectives, discovery records, MineColonies colony milestones, Create Basin output, Aeronautics activity, Cosmonautics dimension entry, Simple Enemy orders and daily contracts.

The chapters above are the content specification for the next implementation pass. A chapter should only be enabled as a live quest once its completion condition has a server-side validator or is explicitly marked as a player-submitted build task with staff verification. An unavailable or missing mod must not expose a quest that players cannot complete.

## Source pages used in this first pass

- MineColonies: https://minecolonies.org/
- MCA Reborn: https://www.curseforge.com/minecraft/mc-mods/minecraft-comes-alive-reborn
- MCA x MineColonies: https://www.curseforge.com/minecraft/mc-mods/mca-x-minecolonies-integration
- Create Aeronautics: https://modrinth.com/mod/create-aeronautics
- Create Aeroworks: https://www.curseforge.com/minecraft/mc-mods/create-aeroworks
- Create Jetstreams: https://www.curseforge.com/minecraft/mc-mods/create-jetstreams
- Create Deep Seas: https://modrinth.com/project/create-deep-seas
- Create Cosmonautics: https://www.curseforge.com/minecraft/mc-mods/create-cosmonautics
- TFMG: https://www.curseforge.com/minecraft/mc-mods/create-industry
- Create New Age: https://modrinth.com/project/create-new-age
- Create Big Cannons: https://modrinth.com/mod/create-big-cannons
- TaCZ: https://modrinth.com/mod/timeless-and-classics-zero
- Faction Friction: https://www.curseforge.com/minecraft/mc-mods/faction-friction
- Hands-On Fishing: https://www.curseforge.com/minecraft/mc-mods/hands-on-fishing
- Hands-On Delight: https://modrinth.com/mod/handson-delight
- Kaleidoscope Cookery: https://modrinth.com/mod/kaleidoscope-cookery
- Waystones: https://modrinth.com/mod/waystones
- Tempad: https://modrinth.com/project/tempad
- Steam 'n' Rails: https://modrinth.com/mod/create-steam-n-rails
- Loconautics: https://modrinth.com/mod/loconautics
- IDAS: https://modrinth.com/project/idas
- Ancient Structures: https://modrinth.com/mod/ancient-structures
- Quark: https://www.curseforge.com/minecraft/mc-mods/quark
- Create Riftborne: https://www.curseforge.com/minecraft/mc-mods/create-riftborne
- Create Simulated Thrusters: https://www.curseforge.com/minecraft/mc-mods/create-simulated-thrusters
- Create Diesel Generators: https://www.curseforge.com/minecraft/mc-mods/create-diesel-generators
- Create Liquid Fuel: https://www.curseforge.com/minecraft/mc-mods/create-liquid-fuel
- Create Cobblestone: https://www.curseforge.com/minecraft/mc-mods/create-cobblestone
- Create Dragons Plus: https://modrinth.com/mod/create-dragons-plus
- Create Mobile Packages: https://www.curseforge.com/minecraft/mc-mods/create-mobile-packages
- Create Power Loader: https://www.curseforge.com/minecraft/mc-mods/create-power-loader
- Create Hypertubes: https://modrinth.com/mod/hypertube
- WarZone Drones: https://www.curseforge.com/minecraft/mc-mods/warzone-drones
- Numismatics: https://www.curseforge.com/minecraft/mc-mods/numismatics
- Create Trading Floor: https://modrinth.com/project/create-trading-floor
- Create Winery: https://www.curseforge.com/minecraft/mc-mods/create-winery
- Sophisticated Backpacks: https://modrinth.com/mod/sophisticated-backpacks
- Sophisticated Storage: https://www.curseforge.com/minecraft/mc-mods/sophisticated-storage
- Rechiseled: https://modrinth.com/mod/rechiseled
- Domum Ornamentum: https://www.curseforge.com/minecraft/mc-mods/domum-ornamentum
- Blocks You Need: https://www.curseforge.com/minecraft/mc-mods/blocks-you-need
- Refurbished Furniture: https://www.curseforge.com/minecraft/mc-mods/refurbished-furniture
- Create Encased: https://www.curseforge.com/minecraft/mc-mods/create-encased
- Create Railways Navigator: https://www.curseforge.com/minecraft/mc-mods/create-railways-navigator
- Create Flight Control: https://www.curseforge.com/minecraft/mc-mods/create-flight-control


## In-game implementation — current development branch

The chapter catalogue is now registered as **93 individual in-game quest objectives** in `QuestContentRegistry`. The existing J-key screen groups objectives by chapter in the Optional Activities list, shows the practical task steps, completion method, reward and progress, and supports scrolling through the full catalogue. Of these, **18 are automatically validated by server events or mod APIs** and **75 use explicit staff verification** for complex builds and multi-step outcomes that cannot be reliably inferred from generic block/item events.

Server-side automatic validators currently cover:
- MineColonies colony detection and the existing MineColonies API integration.
- MCA resident interaction.
- Create Basin output (actual output, not items inserted into or transferred from the Basin).
- Aeronautics active-vehicle detection on a Sable sublevel.
- Cosmonautics dimension entry for the audited Moon and Deep Space dimension IDs.
- Structure discoveries, matched against the actual structure namespace.
- Hostile kills from the UndeadNights namespace.
- Simple Enemy orders, with owner verification.
- Event hooks for modded crafting, block placement and interactions are available for future narrowly targeted validators; current complex tasks do not auto-complete from a single generic item or block interaction.

Complex builds and mod features without a stable, verified server API use staff verification instead of a weak false-positive trigger. An authorised staff member completes these with:

`/gocreate admin verify <player> <objective_id>`

The command only accepts objectives explicitly marked for staff verification, checks their prerequisites and required mod dependencies, grants the normal reward once, persists completion and synchronises the player's client. It cannot be used to complete an automatically tracked task.

### Dependency visibility

The server sends the authoritative available-quest ID list in the normal progress-sync packet. The client uses that server list to render chapters, so a quest is hidden if a required mod is missing on the server even when a client happens to have that mod installed. The same central gate is used by server event validators and staff verification. The Total War, discovery, manufacturing and military integration switches also hide the affected quests when disabled.

The uploaded pack archives are missing the required IDs `farmersdelight`, `superbwarfare` and `kotlinforforge`. This intentionally keeps Hands-On Delight / Apocalypse Delight, Combined Arms and Tempad-related quests unavailable until their dependencies are supplied.

### Mods that do not receive player progression objectives

Some installed JARs are client-side interaction/visual features, server performance optimisations, compatibility bridges or libraries rather than standalone gameplay systems. They remain installed and functional, but do not get artificial quest tasks:
- Hands-On Vanilla is client-side hand-interaction presentation for vanilla workstations and objects.
- Create: Threaded Trains moves railway calculations to a separate thread for server performance.
- Mapping, animation, sound, shader, rendering, ragdoll, view-distance and library/compatibility mods do not provide a distinct server-side player milestone.
- Formations has no `data/<namespace>/worldgen/structure` entries in the uploaded JAR, so it is not given an automatic structure-discovery objective until a reliable feature and validator are confirmed.

### Additional showcase-backed chapters now represented

- Create: Enchantment Industry — Liquid Experience, Experience Hatch, Mechanical Grindstone, Blaze Enchanter and Blaze Forger.
- Create: Vibrant Vaults — item vaults, shipping containers and vertical variants.
- Create: Escalated — rotation-powered walkways and escalators.
- Create TNT — a controlled demonstration in an approved test range.
- WaystonesSable — Waystone travel between the ground and moving Sable sublevels.
- Aeronautics Claims and OPAC Bonus Claims — protection of physical structures and administrator-issued bonus claim allowances.

Showcases and descriptions:
- Create: Enchantment Industry: https://modrinth.com/mod/create-enchantment-industry
- Create: Vibrant Vaults: https://modrinth.com/mod/create-vibrant-vaults/
- Create: Escalated: https://modrinth.com/mod/escalated/
- Create TNT: https://modrinth.com/mod/create-tnt
- WaystonesSable: https://modrinth.com/project/waystones-sable
- Aeronautics Claims: https://www.curseforge.com/minecraft/mc-mods/aeronautics-claims
- OPAC Bonus Claims: https://modrinth.com/project/opac-bonus-claims
- Hands-On Vanilla: https://modrinth.com/mod/handson-vanilla
- Create: Threaded Trains: https://modrinth.com/mod/create-threaded-trains
