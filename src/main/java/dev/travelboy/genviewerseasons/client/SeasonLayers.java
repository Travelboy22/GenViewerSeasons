package dev.travelboy.genviewerseasons.client;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.notenoughmail.tfcgenviewer.color.Colors;
import com.notenoughmail.tfcgenviewer.util.ColorUtil;
import com.notenoughmail.tfcgenviewer.util.VisualizerType;
import dev.travelboy.genviewerseasons.SeasonLayer;
import dev.travelboy.genviewerseasons.mixin.VisualizerTypeAccessor;
import net.dries007.tfc.world.region.Units;
import net.minecraft.util.Mth;

/**
 * Adds "Winter Low" and "Summer High" to GenViewer 1.5.1's map types.
 * <p>
 * GenViewer's {@link VisualizerType} is a Forge extensible enum, so new constants are made through its {@code create}
 * method. Its own list of types ({@code VALUES}) is fixed when the enum loads, so the new ones are added to every
 * list GenViewer turns into the map type button (see {@code VisualizerTypeMixin}), right after Temperature and only
 * where Temperature is offered. They draw exactly like GenViewer's Temperature map (same colours, -23 to 33 °C), with
 * the coldest or warmest point of the year at sea level in place of the yearly average.
 */
public final class SeasonLayers {
    private static final Map<SeasonLayer, VisualizerType> TYPES = new EnumMap<>(SeasonLayer.class);
    /** GenViewer's permission bit for its Temperature map; the new maps share it. */
    private static final int TEMPERATURE_PERMISSION = 128;

    private SeasonLayers() {}

    public static void register() {
        for (SeasonLayer layer : SeasonLayer.values()) {
            TYPES.put(layer, VisualizerTypeAccessor.genviewerseasons$create(
                "GENVIEWERSEASONS_" + layer.name(), TEMPERATURE_PERMISSION, "genviewerseasons." + layer.id,
                (x, y, xPos, zPos, generator, region, point, image, colorDescriptors, registryAccess) -> {
                    if (point.land()) {
                        int z = zPos * Units.GRID_WIDTH_IN_BLOCK + Units.GRID_WIDTH_IN_BLOCK / 2;
                        float value = layer.at(point.temperature, z, SettingsHolder.temperatureScale(generator.regionGenerator()));
                        image.setPixel(x, y, Colors.TEMPERATURE.get().getColor(Mth.clampedMap(value, -23f, 33f, 0f, 1f), colorDescriptors));
                    } else {
                        image.setPixel(x, y, Colors.FILL_OCEAN.get().getColor(region != null ? region.noise() / 2.0 : 0.0, colorDescriptors));
                    }
                },
                registryAccess -> ColorUtil.TempKey.get()));
        }
    }

    /** The list with the seasonal maps after Temperature, when Temperature is in it. */
    public static List<VisualizerType> withSeasons(List<VisualizerType> visualizers) {
        if (TYPES.isEmpty() || !visualizers.contains(VisualizerType.TEMPERATURE) || visualizers.containsAll(TYPES.values())) {
            return visualizers;
        }
        List<VisualizerType> out = new ArrayList<>(visualizers.size() + TYPES.size());
        for (VisualizerType type : visualizers) {
            if (!TYPES.containsValue(type)) {
                out.add(type);
            }
            if (type == VisualizerType.TEMPERATURE) {
                out.addAll(TYPES.values());
            }
        }
        return out;
    }
}
