package dev.travelboy.genviewerseasons.client;

import org.jetbrains.annotations.Nullable;

import dev.travelboy.genviewerseasons.SeasonalClimate;
import net.dries007.tfc.util.climate.Climate;
import net.dries007.tfc.util.climate.ClimateModel;
import net.dries007.tfc.util.climate.OverworldClimateModel;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.Level;

/**
 * The climate model of the world the player is in, as the server sent it to the client (with the world's temperature
 * scale). TFC's {@code OverworldClimateModel.getAverageMonthlyTemperature} gives the sea-level temperature for a month
 * factor without the daily part, and goes through the model's own seasonal code, so a mod or pack that changes TFC's
 * seasons by a mixin or a subclass is followed. Other kinds of climate model have no such method; for them the maps
 * use TFC's formula.
 */
public final class WorldSeasons {
    private WorldSeasons() {}

    @Nullable
    public static SeasonalClimate.MonthlyModel ofCurrentLevel() {
        Level level = Minecraft.getInstance().level;
        if (level == null) {
            return null;
        }
        ClimateModel model = Climate.get(level);
        if (model instanceof OverworldClimateModel overworld) {
            return (z, average, monthFactor) -> overworld.getAverageMonthlyTemperature(z, 63, average, monthFactor, false);
        }
        return null;
    }
}
