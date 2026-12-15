package dev.travelboy.genviewerseasons.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.travelboy.genviewerseasons.SeasonalClimate;
import dev.travelboy.genviewerseasons.client.SeasonalPane;
import dev.travelboy.genviewerseasons.client.WorldSeasons;
import io.github.notenoughmail.tfcgenviewer.api.DrawParallelism;
import io.github.notenoughmail.tfcgenviewer.api.scale.ImageSize;
import io.github.notenoughmail.tfcgenviewer.api.visualizer.IVisualizerType;
import io.github.notenoughmail.tfcgenviewer.client.screen.ViewWorldScreen;
import io.github.notenoughmail.tfcgenviewer.client.widget.PreviewPane;
import net.dries007.tfc.world.ChunkGeneratorExtension;
import net.minecraft.core.RegistryAccess;

/**
 * Tells the preview pane which world it shows: {@code visualize()} hands the generator and the world seed to the
 * layer's {@code createCache}, and this passes the same two to the pane for the temperature click step.
 * The in-game viewer also hands the world's own climate model to the season maths, so modded seasons are followed.
 */
@Mixin(value = ViewWorldScreen.class, remap = false)
public abstract class ViewWorldScreenMixin {
    @Shadow @Final private PreviewPane previewPane;

    @SuppressWarnings({"rawtypes", "unchecked"})
    @WrapOperation(method = "visualize", at = @At(value = "INVOKE",
        target = "Lio/github/notenoughmail/tfcgenviewer/api/visualizer/IVisualizerType;createCache(Lnet/minecraft/core/RegistryAccess;Lnet/dries007/tfc/world/ChunkGeneratorExtension;Lio/github/notenoughmail/tfcgenviewer/api/scale/ImageSize;JLio/github/notenoughmail/tfcgenviewer/api/visualizer/IVisualizerType$Options;Lio/github/notenoughmail/tfcgenviewer/api/DrawParallelism;)Ljava/lang/Object;"))
    private Object genviewerseasons$rememberWorld(IVisualizerType visualizer, RegistryAccess registryAccess, ChunkGeneratorExtension generator,
                                                    ImageSize size, long worldSeed, IVisualizerType.Options options, DrawParallelism parallelism,
                                                    Operation<Object> original) {
        SeasonalClimate.worldModel = WorldSeasons.ofCurrentLevel();
        ((SeasonalPane) previewPane).genviewerseasons$setWorld(generator, worldSeed);
        return original.call(visualizer, registryAccess, generator, size, worldSeed, options, parallelism);
    }
}
