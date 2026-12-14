package dev.travelboy.genviewerseasons.client;

import net.dries007.tfc.world.settings.Settings;
import org.jetbrains.annotations.Nullable;

/** Added to TFC's RegionGenerator by {@code RegionGeneratorMixin}: the world settings it was made from. */
public interface SettingsHolder {
    @Nullable
    Settings genviewerseasons$settings();

    /** The temperature scale of the world a region generator belongs to (TFC's default 20000 when unknown). */
    static float temperatureScale(Object regionGenerator) {
        Settings settings = regionGenerator instanceof SettingsHolder holder ? holder.genviewerseasons$settings() : null;
        return settings != null ? settings.temperatureScale() : 20000f;
    }
}
