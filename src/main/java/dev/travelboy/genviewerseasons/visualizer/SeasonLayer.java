package dev.travelboy.genviewerseasons.visualizer;

import dev.travelboy.genviewerseasons.SeasonalClimate;
import net.minecraft.network.chat.Component;

/** The two seasonal layers: name, description, list position and which end of the year they show. */
public enum SeasonLayer {
    /** Coldest point of the year at sea level. Just after GenViewer's Temperature layer (30). */
    WINTER_LOW("winter_low", 31),
    /** Warmest point of the year at sea level. */
    SUMMER_HIGH("summer_high", 32);

    public final String id;
    final Component name;
    final Component description;
    final int sort;

    SeasonLayer(String id, int sort) {
        this.id = id;
        this.name = Component.translatable("genviewerseasons.visualizer." + id);
        this.description = Component.translatable("genviewerseasons.visualizer." + id + ".description");
        this.sort = sort;
    }

    /** This layer's temperature at sea level from the yearly average at block z. */
    public float at(float average, int z, float temperatureScale) {
        return this == WINTER_LOW ? SeasonalClimate.low(average, z, temperatureScale) : SeasonalClimate.high(average, z, temperatureScale);
    }
}
