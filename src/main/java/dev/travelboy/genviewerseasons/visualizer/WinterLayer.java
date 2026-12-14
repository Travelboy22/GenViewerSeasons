package dev.travelboy.genviewerseasons.visualizer;

import net.minecraft.network.chat.Component;

/** Name, description and list position shared by both scales of the Winter Low layer. */
final class WinterLayer {
    static final Component NAME = Component.translatable("genviewerseasons.visualizer.winter_low");
    static final Component DESCRIPTION = Component.translatable("genviewerseasons.visualizer.winter_low.description");
    /** Just after GenViewer's Temperature layer (30). */
    static final int SORT = 31;

    private WinterLayer() {}
}
