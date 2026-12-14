package dev.travelboy.genviewerseasons.client;

import net.dries007.tfc.world.ChunkGeneratorExtension;

/** Added to GenViewer's PreviewPane by {@code PreviewPaneMixin}: the screens tell the pane which world it shows. */
public interface SeasonalPane {
    void genviewerseasons$setWorld(ChunkGeneratorExtension generator, long worldSeed);
}
