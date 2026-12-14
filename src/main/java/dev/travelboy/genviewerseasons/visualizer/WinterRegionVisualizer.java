package dev.travelboy.genviewerseasons.visualizer;

import dev.travelboy.genviewerseasons.SeasonalClimate;
import io.github.notenoughmail.tfcgenviewer.api.DrawParallelism;
import io.github.notenoughmail.tfcgenviewer.api.MutableImage;
import io.github.notenoughmail.tfcgenviewer.api.cache.RegionPointCache;
import io.github.notenoughmail.tfcgenviewer.api.color.ColorGradientDefinition;
import io.github.notenoughmail.tfcgenviewer.api.color.Colors;
import io.github.notenoughmail.tfcgenviewer.api.scale.GridScale;
import io.github.notenoughmail.tfcgenviewer.api.scale.ImageSize;
import io.github.notenoughmail.tfcgenviewer.api.visualizer.IRegionVisualizerType;
import io.github.notenoughmail.tfcgenviewer.api.visualizer.IVisualizerType;
import io.github.notenoughmail.tfcgenviewer.impl.visualizers.region.TemperatureVisualizer;
import net.dries007.tfc.world.TFCChunkGenerator;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/**
 * Grid Scale "Winter Low": the coldest point of the year at sea level over land, one pixel per region grid cell.
 * Same colours and range as GenViewer's own Temperature layer, so the two compare directly.
 */
public class WinterRegionVisualizer implements IRegionVisualizerType<RegionPointCache, IVisualizerType.NoneOpt> {
    @Override
    public IVisualizerType.NoneOpt createOptions(RegistryAccess registryAccess) {
        return IVisualizerType.NoneOpt.INSTANCE;
    }

    @Override
    public RegionPointCache createCache(RegistryAccess registryAccess, TFCChunkGenerator generator, ImageSize size, long worldSeed,
                                        IVisualizerType.NoneOpt options, DrawParallelism parallelism) {
        return RegionPointCache.of(generator, size, worldSeed);
    }

    @Override
    public void draw(int imageX, int imageY, MutableImage image, int xPos, int zPos,
                     IVisualizerType.DrawInfo<TFCChunkGenerator, RegionPointCache, GridScale, IVisualizerType.NoneOpt> info) {
        RegionPointCache.RegionPoint pair = info.cache().getRegionPoint(imageX, imageY, xPos, zPos);
        if (pair.point().land()) {
            int z = info.pixelResolutionToBlock(zPos, true);
            float low = SeasonalClimate.low(pair.point().temperature, z, info.settings().temperatureScale());
            int color = TemperatureVisualizer.TEMPERATURE.get().color(Mth.clampedMap(low, -25f, 35f, 0f, 1f), info);
            image.setPixel(imageX, imageY, color);
        } else {
            Colors.fillOcean((pair.region().noise() + 1.0) * 0.5, imageX, imageY, image, info);
        }
    }

    @Override
    public Component additionalPreviewInfo(IVisualizerType.DrawInfo<TFCChunkGenerator, RegionPointCache, GridScale, IVisualizerType.NoneOpt> info) {
        return Component.translatable("tfcgenviewer.preview_info.generated_regions", info.cache().visitedRegions());
    }

    @Override
    public Component colorKey(RegistryAccess registryAccess, RegionPointCache cache) {
        return TemperatureVisualizer.COLOR_KEY.colorKey();
    }

    @Override
    public Component name() {
        return WinterLayer.NAME;
    }

    @Override
    public Component description() {
        return WinterLayer.DESCRIPTION;
    }

    @Override
    public int sort() {
        return WinterLayer.SORT;
    }
}
