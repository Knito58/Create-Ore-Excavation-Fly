# Create: Ore Excavation Fly

Ore veins and a drill powered by rotational force, for **Create Fly** on **Minecraft 26.3 (Fabric)**.

- **Ore veins** in every world, generated from the world seed. Vein types are JSON files in `config/oreexcavationfly/veins/`.
- **Ore Drill**: a single block. Place it on a vein, rotate it, and it outputs ore into the vault, barrel or chest in front of it.
- **Ore Vein Finder**: a prospecting tool. Far away it gives a rough direction, closer the vein type, very close the exact chunk. Ranges are configurable.
- **Five finder tiers**: Copper, Iron, Brass, Diamond and Netherite (smithing table: netherite upgrade template + Diamond finder + netherite ingot). All burn coal.
- **Prospecting** (Netherite finder only): while a Netherite finder is on, every vein chunk you stand in is remembered in your player data. Found veins show on the Netherite finder's radar as dots in the vein's colour (the `color` field in each vein JSON, hex `RRGGBB`) and at their exact position. Your own radar colours are set in Mod Menu under "Radar colours" (type hex like `$FFFF00`) (stored as the `finderVeinColors` map in `config/oreexcavationfly.json`) (shared findings keep working, each player sees their own colours). Sneak + right-click the Diamond or Netherite finder (into the air) to switch its range between full, half and quarter (Netherite: 48, 24, 12 chunks; the rings scale along); the current range is shown on the radar, and at the lowest range veins of known type get their ore name next to the dot. Copper, Iron and Brass cannot be switched. The other finder tiers show the plain radar and neither record nor show finds.
- **Prospector Stone**: a shared memory block. Right-click it with a Netherite finder to add all your findings to the stone and all of the stone's findings to you. Right-click it with a Create clipboard (without sneaking) to overwrite that clipboard with a report: page 1 has the stone's owner (the first placer, kept forever), position, vein counts, types not found yet, nearest and farthest vein; the following pages list the nearest known vein of each type, measured from the stone. Only veins that were actually prospected appear.
- Optional: Mod Menu and Cloth Config screen, Jade tooltip, JEI info pages.

Requires Create Fly and Fabric API. Built and tested against the unofficial Create Fly 26.3 port.

## Origin

A stripped-down port of [Create: Ore Excavation](https://github.com/tom5454/Create-Ore-Excavation) by tom5454 (MIT). Fluid extraction, sample drills and several integrations are intentionally not ported. The original sources remain available in the upstream repository.

## How this mod is made

The port was written by Claude AI. Konitor decides what goes in and tests every build in game.
Builds come from GitHub Actions (the number in the version, e.g. `0.0.1+mc26.3.build47`, is the CI run).

See `Credits.md` and `LICENSE`.
