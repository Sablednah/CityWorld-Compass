# CLAUDE.md — CityWorld Compass

Nature's Compass for CityWorld: right-click, pick a place, the needle points to the nearest one. Mod id
`cityworld_compass`, **GPL-3.0-only** (it compiles against CityWorld's GPL-3 API: never relabel it). Built 2026-10-17
by the CityWorld session; `BRIEF.md` is the original design, `art/` the item art.

| | |
|---|---|
| Home branch | `mc26.2` (docs live here; features land here and are cherry-picked) |
| Dev server | port 25620 (`run-mc<version>/server.properties`, gitignored); Vivo claim `:2` / 25620 / RCON 25630 |
| JDKs | `tools` is a symlink to `../CityWorld-ReForged/tools` (jdk17 / jdk21 / jdk25) |

```bash
CW_RANGE='[6.5.0,)' scripts/selftest.sh jdk25     # fresh world, the COMPASS SELFTEST lines, PASS/FAIL; kills its own server
./gradlew build                                    # build/libs/cityworld_compass-<v>+mc<mc>.jar
```

`CW_RANGE` is only needed while the dev CityWorld jar still calls itself older than `cityworld_version_range`
(`[6.6.0,)`). **Run one self-test at a time**: two at once once crashed with "Address already in use".

## How it works

- **The search is CityWorld's**: `CityWorldAPI.findables(level)` (the menu: `Findable(id, group, title)`) and
  `CityWorldAPI.find(level, from, id, radius, 1, budgetMillis)` (`LotInfo`, nearest first). Plan only: nothing is
  generated. `place:vault` points at the hut door (`CityWorldAPI.vaultEntrance`); everything else at the chunk centre
  at street level. If the API needs to change, change it in CityWorld (`../CityWorld-ReForged`, `api/CityWorldAPI`).
- **Flow**: item `use` (server) sends `OpenMenu` with the findables; the client screen sends `Seek(id, hand)`;
  `Search.seek` runs `find` on a two-thread daemon pool, ticks "Seeking… Ns" every 2 s, then sets the target. A
  search that ran ≥95% of its budget and found nothing says "gave up" (a retry goes further: CityWorld keeps the plan).
- **The needle is vanilla's lodestone needle.** 26.x / 1.21.11: `minecraft:lodestone_tracker` (tracked=false) and an
  item model that `range_dispatch`es on `minecraft:compass` (target `lodestone`, fallback `none` = spinning).
  1.21.1: the same component, an `angle` property registered in client setup, and an `overrides` model. 1.20.1: the
  `LodestonePos`/`LodestoneDimension`/`LodestoneTracked` NBT tags. The 32 frames are vanilla's order (frame 0 points
  down, then clockwise); pivot (8, 9) because the skyline takes the top rows. Regenerate them from
  `art/urban_compass_16_skyline_b.png` if the art changes (the script is in the CityWorld session's history; it is a
  few lines of PIL).
- **Loot**: a global loot modifier (`CityWorldChestLoot`) adds the compass with `chance` (0.005) to any
  `cityworld:chests/*` table, never the `_extra` hooks. The self-test rolls `chests/building` 4,000 times (expect ~20).

## Versions

| Branch | Worktree | MC / loader / Java | What differs from `mc26.2` |
|---|---|---|---|
| `mc26.3` | `../CityWorld-Compass-worktrees/mc26.3` | 26.3 / NeoForge 26.3.0.58-beta / 25 | `LootModifier(Optional<Holder<LootItemCondition>>, priority)`; JSON has no `conditions` |
| `mc26.1` | `.../mc26.1` | 26.1.2 / 26.1.2.95 / 25 | `minecraft.setScreen` (26.2 moved it to `minecraft.gui`) |
| `main` | `.../mc1.21.11` | 1.21.11 / 21.11.42 / 21 | `displayClientMessage(c, true)`; `GuiGraphics` + `renderContent`/`drawString`; `LootModifier(conditions)`; needs `data/neoforge/loot_modifiers/global_loot_modifiers.json` (26.x loads every file in `loot_modifiers/` and must NOT have that list file) |
| `mc1.21.1` | `.../mc1.21.1` | 1.21.1 / 21.1.251 / 21 | `ResourceLocation`; `InteractionResultHolder`; list-tooltip `appendHoverText`; row `render(...)` entries, 250 ms double-click; `PacketDistributor.sendToServer`; `angle` item property + `overrides` model; recipe keys `{"item": ...}` |
| `mc1.20.1` | `.../mc1.20.1` | 1.20.1 / Forge 47.4.23 / 17 | Forge: `SimpleChannel`, `ForgeConfigSpec` (COMMON), `Supplier<Codec>` loot modifier, lodestone NBT, a hand-laid screen, `recipes/`, `data/forge/loot_modifiers/global_loot_modifiers.json`, a mandatory `pack.mcmeta`. Compiles and runs against CityWorld's **`build/devlibs`** jar; **ship `build/libs`** (reobfuscated). |

