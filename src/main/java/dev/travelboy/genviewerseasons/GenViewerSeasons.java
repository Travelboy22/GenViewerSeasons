package dev.travelboy.genviewerseasons;

import dev.travelboy.genviewerseasons.visualizer.SeasonChunkVisualizer;
import dev.travelboy.genviewerseasons.visualizer.SeasonLayer;
import dev.travelboy.genviewerseasons.visualizer.SeasonRegionVisualizer;
import io.github.notenoughmail.tfcgenviewer.api.GenViewerAPI;
import io.github.notenoughmail.tfcgenviewer.api.visualizer.IVisualizerType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * GenViewer Seasons: seasonal temperature for TFC GenViewer.
 * <p>
 * Adds the "Winter Low" and "Summer High" map layers (Grid Scale and Chunk Scale) and, on the client, a third click step on the map
 * that shows the hovered spot's temperature over the year at sea level. The layers are registered on both sides because
 * GenViewer's server checks which layers it knows before it lets a client draw them; the click step is client only.
 */
@Mod(GenViewerSeasons.MOD_ID)
public final class GenViewerSeasons {
    public static final String MOD_ID = "genviewerseasons";

    private static final DeferredRegister<IVisualizerType<?, ?, ?, ?>> VISUALIZERS = DeferredRegister.create(GenViewerAPI.VISUALIZER, MOD_ID);
    public static final DeferredHolder<IVisualizerType<?, ?, ?, ?>, SeasonRegionVisualizer> WINTER_REGION = region(SeasonLayer.WINTER_LOW);
    public static final DeferredHolder<IVisualizerType<?, ?, ?, ?>, SeasonChunkVisualizer> WINTER_CHUNK = chunk(SeasonLayer.WINTER_LOW);
    public static final DeferredHolder<IVisualizerType<?, ?, ?, ?>, SeasonRegionVisualizer> SUMMER_REGION = region(SeasonLayer.SUMMER_HIGH);
    public static final DeferredHolder<IVisualizerType<?, ?, ?, ?>, SeasonChunkVisualizer> SUMMER_CHUNK = chunk(SeasonLayer.SUMMER_HIGH);

    private static DeferredHolder<IVisualizerType<?, ?, ?, ?>, SeasonRegionVisualizer> region(SeasonLayer layer) {
        return VISUALIZERS.register("region/" + layer.id, () -> new SeasonRegionVisualizer(layer));
    }

    private static DeferredHolder<IVisualizerType<?, ?, ?, ?>, SeasonChunkVisualizer> chunk(SeasonLayer layer) {
        return VISUALIZERS.register("chunk/" + layer.id, () -> new SeasonChunkVisualizer(layer));
    }

    public GenViewerSeasons(IEventBus modBus) {
        VISUALIZERS.register(modBus);
    }
}
