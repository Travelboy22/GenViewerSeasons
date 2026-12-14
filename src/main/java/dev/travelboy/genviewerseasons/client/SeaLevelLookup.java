package dev.travelboy.genviewerseasons.client;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.mojang.logging.LogUtils;
import net.dries007.tfc.world.Seed;
import net.dries007.tfc.world.TFCChunkGenerator;
import net.dries007.tfc.world.chunkdata.ChunkData;
import net.dries007.tfc.world.region.RegionGenerator;
import net.dries007.tfc.world.settings.Settings;
import net.minecraft.world.level.ChunkPos;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

/**
 * Looks up TFC's yearly average sea-level temperature for any block of the previewed world, the same way TFC fills in
 * chunk data when it generates a chunk. Lookups run on one background thread (a region can take a moment the first
 * time), and finished chunks are kept, so moving the mouse over the map never stalls a frame.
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

    private final Settings settings;
    private final long worldSeed;
    private final Map<Long, ChunkData> chunks = Collections.synchronizedMap(new LinkedHashMap<>(256, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Long, ChunkData> eldest) {
            return size() > KEEP_CHUNKS;
        }
    });
    private final Set<Long> pending = ConcurrentHashMap.newKeySet();
    /** Only touched on the worker thread. */
    private RegionGenerator regions;
    private volatile boolean failed;

    private SeaLevelLookup(Settings settings, long worldSeed) {
        this.settings = settings;
        this.worldSeed = worldSeed;
    }

    /** Keeps {@code current} (and its finished chunks) when it already shows this world. */
    public static SeaLevelLookup forWorld(@Nullable SeaLevelLookup current, TFCChunkGenerator generator, long worldSeed) {
        Settings settings = generator.settings();
        if (current != null && current.worldSeed == worldSeed && Objects.equals(current.settings, settings)) {
            return current;
        }
        return new SeaLevelLookup(settings, worldSeed);
    }

    public float temperatureScale() {
        return settings.temperatureScale();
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
            return data.getAverageSeaLevelTemp(blockX, blockZ);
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
            if (regions == null) {
                regions = new RegionGenerator(settings, Seed.of(worldSeed));
            }
            chunks.put(key, regions.chunkDataGenerator().createAndGenerate(new ChunkPos(key)));
        } catch (Throwable t) {
            failed = true;
            LOGGER.error("GenViewer Seasons could not work out a temperature", t);
        } finally {
            pending.remove(key);
        }
    }
}
