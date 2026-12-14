package dev.travelboy.genviewerseasons;

import net.dries007.tfc.util.Helpers;

/**
 * TFC 4.2's overworld temperature over the year at sea level (Y 63), without the day-to-day part.
 * <p>
 * From {@code OverworldClimateModel}: the temperature at a spot is its yearly average (from chunk data) plus a monthly
 * part, {@code monthFactor * triangle(-18, 0, 1 / (4 * scale), z - scale / 2)}, plus a daily part. At Y 63 the monthly
 * part counts in full. The month factor runs from -1 (start of January) to 1 (start of July), so the coldest and
 * warmest points of the year are the average minus and plus the size of that triangle. Where the triangle is negative
 * (the other hemisphere) January is the warm end. The daily part is {@code (r1 - r2 + 0.3 * hour) * 3}, about 3 degrees
 * either way, random per day, so it is only mentioned, not shown.
 */
public final class SeasonalClimate {
    private SeasonalClimate() {}

    /** The monthly part at the start of July (month factor 1). Positive means January is the cold end. */
    public static float julySwing(int z, float temperatureScale) {
        if (temperatureScale == 0) {
            return 0;
        }
        return Helpers.triangle(-18f, 0f, 1f / (4f * temperatureScale), (float) z - temperatureScale / 2f);
    }

    /** Coldest point of the year at sea level. */
    public static float low(float average, int z, float temperatureScale) {
        return average - Math.abs(julySwing(z, temperatureScale));
    }

    /** Warmest point of the year at sea level. */
    public static float high(float average, int z, float temperatureScale) {
        return average + Math.abs(julySwing(z, temperatureScale));
    }

    /** True when January is the cold end of the year at this z. */
    public static boolean coldInJanuary(int z, float temperatureScale) {
        return julySwing(z, temperatureScale) >= 0;
    }
}
