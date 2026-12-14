package dev.travelboy.genviewerseasons;

import net.dries007.tfc.util.Helpers;

/**
 * TFC 3.2's overworld temperature over the year at sea level (Y 63), without the day-to-day part.
 * <p>
 * From {@code OverworldClimateModel} in TFC 3.2: the temperature at a spot is its yearly average (from chunk data) plus
 * {@code monthFactor * triangle(-3, 15, 1 / (2 * scale), z)}, plus a daily part. At Y 63 the monthly part counts in
 * full. The month factor runs from -1 (start of January) to 1 (start of July). Unlike TFC 4, the triangle here is always
 * between 12 and 18, so every place swings by 12 to 18 degrees and January is always the cold end. The daily part is
 * {@code (r1 - r2 + 0.3 * hour) * 3}, about 3 degrees either way.
 */
public final class SeasonalClimate {
    private SeasonalClimate() {}

    /** The monthly part at the start of July (month factor 1). */
    public static float julySwing(int z, float temperatureScale) {
        if (temperatureScale == 0) {
            return 0;
        }
        return Helpers.triangle(-3f, 15f, 1f / (2f * temperatureScale), (float) z);
    }

    /** Coldest point of the year at sea level. */
    public static float low(float average, int z, float temperatureScale) {
        return average - Math.abs(julySwing(z, temperatureScale));
    }

    /** Warmest point of the year at sea level. */
    public static float high(float average, int z, float temperatureScale) {
        return average + Math.abs(julySwing(z, temperatureScale));
    }

    /** True when January is the cold end of the year at this z (always, in TFC 3.2). */
    public static boolean coldInJanuary(int z, float temperatureScale) {
        return julySwing(z, temperatureScale) >= 0;
    }
}
