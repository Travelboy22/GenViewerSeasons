package dev.travelboy.genviewerseasons.gametest;

import dev.travelboy.genviewerseasons.GenViewerSeasons;
import dev.travelboy.genviewerseasons.SeasonalClimate;
import dev.travelboy.genviewerseasons.client.SeaLevelLookup;
import dev.travelboy.genviewerseasons.visualizer.SeasonLayer;
import io.github.notenoughmail.tfcgenviewer.api.GenViewerAPI;
import io.github.notenoughmail.tfcgenviewer.api.visualizer.IRegionVisualizerType;
import io.github.notenoughmail.tfcgenviewer.api.visualizer.ITFCChunkVisualizerType;
import io.github.notenoughmail.tfcgenviewer.api.visualizer.IVisualizerType;
import net.dries007.tfc.util.climate.OverworldClimateModel;
import net.dries007.tfc.world.Seed;
import net.dries007.tfc.world.TFCChunkGenerator;
import net.dries007.tfc.world.chunkdata.ChunkData;
import net.dries007.tfc.world.region.RegionGenerator;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Dev-only tests (not in the mod jar), run with {@code gradlew runGameTestServer}. They check the layer registration
 * and the temperature numbers against TFC's own climate code and world generation.
 */
@GameTestHolder(GenViewerSeasons.MOD_ID)
@PrefixGameTestTemplate(false)
public final class SeasonsGameTests {
    private static final String T = "floor";
    /** The Terraforma Roma pack's temperature scale, and TFC's default. */
    private static final float[] SCALES = {20000f, 5000f};

    private static void check(GameTestHelper h, boolean ok, String what) {
        if (!ok) {
            h.fail(what);
        }
    }

    /** TFC's model, with its protected constructor. The climate seed only matters for the daily part. */
    private static OverworldClimateModel tfcModel(float scale) {
        return new OverworldClimateModel(0L, scale) {};
    }

    @GameTest(template = T)
    public static void layersRegistered(GameTestHelper h) {
        for (String id : new String[]{"winter_low", "summer_high"}) {
            IVisualizerType<?, ?, ?, ?> region = GenViewerAPI.VISUALIZER_REGISTRY.get(ResourceLocation.fromNamespaceAndPath(GenViewerSeasons.MOD_ID, "region/" + id));
            IVisualizerType<?, ?, ?, ?> chunk = GenViewerAPI.VISUALIZER_REGISTRY.get(ResourceLocation.fromNamespaceAndPath(GenViewerSeasons.MOD_ID, "chunk/" + id));
            check(h, region instanceof IRegionVisualizerType<?, ?>, "region/" + id + " is not a Grid Scale layer: " + region);
            check(h, chunk instanceof ITFCChunkVisualizerType<?, ?>, "chunk/" + id + " is not a Chunk Scale layer: " + chunk);
        }
        // Each layer shows its own end of the year
        float average = 4.5f;
        check(h, SeasonLayer.WINTER_LOW.at(average, 0, 20000f) == SeasonalClimate.low(average, 0, 20000f), "Winter Low should use the low");
        check(h, SeasonLayer.SUMMER_HIGH.at(average, 0, 20000f) == SeasonalClimate.high(average, 0, 20000f), "Summer High should use the high");
        h.succeed();
    }

    /** Low and high at sea level equal TFC's own monthly temperature at the start of January and July. */
    @GameTest(template = T)
    public static void lowAndHighMatchTfc(GameTestHelper h) {
        for (float scale : SCALES) {
            OverworldClimateModel model = tfcModel(scale);
            for (int z = -60000; z <= 60000; z += 1237) {
                for (float average : new float[]{-20f, 4.5f, 27f}) {
                    float january = model.getAverageMonthlyTemperature(z, 63, average, -1f, false);
                    float july = model.getAverageMonthlyTemperature(z, 63, average, 1f, false);
                    float low = SeasonalClimate.low(average, z, scale);
                    float high = SeasonalClimate.high(average, z, scale);
                    check(h, Math.abs(low - Math.min(january, july)) < 1e-3f, "low at z " + z + " scale " + scale + ": " + low + " vs TFC " + Math.min(january, july));
                    check(h, Math.abs(high - Math.max(january, july)) < 1e-3f, "high at z " + z + " scale " + scale + ": " + high + " vs TFC " + Math.max(january, july));
                    boolean janCold = january <= july;
                    check(h, SeasonalClimate.coldInJanuary(z, scale) == janCold || Math.abs(january - july) < 1e-3f, "cold month at z " + z);
                }
            }
        }
        h.succeed();
    }

