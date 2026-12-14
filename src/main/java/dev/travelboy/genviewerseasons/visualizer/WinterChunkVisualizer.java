package dev.travelboy.genviewerseasons.visualizer;

import dev.travelboy.genviewerseasons.SeasonalClimate;
import io.github.notenoughmail.tfcgenviewer.api.DrawParallelism;
import io.github.notenoughmail.tfcgenviewer.api.MutableImage;
import io.github.notenoughmail.tfcgenviewer.api.cache.ChunkDataProvider;
import io.github.notenoughmail.tfcgenviewer.api.color.Colors;
import io.github.notenoughmail.tfcgenviewer.api.scale.ChunkScale;
import io.github.notenoughmail.tfcgenviewer.api.scale.ImageSize;
import io.github.notenoughmail.tfcgenviewer.api.visualizer.ITFCChunkVisualizerType;
import io.github.notenoughmail.tfcgenviewer.api.visualizer.IVisualizerType;
import io.github.notenoughmail.tfcgenviewer.impl.visualizers.region.TemperatureVisualizer;
import net.dries007.tfc.world.TFCChunkGenerator;
import net.dries007.tfc.world.chunkdata.ChunkData;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/**
 * Chunk Scale "Winter Low": the coldest point of the year at sea level over land, one pixel per chunk, read at the
 * chunk's centre like GenViewer's own chunk Temperature layer.
 */
public class WinterChunkVisualizer implements ITFCChunkVisualizerType.Simple<ChunkDataProvider.Region> {
    @Override
    public ChunkDataProvider.Region createCache(RegistryAccess registryAccess, TFCChunkGenerator generator, ImageSize size, long worldSeed,
                                                IVisualizerType.NoneOpt options, DrawParallelism parallelism) {
        return ChunkDataProvider.tfcRegion(worldSeed, generator, parallelism.parallel());
    }

    @Override
    public void draw(int imageX, int imageY, MutableImage image, int xPos, int zPos,
                     IVisualizerType.DrawInfo<TFCChunkGenerator, ChunkDataProvider.Region, ChunkScale, IVisualizerType.NoneOpt> info) {
        ChunkData data = info.cache().create(xPos, zPos);
        if (info.cache().isOceanBiome(xPos, zPos, false)) {
            Colors.fillOcean((data.getRainVariance(7, 7) + 1f) / 2f, imageX, imageY, image, info);
        } else {
            int z = info.pixelResolutionToBlock(zPos, true);
            float low = SeasonalClimate.low(data.getAverageSeaLevelTemp(7, 7), z, info.settings().temperatureScale());
            int color = TemperatureVisualizer.TEMPERATURE.get().color(Mth.clampedMap(low, -25f, 35f, 0f, 1f), info);
            image.setPixel(imageX, imageY, color);
        }
    }

    @Override
    public Component colorKey(RegistryAccess registryAccess, ChunkDataProvider.Region cache) {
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
