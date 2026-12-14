# GenViewer Seasons

An add-on for [TFC GenViewer](https://github.com/Notenoughmail/TFCGenViewer) (NeoForge 1.21.1, GenViewer 2.1.2 or
newer, TerraFirmaCraft 4.2.16 or newer) that shows how temperature changes over the year.

By Travelboy22. MIT licence.

## What it adds

### Winter Low and Summer High map layers
Two new layers in both Grid Scale and Chunk Scale, next to GenViewer's own Temperature layer. Winter Low colours land
by the coldest point of the year at sea level, Summer High by the warmest. Both use the same colours and the same -25
to 35 °C range as Temperature, so you can flip between the three and see where winters bite and summers bake. Hovering with the colour description step on shows the band,
for example "-10 to -5 °C".

### Third click step: temperature over the year
Clicking the map cycles what the mouse shows. GenViewer has coordinates, then the colour's description (the biome on
the biome layers), then nothing. This add-on puts one more step before nothing:

1. Coordinates
2. Colour description (biome)
3. **Sea level, over the year**: the yearly average, the low and the high, with the month each falls in
4. Nothing

The numbers are for sea level (Y 63) and come from TFC's own climate code. Real days also vary by about 3 °C either
way, which the tooltip notes ("±3 °C day to day").

## How TFC's temperature works (TFC 4.2)
- Each spot has a yearly average at sea level, set by world generation (mostly by Z, milder near oceans).
- On top of that comes a seasonal part that also depends only on Z: `month factor × triangle(-18, 0, 1/(4 × scale), z - scale/2)`.
  The month factor runs from -1 at the start of January to 1 at the start of July. With a temperature scale of 20000,
  there is no season at Z 10000, ±9 °C at Z 0 and ±18 °C at Z -10000. Past the hot band the hemispheres swap and
  July becomes the cold month.
- A daily part of about ±3 °C is random per day, so it is not mapped.
- Higher up it gets colder (about 0.16 °C a block above Y 63). This add-on shows sea level only.

## Servers
- The click step works on the client alone, also on servers without this mod.
- The Winter Low and Summer High layers need the mod on the server too: GenViewer only offers layers the server knows. On a dedicated
  server GenViewer also needs its own permissions set up (`/tfcgenviewer disable_permissions`, or allow layers one
  by one).

## Works with
GenViewer Marker: both add-ons hook into GenViewer's map widget in separate places and run side by side.

## KubeJS and data
Nothing to script: the add-on reads TFC's climate and draws on GenViewer's screen. There are no items, blocks, tags or
recipes.

## Building
`./gradlew build` (Java 21). GenViewer is in `libs/` (MIT, see `libs/NOTICE.md`); TFC and Patchouli come from the
Modrinth maven. `./gradlew runGameTestServer` runs the game tests.
