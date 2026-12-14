package dev.travelboy.genviewerseasons.gametest;

import dev.travelboy.genviewerseasons.GenViewerSeasons;
import dev.travelboy.genviewerseasons.SeasonLayer;
import dev.travelboy.genviewerseasons.SeasonalClimate;
import dev.travelboy.genviewerseasons.client.SeaLevelLookup;
import io.netty.buffer.Unpooled;
import net.dries007.tfc.util.climate.OverworldClimateModel;
import net.dries007.tfc.world.TFCChunkGenerator;
import net.dries007.tfc.world.chunkdata.ChunkData;
import net.dries007.tfc.world.chunkdata.RegionChunkDataGenerator;
import net.dries007.tfc.world.region.RegionGenerator;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/**
 * Dev-only tests (not in the mod jar), run with {@code gradlew runGameTestServer}. They check the temperature numbers
 * against TFC 3.2's own climate code and world generation. (The map types and the click step are client only, so the
 * game test server cannot load them.)
 */
@GameTestHolder(GenViewerSeasons.MOD_ID)
@PrefixGameTestTemplate(false)
public final class SeasonsGameTests {
    private static final String T = "empty24";
    private static final float[] SCALES = {20000f, 5000f};

    private static void check(GameTestHelper h, boolean ok, String what) {
        if (!ok) {
            h.fail(what);
        }
    }

    private static OverworldClimateModel tfcModel(float scale) {
        OverworldClimateModel model = new OverworldClimateModel();
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        buf.writeFloat(scale);
        buf.writeLong(0L);
        model.onReceiveOnClient(buf);
        return model;
    }

    /** Low and high at sea level equal TFC's own monthly temperature at the start of January and July. */
    @GameTest(template = T)
    public static void lowAndHighMatchTfc(GameTestHelper h) {
        for (float scale : SCALES) {
            OverworldClimateModel model = tfcModel(scale);
            for (int z = -60000; z <= 60000; z += 1237) {
                for (float average : new float[]{-20f, 4.5f, 27f}) {
                    float january = model.getAverageMonthlyTemperature(z, 63, average, -1f);
                    float july = model.getAverageMonthlyTemperature(z, 63, average, 1f);
                    check(h, Math.abs(SeasonalClimate.low(average, z, scale) - Math.min(january, july)) < 1e-3f, "low at z " + z + " scale " + scale);
                    check(h, Math.abs(SeasonalClimate.high(average, z, scale) - Math.max(january, july)) < 1e-3f, "high at z " + z + " scale " + scale);
                    check(h, SeasonalClimate.coldInJanuary(z, scale) == (january <= july), "cold month at z " + z);
                    check(h, SeasonLayer.WINTER_LOW.at(average, z, scale) == SeasonalClimate.low(average, z, scale), "Winter Low uses the low");
                    check(h, SeasonLayer.SUMMER_HIGH.at(average, z, scale) == SeasonalClimate.high(average, z, scale), "Summer High uses the high");
                }
            }
        }
        h.succeed();
    }

    /** TFC 3.2 swings 12 to 18 degrees everywhere: 15 at z 0, 12 at z 10000, 18 at z -10000 for scale 20000. */
    @GameTest(template = T)
    public static void swingAtKnownPlaces(GameTestHelper h) {
        check(h, Math.abs(SeasonalClimate.julySwing(0, 20000f) - 15f) < 1e-3f, "swing at z 0: " + SeasonalClimate.julySwing(0, 20000f));
        check(h, Math.abs(SeasonalClimate.julySwing(10000, 20000f) - 12f) < 1e-3f, "swing at z 10000: " + SeasonalClimate.julySwing(10000, 20000f));
        check(h, Math.abs(SeasonalClimate.julySwing(-10000, 20000f) - 18f) < 1e-3f, "swing at z -10000: " + SeasonalClimate.julySwing(-10000, 20000f));
        check(h, SeasonalClimate.julySwing(1234, 0f) == 0f, "scale 0 has no seasons");
        h.succeed();
    }

    /** The click step's lookup gives the same average as TFC's chunk data for the tfc:overworld preset. */
    @GameTest(template = T)
    public static void lookupMatchesChunkData(GameTestHelper h) {
        WorldPreset preset = h.getLevel().registryAccess().registryOrThrow(Registries.WORLD_PRESET)
            .get(new ResourceLocation("tfc", "overworld"));
        check(h, preset != null, "no tfc:overworld world preset");
        LevelStem stem = preset.overworld().orElseThrow();
        check(h, stem.generator() instanceof TFCChunkGenerator, "tfc:overworld is not a TFC generator");
        TFCChunkGenerator chunkGenerator = (TFCChunkGenerator) stem.generator();
        long seed = 12345L;
        RegionChunkDataGenerator generator = RegionChunkDataGenerator.create(seed, chunkGenerator.settings().rockLayerSettings(),
            new RegionGenerator(chunkGenerator.settings(), RandomSource.create(seed)));
        SeaLevelLookup lookup = new SeaLevelLookup(generator);
        int[][] spots = {{0, 0}, {1500, -2200}, {-3000, 4100}, {777, 9999}};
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
            ChunkData data = new ChunkData(generator, new ChunkPos(spot[0] >> 4, spot[1] >> 4));
            generator.generate(data);
            float expected = data.getAverageTemp(spot[0], spot[1]);
            check(h, Float.isFinite(expected) && expected > -40f && expected < 50f, "average at " + spot[0] + "," + spot[1] + ": " + expected);
            check(h, Math.abs(got - expected) < 1e-4f, "lookup at " + spot[0] + "," + spot[1] + ": " + got + " vs " + expected);
        }
        h.succeed();
    }
}
