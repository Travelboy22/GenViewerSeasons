package dev.travelboy.genviewerseasons.mixin;

import java.util.function.Function;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import com.notenoughmail.tfcgenviewer.util.VisualizerType;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;

/** Reaches GenViewer's package-private {@code VisualizerType.create}, the Forge extensible-enum factory. */
@Mixin(value = VisualizerType.class, remap = false)
public interface VisualizerTypeAccessor {
    @Invoker("create")
    static VisualizerType genviewerseasons$create(String title, int permission, String name, VisualizerType.DrawFunction drawer,
                                                  Function<RegistryAccess, Component> colorKey) {
        throw new AssertionError();
    }
}
