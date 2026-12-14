package dev.travelboy.genviewerseasons.client;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.mojang.logging.LogUtils;
import net.dries007.tfc.world.chunkdata.ChunkData;
import net.dries007.tfc.world.chunkdata.RegionChunkDataGenerator;
import net.minecraft.world.level.ChunkPos;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

/**
 * Looks up TFC's yearly average sea-level temperature for any block of the previewed world, with the same chunk data
 * generator GenViewer draws the map with. Lookups run on one background thread and finished chunks are kept, so moving
 * the mouse over the map never stalls a frame. GenViewer 1.5.1 has one map open at a time, so the lookup for the
 * generator of the last drawn map is kept here ({@code ImageBuilderMixin} sets it).
 */
public final class SeaLevelLookup {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int KEEP_CHUNKS = 2048;
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "GenViewer Seasons lookup");
        thread.setDaemon(true);
        thread.setContextClassLoader(SeaLevelLookup.class.getClassLoader());
        return thread;
    });
    private static volatile SeaLevelLookup current;

    private final RegionChunkDataGenerator generator;
    private final Map<Long, ChunkData> chunks = Collections.synchronizedMap(new LinkedHashMap<>(256, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Long, ChunkData> eldest) {
            return size() > KEEP_CHUNKS;
        }
    });
    private final Set<Long> pending = ConcurrentHashMap.newKeySet();
    private volatile boolean failed;

    public SeaLevelLookup(RegionChunkDataGenerator generator) {
        this.generator = generator;
    }

    /** Called when GenViewer starts drawing a map; keeps the finished chunks while the generator stays the same. */
    public static void drawingWith(RegionChunkDataGenerator generator) {
        SeaLevelLookup lookup = current;
        if (lookup == null || lookup.generator != generator) {
            current = new SeaLevelLookup(generator);
        }
    }

    @Nullable
    public static SeaLevelLookup current() {
        return current;
    }

    public float temperatureScale() {
        return SettingsHolder.temperatureScale(generator.regionGenerator());
    }

    public boolean failed() {
        return failed;
    }

    /** The yearly average at sea level, or null while it is still being worked out. */
    @Nullable
    public Float averageAt(int blockX, int blockZ) {
        long key = ChunkPos.asLong(blockX >> 4, blockZ >> 4);
        ChunkData data = chunks.get(key);
        if (data != null) {
            return data.getAverageTemp(blockX, blockZ);
        }
        if (!failed && pending.add(key)) {
            WORKER.execute(() -> generate(key));
        }
        return null;
    }

    private void generate(long key) {
        try {
            if (failed) {
                return;
            }
            ChunkData data = new ChunkData(generator, new ChunkPos(key));
            generator.generate(data);
            chunks.put(key, data);
        } catch (Throwable t) {
            failed = true;
            LOGGER.error("GenViewer Seasons could not work out a temperature", t);
        } finally {
            pending.remove(key);
        }
    }
}
