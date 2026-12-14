package dev.travelboy.genviewerseasons;

import dev.travelboy.genviewerseasons.visualizer.WinterChunkVisualizer;
import dev.travelboy.genviewerseasons.visualizer.WinterRegionVisualizer;
import io.github.notenoughmail.tfcgenviewer.api.GenViewerAPI;
import io.github.notenoughmail.tfcgenviewer.api.visualizer.IVisualizerType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * GenViewer Seasons: seasonal temperature for TFC GenViewer.
 * <p>
 * Adds the "Winter Low" map layer (Grid Scale and Chunk Scale) and, on the client, a third click step on the map
 * that shows the hovered spot's temperature over the year at sea level. The layer is registered on both sides because
 * GenViewer's server checks which layers it knows before it lets a client draw them; the click step is client only.
 */
@Mod(GenViewerSeasons.MOD_ID)
public final class GenViewerSeasons {
    public static final String MOD_ID = "genviewerseasons";

    private static final DeferredRegister<IVisualizerType<?, ?, ?, ?>> VISUALIZERS = DeferredRegister.create(GenViewerAPI.VISUALIZER, MOD_ID);
    public static final DeferredHolder<IVisualizerType<?, ?, ?, ?>, WinterRegionVisualizer> WINTER_REGION =
        VISUALIZERS.register("region/winter_low", WinterRegionVisualizer::new);
    public static final DeferredHolder<IVisualizerType<?, ?, ?, ?>, WinterChunkVisualizer> WINTER_CHUNK =
        VISUALIZERS.register("chunk/winter_low", WinterChunkVisualizer::new);

    public GenViewerSeasons(IEventBus modBus) {
        VISUALIZERS.register(modBus);
    }
}
