# Changelog

## 1.1.0

Fabric joins: twelve jars, for Minecraft 1.20.1, 1.21.1, 1.21.11, 26.1, 26.2 and 26.3, each on Fabric and on NeoForge
(Forge on 1.20.1). The NeoForge and Forge jars need CityWorld 6.6.0+; the Fabric jars need CityWorld 7.7.1+ (its
first Fabric release) and Fabric API. Built and tested against CityWorld 8.0.0.

- **Fabric versions**, with the same compass, list, search, recipe and loot. Two things sit elsewhere on Fabric: the
  settings are `searchRadius` and `searchSeconds` in `config/cityworld_compass-startup.toml` (`-common.toml` on
  1.20.1), the same file and names as on NeoForge and Forge; and the chest odds are the loot table
  `cityworld_compass:chests/urban_compass`, which a datapack can replace (on NeoForge and Forge they are the loot
  modifier's `chance`).
- **"Seeking the nearest city..."**: a search for the nearest city said "Seeking the nearest Nearest city...", and
  "No Nearest city within 3000 blocks" when there was none.

## 1.0.1

On Minecraft 1.20.1 (Forge), 1.21.1, 1.21.11, 26.1, 26.2 and 26.3 (NeoForge). Needs CityWorld 6.6.0+; built and tested against 7.4.0.

- **A search lets go of you as soon as it finishes**, and when you log out or the server stops, rather than through
  a task on the server thread. Hardening from an audit for state that survives into the next world: in testing the
  old way never got stuck (the stopped server still ran the task), but nothing now depends on that.

## 1.0.0

First release, on Minecraft 1.20.1 (Forge), 1.21.1, 1.21.11, 26.1, 26.2 and 26.3 (NeoForge). Needs CityWorld 6.6.0+.

- **The Urban Compass.** Use it to open a searchable list of everything CityWorld can find in this world: the
  nearest city, 33 kinds of place, 14 shop trades, 11 kinds of district and every named building. Pick one and the
  needle points to the nearest; the action bar says how far. Sneak-use searches again from where you stand.
- **Searches read CityWorld's city plan**, off the server thread, so nothing is generated and the game does not pause.
  A long search shows its progress, and one that runs out of time says so (searching again goes further). Server
  config: `searchRadius` (3000 blocks) and `searchSeconds` (60).
- **Crafted** from a compass, four bricks and four lodestones; **found** in about one CityWorld chest in 200 (a loot
  modifier over CityWorld's chest tables that leaves their `_extra` pack hooks alone).
