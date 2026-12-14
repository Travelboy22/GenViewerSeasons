package dev.travelboy.genviewerseasons;

/** The two seasonal map types and which end of the year each shows. */
public enum SeasonLayer {
    /** Coldest point of the year at sea level. */
    WINTER_LOW("winter_low"),
    /** Warmest point of the year at sea level. */
    SUMMER_HIGH("summer_high");

    public final String id;

    SeasonLayer(String id) {
        this.id = id;
    }

    /** This layer's temperature at sea level from the yearly average at block z. */
    public float at(float average, int z, float temperatureScale) {
        return this == WINTER_LOW ? SeasonalClimate.low(average, z, temperatureScale) : SeasonalClimate.high(average, z, temperatureScale);
    }
}
