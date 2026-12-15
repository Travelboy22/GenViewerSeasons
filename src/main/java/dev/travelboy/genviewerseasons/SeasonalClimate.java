package dev.travelboy.genviewerseasons;

import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.util.Helpers;

/**
 * TFC 4.2's overworld temperature over the year at sea level (Y 63), without the day-to-day part.
 * <p>
 * From {@code OverworldClimateModel}: the temperature at a spot is its yearly average (from chunk data) plus a monthly
 * part, {@code monthFactor * triangle(-18, 0, 1 / (4 * scale), z - scale / 2)}, plus a daily part. At Y 63 the monthly
 * part counts in full. The month factor runs from -1 (start of January) to 1 (start of July), so the coldest and
 * warmest points of the year are the temperatures at those two factors. The daily part is
 * {@code (r1 - r2 + 0.3 * hour) * 3}, about 3 degrees either way, random per day, so it is only mentioned, not shown.
 * <p>
 * In the in-game viewer the client sets {@link #worldModel} to the world's own climate model, so a pack or mod that
 * changes TFC's seasons (a mixin into or a subclass of {@code OverworldClimateModel}) is followed. Without one (the
 * world-creation preview, or a world with a different kind of climate model) TFC's formula above is used.
 */
public final class SeasonalClimate {
    private SeasonalClimate() {}

    /** A world's temperature at sea level for a yearly average and a month factor (-1 January, 1 July). */
    @FunctionalInterface
    public interface MonthlyModel {
        float seaLevel(int z, float average, float monthFactor);
    }

    /** The climate model of the world the in-game viewer shows, or null to use TFC's formula. */
    @Nullable
    public static volatile MonthlyModel worldModel;

    /** The monthly part at the start of July (month factor 1) in TFC's formula. Positive means January is the cold end. */
    public static float julySwing(int z, float temperatureScale) {
        if (temperatureScale == 0) {
            return 0;
        }
        return Helpers.triangle(-18f, 0f, 1f / (4f * temperatureScale), (float) z - temperatureScale / 2f);
    }

    /** Sea-level temperature at a month factor: the world's model when there is one, else TFC's formula. */
    public static float seaLevel(float average, int z, float temperatureScale, float monthFactor) {
        MonthlyModel model = worldModel;
        if (model != null) {
            try {
                return model.seaLevel(z, average, monthFactor);
            } catch (RuntimeException e) {
                worldModel = null; // a model that can't answer: fall back to the formula from now on
            }
        }
        return average + monthFactor * julySwing(z, temperatureScale);
    }

    /** Coldest point of the year at sea level. */
    public static float low(float average, int z, float temperatureScale) {
        return Math.min(seaLevel(average, z, temperatureScale, -1f), seaLevel(average, z, temperatureScale, 1f));
    }

    /** Warmest point of the year at sea level. */
    public static float high(float average, int z, float temperatureScale) {
        return Math.max(seaLevel(average, z, temperatureScale, -1f), seaLevel(average, z, temperatureScale, 1f));
    }

    /** True when January is the cold end of the year at this z. */
    public static boolean coldInJanuary(float average, int z, float temperatureScale) {
        return seaLevel(average, z, temperatureScale, -1f) <= seaLevel(average, z, temperatureScale, 1f);
    }
}
