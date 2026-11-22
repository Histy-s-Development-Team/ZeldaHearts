# Zelda Hearts (compat fork)

A recompilable source tree for [Zelda Hearts](https://www.curseforge.com/minecraft/mc-mods/zelda-hearts) by Dogthehog007
(`loz_hearts-1.2.jar`, CurseForge file 9146437, NeoForge 1.21.1, made with MCreator), plus HUD compatibility work.

The mod id, package names, items and saved data are unchanged, so the built jar is a drop-in replacement for the original.

## Provenance

- `original/loz_hearts-1.2.jar` is the upstream jar (sha256 `263a5cfb97c6a0fda588d027159618e2c6bf1232cd395975515cdca7322cfa86`).
- `decompiled/` is the raw Vineflower 1.11.1 output, kept for diffing. Both folders are git-ignored.
- `src/` started as that output. Only three kinds of edits were needed to compile it:
  - the two config classes had their static initializers reordered by the decompiler (`SPEC = BUILDER.build()` ran before
    any `define`); the order was restored from the bytecode,
  - generic casts lost to erasure (`LozHeartsMod`, `LozHeartsModVariables`, the two loot procedures).
- Re-decompiling the baseline build matches the original except for javac merging nested `if`s.

The original declares no license ("Not specified" means all rights reserved). Check with the author before publishing
this source or a build of it.

## Building

Requires a JDK 21+ to run Gradle (JDK 21 for compiling is fetched automatically).

```
./gradlew build                          # jar in build/libs
./gradlew runClient                      # dev client with every integration target installed
./gradlew runClient -PnoCompatMods       # dev client with none of them, in run-nocompat/
./gradlew runClient -PquickPlayWorld=X   # load straight into singleplayer world X
./gradlew runClient -PtempMod=tan        # add Tough As Nails (one temperature mod per test run)
./gradlew runClient -PtempMod=coldsweat  # add Cold Sweat instead
```

The dev client runs AppleSkin, Overflowing Bars, The Aether, The Undergarden, Eidolon: Repraised, Farmer's Delight,
Overeating Plus, Cloth Config and Configured. Legendary Survival Overhaul is compiled against but left out of the dev
client for now, to show its integration stays optional (uncomment its `compatRuntime` line to test it again). Temperature
mods are added one at a time with `-PtempMod`. Dev-only details:
- The dev client runs NeoForge `neo_version` (21.1.267, the latest for 1.21.1). The built mod accepts
  `neo_version_range`, `[21.1.264,)`: 21.1.264 is the first build with a security fix.
- The Aether bundles Accessories built for the release Minecraft jar, and its mixins fail in the recompiled dev jar.
  Like Aether's own build (`accessories_dev_version` on `1.21.1-develop`), the dev client adds the newer Accessories
  `1.1.0-beta.49` standalone, which NeoForge loads instead of the bundled copy.
- `applyDevConfigs` runs before `runClient` and pins these settings in `run/config` (the list is `devConfigs` in
  `build.gradle`):
  - The Aether, "Use default Accessories' menu" = `true`: always use Accessories' own screen.
  - Legendary Survival Overhaul, "Absorption Effect Override" = `false`: golden apples and the like give vanilla
    absorption (gold hearts) instead of being turned into LSO shield health.

`tools/generate_overflow_textures.py` (needs Pillow) regenerates the extra HUD textures from the original heart art.

## What changed in the HUD

The original drew hearts and armor from `RenderGuiEvent.Pre` at fixed screen positions, before any GUI layer ran. Other
HUD mods could not see or stack against it. Now:

- Health and armor are proper GUI layers (`loz_hearts:health`, `loz_hearts:armor`) placed right above the vanilla
  layers they replace. They start at `Gui.leftHeight` and advance it, so anything stacked above the hotbar on the left
  lines up.
- The vanilla `player_health` layer is cancelled at `HIGHEST` priority, so mods that take it over at normal priority
  never draw a second health bar.
- Visibility follows vanilla: hidden with F1, and only shown in game modes that can take damage. This replaces the
  original's player-list game mode lookup, which could crash when there was no connection.
- One container per 4 max health, rounded up. The original drew an extra container when max health was 2 or 3 above a
  multiple of 4.

## Integrations

Each one only loads when its mod is present, and each can be turned off in the client config (`[compat]`).

| Mod | What happens |
| --- | --- |
| AppleSkin | Its "health restored by this food" preview drew vanilla half hearts at vanilla positions. It is now cancelled and redrawn as flashing quarter hearts on the Zelda bar. |
| Overflowing Bars | Health and armor stack by Overflowing Bars' own rules, in 4-piece icons. There is one row of 10 icons (40 points), and everything past it is drawn as layers over the same row. Each layer gets its own colour, drawn over the colour before it. Hearts go orange, yellow, lime, teal, blue, purple, pink, then repeat; armor goes cyan, gold, lime, purple, red. Turning off `overflowing__bars__layer__colors` gives Overflowing Bars' exact look: every layer orange (hearts) or cyan (armor) over the normal look, with only the row count showing which layer you're on. Its `colorize_first_row`, `inverse_coloring`, `skip_empty_armor_points`, `allow_layers` and `allow_count` settings are followed. Per-layer colours aren't used with `inverse_coloring`. Absorption layers use the heart colours, and poison, wither and frost recolor absorption too. Status and modded hearts keep their own look on every layer. Its own toughness bar is left as is. |
| Legendary Survival Overhaul | With the health overhaul on, broken hearts (2 points each) show as cracked containers after the normal ones, then shield health as blue quarter hearts, then absorption. LSO's own `health_overhaul` layer is hidden. Body-part damage is not handled. |
| The Undergarden | Nothing Undergarden-specific is read. The Zelda bar now picks hearts like vanilla (poison, then wither, then frozen) and fires NeoForge's `PlayerHeartTypeEvent`, which is how Virulence swaps in its `UNDERGARDEN_VIRULENT` heart type. That type gets purple quarter hearts. Any other mod that uses the event gets normal hearts until it is mapped (`FourWayHealthBarOverlay.registerHeartType`). |
| Eidolon: Repraised | Ethereal health shows as lavender quarter hearts over their own dark containers, after all other hearts, with containers up to max ethereal health. Chilled frosts the filled health hearts. Eidolon's `eidolon_repraised:hearts` layer is hidden. |
| Farmer's Delight | Comfort's sheen sweeps across the bottom row of Zelda hearts, under the same conditions as Farmer's Delight. It uses Farmer's Delight's own sheen sprite at runtime, since the Zelda heart outline matches vanilla's. `farmersdelight:comfort` is hidden. |
| Overeating Plus | Fat armor is drawn over the health hearts from the left, with Overeating's own fat containers past them when capacity is bigger. The icons are built at runtime from Overeating's own sprites in its installed jar (`textures/gui/heart/fh_full`, `fh_hardcore_full`, `fh_container`, `fh_container_hardcore`). Overeating is All Rights Reserved, so none of its art is shipped, and resource packs that retexture it apply. Its fat heart is cut into quarters along the Zelda heart pieces; its plumper outline goes to the nearest piece. Over normal hearts it keeps Overeating's orange. Over any other heart (status, modded such as virulent or overheated, or an Overflowing Bars layer colour) it keeps Overeating's shading recoloured to that heart's main colour, matched per slot to the heart in front. Hardcore uses Overeating's hardcore fat heart. With The Aether installed too, a Life Shard aura over a fat heart follows the fat heart's plumper outline instead of the Zelda heart's (built at runtime the same way, coloured from the matching Aether outline), only on the part the fat covers. Overeating only builds fat armor while the player is at full health. Absorption follows after. Overeating's fat and relocated-absorption layers are hidden, and its upward push of the vanilla armor and air layers is undone, since the Zelda bar reserves those rows itself. |
| Tough As Nails | Hyperthermia: while TAN considers the player fully hyperthermic, normal hearts become overheated quarter hearts (a fire gradient in TAN's colours), the same rule as TAN's own `Gui` mixin. That mixin only reaches vanilla's heart drawing, which the Zelda bar replaces. Poisoned, withered and frozen hearts keep their look, as in TAN. They come with hardcore and fat armor variants. Hypothermia freezes the player the vanilla way, so frozen hearts show with no extra work. TAN holds an icy player right at the freezing threshold, and its client dips just below it every other tick. So frozen hearts stay for a few ticks after the player last showed as fully frozen, instead of flashing. |
| Cold Sweat | Frozen health: when the player is cold, Cold Sweat freezes part of max health. The amount is max health × `hearts_freezing_percentage` (default 0.5) × how far body temperature is into the freezing range (-50 to -100), the same as its `FreezeHeartsEffect`. It covers the first hearts: light ice over the frozen part that has health, dark ice over the frozen part that doesn't, in Cold Sweat's ice colours, cut to the quarter and with a hardcore form. Cold Sweat hooks vanilla's heart drawing, which the Zelda bar replaces, so this is drawn by the Zelda bar instead. Its `show_frozen_health` client setting is followed. Fat armor and the Aether aura draw on top. Test with `/temp set @s -100`. |
| The Aether | Uses Aether's own data and switches (`AetherOverlays#renderSilverLifeShardHearts` on `1.21.1-develop`): Aether's `enable_silver_hearts`, at least one Life Shard used, and the health its Life Shard modifier adds. That much health shows as a silver aura over your first hearts: 10 Life Shards = 20 health = the first 5 Zelda hearts. It works on any Overflowing Bars layer. It's drawn last, on top of everything in those slots (layer colours, fat armor, frost), and its see-through centre shows the heart beneath. It only stays on hearts you still have, so dropping below that much health shrinks it, cut to the quarter. It's tinted for poison, wither and frost like Aether's. Aether's own `silver_life_shard_hearts` layer is hidden. Compiled against Aether and Nitrogen, neither bundled. |

Malum's Soul Ward needs nothing: it is a separate shield icon placed by Malum's own `shieldX` / `shieldY` config, not
part of the heart bar.

Heart status now follows vanilla's order (poison, then wither, then frozen). The original checked frozen first, so the
two differ only when frozen and poisoned at once.

When Overflowing Bars is installed it normally hides AppleSkin's health preview. Zelda Hearts lets it run again, because
the preview is now drawn on the Zelda bar.

The Life Shard frames, shield, broken, virulent, overheated, Cold Sweat ice, ethereal and chilled heart textures are generated placeholders in the original's pixel style. Swap in
hand-drawn versions under `textures/screens/` if you want.

## Heart Container drops from bosses

Every boss drops one Heart Container, found automatically through the shared `c:bosses` entity tag. NeoForge puts the
Ender Dragon and the Wither in it, and mods tag their own bosses there: The Aether (Slider, Valkyrie Queen, Sun Spirit)
and The Undergarden (Forgotten Guardian) already do. The server config's `boss__can__drop` list adds bosses a mod didn't
tag, and `boss__tag__drops` turns the automatic detection off. A boss on both still drops a single Heart Container.
(The original rolled once per matching list entry, so a duplicated entry meant duplicate drops.) The Ender Dragon's
killing blow fires the death event before its dying animation, so it drops normally. Only `/kill` skips that.

### Game tests

`./gradlew runGameTestServer -PnoCompatMods` runs the game tests in `src/gametest` (they never ship in the jar).
They check that:
- the Wither and the Ender Dragon each drop exactly one Heart Container, and a Pig drops none
- bosses are found from the tag alone, with an empty list
- with the tag off, the list still works, matching ids ignoring case and stray spaces
- a mob listed as `Minecraft:Zombie ` still drops a Heart Piece

## Bugs fixed from the original

- Every login, respawn and Heart Container use sent a red `error` chat message to all players
  (`PlayerJoinWorldFirstTimeSetHealthProcedure`, `OnDealthSetHealthProcedure`, `HeartContainerUsedProcedure`). Removed.
- The default boss drop list said `Minecraft:ender_dragon`, and entity ids only matched exactly, so the dragon never
  dropped a Heart Container. The default is now lowercase. Both drop lists now match ids case-insensitively and ignore
  stray spaces, so existing configs with the old value also work.

## Known issues in the original, not yet fixed

- The Heart Container's effect runs on the client as well as the server.
