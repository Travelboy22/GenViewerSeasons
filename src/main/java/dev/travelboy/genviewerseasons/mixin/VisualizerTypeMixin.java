package dev.travelboy.genviewerseasons.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import com.notenoughmail.tfcgenviewer.util.VisualizerType;
import dev.travelboy.genviewerseasons.client.SeasonLayers;

/**
 * Both GenViewer screens build their map type button with {@code VisualizerType.option(list)}; this adds the seasonal
 * maps to that list after Temperature (GenViewer's own list of all types was fixed before they existed).
 */
@Mixin(value = VisualizerType.class, remap = false)
public abstract class VisualizerTypeMixin {
    @ModifyVariable(method = "option", at = @At("HEAD"), argsOnly = true)
    private static List<VisualizerType> genviewerseasons$addSeasons(List<VisualizerType> visualizers) {
        return SeasonLayers.withSeasons(visualizers);
    }
}
