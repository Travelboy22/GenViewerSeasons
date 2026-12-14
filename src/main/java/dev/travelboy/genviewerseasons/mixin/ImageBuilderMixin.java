package dev.travelboy.genviewerseasons.mixin;

import java.util.function.Consumer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.notenoughmail.tfcgenviewer.util.VisualizerType;
import com.notenoughmail.tfcgenviewer.util.preview.ImageBuilder;
import com.notenoughmail.tfcgenviewer.util.preview.PreviewInfo;
import com.notenoughmail.tfcgenviewer.util.preview.PreviewScale;
import dev.travelboy.genviewerseasons.client.SeaLevelLookup;
import net.dries007.tfc.world.chunkdata.RegionChunkDataGenerator;
import net.minecraft.core.RegistryAccess;

/** Every GenViewer map is drawn through {@code ImageBuilder.build}; the click step uses the same chunk data generator. */
@Mixin(value = ImageBuilder.class, remap = false)
public abstract class ImageBuilderMixin {
    @Inject(method = "build", at = @At("HEAD"))
    private static void genviewerseasons$drawing(RegionChunkDataGenerator generator, VisualizerType visualizer, int xCenterGrids, int zCenterGrids,
                                                 boolean drawSpawn, int spawnDistBlocks, int spawnXBlocks, int spawnZBlocks, PreviewScale scale,
                                                 Consumer<PreviewInfo> infoReturn, Consumer<Integer> progressReturn, boolean showCoords, long seed,
                                                 RegistryAccess registryAccess, CallbackInfo ci) {
        SeaLevelLookup.drawingWith(generator);
    }
}
