# Changelog

## 1.0.0 (NeoForge 1.21.1 and Forge 1.20.1)
- New map layers "Winter Low" and "Summer High" in Grid Scale and Chunk Scale: the coldest and the warmest time of
  year at sea level over land, in the same colours as GenViewer's Temperature layer.
- New third click step on the map: after the coordinates and the colour description (the biome on biome layers), a
  click shows the hovered spot's temperature over the year at sea level (Y 63): the yearly average, the low and the
  high, with the months they fall in. The next click clears it.
- Works with any pack: averages come from TFC world generation with the world's own settings, and on 1.21.1 the
  in-game viewer takes winter and summer from the world's own climate model, so modded TFC seasons are followed.
- Forge 1.20.1 (TFC GenViewer 1.5.1, TFC 3.2.30): the two maps in Grid Scale and the same click step, client side only.