Each line's `cityworld_jar` in `gradle.properties` points at that CityWorld worktree's jar. All six self-tests
passed on 2026-10-17 against CityWorld dev builds carrying the 6.6.0 API.

### Fabric lines (since 1.1.0)

Six more branches, `mc<version>-fabric`, each off its NeoForge or Forge line, in
`../CityWorld-Compass-worktrees/mc<version>-fabric`; the jar is `cityworld_compass-<v>+mc<mc>-fabric.jar`. Loom
(`fabric-loom` with Mojang mappings on 1.20.1, 1.21.1 and 1.21.11; `net.fabricmc.fabric-loom`, no mappings line, on
26.x), compiled against that CityWorld Fabric worktree's jar. Needs CityWorld 7.7.1+ (its first Fabric release).
`Search`, the screen, the item and the assets are the NeoForge line's; what differs:

- **No config system**: `Config` reads and writes `config/cityworld_compass-startup.toml` itself (`-common.toml` on
  1.20.1), the NeoForge file's name and keys.
- **No loot modifiers**: `CityWorldChestLoot` adds a pool to every `cityworld:chests/*` table (never `_extra`) that
  rolls the table `cityworld_compass:chests/urban_compass`, where the 0.005 chance is. 26.3's loot JSON takes ONE
  `"condition": {...}`: the older `"conditions"` list is silently ignored there (the self-test read 4000 of 4000).
- **Networking**: `PayloadTypeRegistry` with `ServerPlayNetworking` / `ClientPlayNetworking` (1.20.1: `FabricPacket`
  and `PacketType`); the client half is a `ClientModInitializer`.
- **Testing**: `scripts/selftest.sh <jdk21|jdk25> [port]` there runs a PRODUCTION Fabric server (`gradlew
  runSelfTest`: the jar as shipped). A server proves nothing about a client: `gradlew prodClient` with
  `devtools/shotmod-fabric` (CityWorld's screenshot helper plus `useitem` and `enter`) drives a production client;
  the rig is on Vivo at `~/dev/CityWorld-addons-fabric` (`go.sh <line> <shots file>`).

A fix lands on `mc26.2` and goes to the other eleven lines. The NeoForge and Fabric self-tests take a port, so one
of each can run at once on different ports.

## Releasing

**A release is twelve jars** (six NeoForge/Forge, six Fabric) on one GitHub release; the upload script reads the
loader from a jar's `-fabric` suffix (Fabric tag, Fabric API as a second required dependency).

**1.1.0 is released** (2026-12-25): tag `v1.1.0` (`214230e` on `mc26.2`), CurseForge files 10590001–10590018 (twelve:
Fabric and NeoForge/Forge on six versions), the first Fabric jars and "Seeking the nearest city" (it read "nearest
Nearest city"). Built against CityWorld 8.0.0 (ranges `[6.6.0,)` and, on Fabric, `>=7.7.1`). All twelve self-tests
PASS, halt/exit scan 0, and the jars were rebuilt from the release commits and compared entry by entry with the
tested ones (only the manifest differed). Seen on production Fabric clients on Vivo: the screen, the pick and the
needle on all six lines, the new wording on 26.1.

**1.0.1 is released** (2026-12-08): tag `v1.0.1` (`7eff547` on `mc26.2`), CurseForge files 10139901–10139906, the
search hardening, built against CityWorld 7.4.0 (range still `[6.6.0,)`). The self-test's loot-rate check now rolls
`getRandomItems(params, seed)`: on the level random it raced the server thread and vanilla's threading detector threw
(1.20.1, 2026-12-08). The release announcer is run by hand after each release, as for CityWorld.

**1.0.0 is released** (2026-10-18): tag `v1.0.0` (`7740b169` on `mc26.2`), CurseForge project **1752214** (https://www.curseforge.com/minecraft/mc-mods/cityworld-urban-compass), files
9240462–9240467, built against the released CityWorld 6.6.0 jars (six self-tests PASS without `CW_RANGE`, halt/exit scan
0, the 1.20.1 jar's overrides SRG-named). GitHub: https://github.com/Sablednah/CityWorld-Compass (public, default
branch `mc26.2`). Publishing a GitHub release with the six jars fires `.github/workflows/curseforge.yml`
(`scripts/curseforge-upload.sh`: loader by line, Java 17/21/25, CityWorld as a required dependency; the token and the
project ID are repository secrets).

Release day: `mod_version` on every branch, a CHANGELOG heading, self-test every line (one at a time), build (ship
`build/libs`; on 1.20.1 check the overrides with `javap -p` for `m_…_` names), push the branches, `git tag -a`,
`gh release create --verify-tag` with the six jars. Then: `mod_version` on every branch, `cityworld_version_range=[6.6.0,)`, point `cityworld_jar` at
the 6.6.0 jars, self-test every line, build, tag, a release with the six jars. `CURSEFORGE.md` is the store page.
