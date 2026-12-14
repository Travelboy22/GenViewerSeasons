# GenViewer Seasons Showcase: how it was built

World "GenViewer Seasons Showcase": preset `tfc:overworld`, seed 12345, creative, cheats on. Zips in
`_FINALS/showcase/` (`GenViewerSeasons-showcase-world.zip` for 1.21.1, `-1.20.1.zip` for 1.20.1). The dev game's
`run/saves` has a copy, and `run/mods` has GenViewer Marker so both add-ons show together.

1. Create the world with the test bridge (`mc_create_world`, preset `tfc:overworld`, seed 12345, creative).
2. 1.21.1 only: `/tfcgenviewer disable_permissions`, so the map's coordinates step shows.
3. Find dry ground near spawn (1.21.1 spawn is in a tree: `/spreadplayers -1035 690 0 12 false @s` landed at
   -1036.5 68 699.5). Set the world spawn there.
4. Four oak signs 3 blocks south of spawn, `rotation=8`, placed with
   `execute positioned <x> <y> <z> positioned over motion_blocking_no_leaves run setblock ~ ~ ~ ...`.
   The player faces south, so the first sign gets the highest x:
   - "GenViewer / Seasons / Press K for / the world map"
   - "Pick a map: / Winter Low or / Summer High / (after Temp.)"
   - "Click the map: / 1 coordinates / 2 biome / 3 the year" (1.20.1: "2 colour band")
   - "The year: sea / level average, / low and high / 4th click clears"
5. Clear plants between spawn and the signs with `fill ... minecraft:air` (two blocks high above the ground).
6. 1.21.1: `/time set day` (TFC rejects numeric times).
