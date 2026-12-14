package dev.travelboy.genviewerseasons.mixin;

import java.lang.reflect.Field;
import java.util.Optional;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.notenoughmail.tfcgenviewer.util.custom.PreviewPane;
import com.notenoughmail.tfcgenviewer.util.preview.PreviewInfo;
import dev.travelboy.genviewerseasons.client.SeaLevelLookup;
import dev.travelboy.genviewerseasons.client.SeasonalTooltip;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.util.Mth;

/**
 * Adds a third step to the map's click cycle: coordinates, then the colour's description (the biome on the biome
 * map), then the hovered spot's temperature over the year at sea level, then nothing.
 * <p>
 * GenViewer 1.5.1 keeps the step in a private enum field ({@code tooltipMode}: NONE, COORDS, COLOR_DESC) and moves it
 * on in {@code clicked}. This mixin watches that field across the call: COLOR_DESC to NONE starts the temperature step
 * (GenViewer draws nothing in NONE), and on the next click it puts GenViewer's NONE to COORDS back to NONE and ends the
 * step. {@code clicked} and {@code renderWidget} are vanilla methods, so those injections are remapped through the
 * refmap; GenViewer's own field and record are not. All injections are {@code @Inject} with {@code genviewerseasons$}
 * names, so this sits beside GenViewer Marker's own PreviewPane mixin.
 */
@Mixin(PreviewPane.class)
public abstract class PreviewPaneMixin {
    @Unique private static Field genviewerseasons$modeField;

    @Shadow(remap = false) private PreviewInfo previewInfo;

    @Unique private boolean genviewerseasons$showTemperature;
    @Unique private Object genviewerseasons$modeBefore;

    @Inject(method = "clicked", at = @At("HEAD"))
    private void genviewerseasons$beforeClick(double mouseX, double mouseY, CallbackInfoReturnable<Boolean> cir) {
        genviewerseasons$modeBefore = genviewerseasons$mode();
    }

    @Inject(method = "clicked", at = @At("RETURN"))
    private void genviewerseasons$afterClick(double mouseX, double mouseY, CallbackInfoReturnable<Boolean> cir) {
        Object before = genviewerseasons$modeBefore;
        Object after = genviewerseasons$mode();
        genviewerseasons$modeBefore = null;
        if (before == null || before == after) {
            return;
        }
        if (genviewerseasons$showTemperature) {
            genviewerseasons$showTemperature = false;
            genviewerseasons$setMode(before);
        } else if (SeaLevelLookup.current() != null && "COLOR_DESC".equals(((Enum<?>) before).name()) && "NONE".equals(((Enum<?>) after).name())) {
            genviewerseasons$showTemperature = true;
        }
    }

    @Inject(method = "renderWidget", at = @At("TAIL"))
    private void genviewerseasons$drawTemperature(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        SeaLevelLookup lookup = SeaLevelLookup.current();
        PreviewInfo info = previewInfo;
        if (!genviewerseasons$showTemperature || lookup == null || info == null || !info.preview()) {
            return;
        }
        AbstractWidget self = (AbstractWidget) (Object) this;
        if (!self.isMouseOver(mouseX, mouseY)) {
            return;
        }
        // The same mapping as GenViewer's own hover coordinates (one pixel is one 128-block grid cell; y0 is the z)
        int sizeInBlocks = info.previewSizeGrids() * 128;
        int x = (int) Mth.map(mouseX, self.getX(), self.getX() + self.getWidth(), info.x0(), info.x0() + sizeInBlocks);
        int z = (int) Mth.map(mouseY, self.getY(), self.getY() + self.getHeight(), info.y0(), info.y0() + sizeInBlocks);
        graphics.renderTooltip(Minecraft.getInstance().font, SeasonalTooltip.lines(lookup, x, z), Optional.empty(), mouseX, mouseY);
    }

    @Unique
    private Object genviewerseasons$mode() {
        try {
            return genviewerseasons$field().get(this);
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }

    @Unique
    private void genviewerseasons$setMode(Object mode) {
        try {
            genviewerseasons$field().set(this, mode);
        } catch (ReflectiveOperationException ignored) {
            // leave GenViewer's own step
        }
    }

    @Unique
    private static Field genviewerseasons$field() throws NoSuchFieldException {
        if (genviewerseasons$modeField == null) {
            Field field = PreviewPane.class.getDeclaredField("tooltipMode");
            field.setAccessible(true);
            genviewerseasons$modeField = field;
        }
        return genviewerseasons$modeField;
    }
}