    /** The swing the brief worked out for scale 20000: none at z 10000, 9 at z 0, 18 at z -10000. */
    @GameTest(template = T)
    public static void swingAtKnownPlaces(GameTestHelper h) {
        check(h, Math.abs(SeasonalClimate.julySwing(10000, 20000f)) < 1e-3f, "swing at z 10000: " + SeasonalClimate.julySwing(10000, 20000f));
        check(h, Math.abs(SeasonalClimate.julySwing(0, 20000f) - 9f) < 1e-3f, "swing at z 0: " + SeasonalClimate.julySwing(0, 20000f));
        check(h, Math.abs(SeasonalClimate.julySwing(-10000, 20000f) - 18f) < 1e-3f, "swing at z -10000: " + SeasonalClimate.julySwing(-10000, 20000f));
        check(h, SeasonalClimate.coldInJanuary(0, 20000f), "January should be cold at z 0");
        check(h, !SeasonalClimate.coldInJanuary(30000, 20000f), "July should be cold at z 30000");
        check(h, SeasonalClimate.julySwing(1234, 0f) == 0f, "scale 0 has no seasons");
        h.succeed();
    }

    /** The click step's lookup gives the same average as TFC's chunk data for the tfc:overworld preset. */
    @GameTest(template = T)
    public static void lookupMatchesChunkData(GameTestHelper h) {
        WorldPreset preset = h.getLevel().registryAccess().registryOrThrow(Registries.WORLD_PRESET)
            .get(ResourceLocation.fromNamespaceAndPath("tfc", "overworld"));
        check(h, preset != null, "no tfc:overworld world preset");
        LevelStem stem = preset.overworld().orElseThrow();
        check(h, stem.generator() instanceof TFCChunkGenerator, "tfc:overworld is not a TFC generator");
        TFCChunkGenerator generator = (TFCChunkGenerator) stem.generator();
        long seed = 12345L;
        RegionGenerator regions = new RegionGenerator(generator.settings(), Seed.of(seed));
        int[][] spots = {{0, 0}, {1500, -2200}, {-3000, 4100}, {777, 9999}};
        for (int[] spot : spots) {
            ChunkData data = regions.chunkDataGenerator().createAndGenerate(new ChunkPos(spot[0] >> 4, spot[1] >> 4));
            float average = data.getAverageSeaLevelTemp(spot[0], spot[1]);
            check(h, Float.isFinite(average) && average > -40f && average < 50f, "average at " + spot[0] + "," + spot[1] + ": " + average);
        }
        SeaLevelLookup lookup = SeaLevelLookup.forWorld(null, generator, seed);
        check(h, SeaLevelLookup.forWorld(lookup, generator, seed) == lookup, "same world should keep its lookup");
        check(h, SeaLevelLookup.forWorld(lookup, generator, seed + 1) != lookup, "another seed needs a new lookup");
        // The test server runs ticks as fast as it can, so wait on the clock (the first region takes a moment).
        long deadline = System.currentTimeMillis() + 30_000;
        for (int[] spot : spots) {
            Float got = lookup.averageAt(spot[0], spot[1]);
            while (got == null && !lookup.failed() && System.currentTimeMillis() < deadline) {
                try {
                    Thread.sleep(20);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
                got = lookup.averageAt(spot[0], spot[1]);
            }
            check(h, !lookup.failed(), "lookup failed");
            check(h, got != null, "lookup at " + spot[0] + "," + spot[1] + " took over 30 s");
            float expected = regions.chunkDataGenerator().createAndGenerate(new ChunkPos(spot[0] >> 4, spot[1] >> 4)).getAverageSeaLevelTemp(spot[0], spot[1]);
            check(h, Math.abs(got - expected) < 1e-4f, "lookup at " + spot[0] + "," + spot[1] + ": " + got + " vs " + expected);
        }
        h.succeed();
    }
}
