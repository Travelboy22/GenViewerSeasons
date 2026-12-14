package dev.travelboy.genviewerseasons.mixin;

import java.lang.reflect.Field;
import java.util.Optional;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.travelboy.genviewerseasons.client.SeaLevelLookup;
import dev.travelboy.genviewerseasons.client.SeasonalPane;
import dev.travelboy.genviewerseasons.client.SeasonalTooltip;
import io.github.notenoughmail.tfcgenviewer.api.ColorTooltips;
import io.github.notenoughmail.tfcgenviewer.api.scale.IScale;
import io.github.notenoughmail.tfcgenviewer.client.widget.PreviewPane;
import io.github.notenoughmail.tfcgenviewer.impl.preview.Image;
import net.dries007.tfc.world.ChunkGeneratorExtension;
import net.dries007.tfc.world.TFCChunkGenerator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.util.Mth;

/**
 * Adds a third step to the map's click cycle: coordinates, then the colour's description (the biome on the biome
 * layers), then the hovered spot's temperature over the year at sea level, then nothing.
 * <p>
 * GenViewer keeps the step in a private enum field ({@code tooltipMode}: NONE, COORDS, COLOR_DESC) and moves it on in
 * {@code onClick}. This mixin watches that field across the click: when it goes from COLOR_DESC to NONE, the
 * temperature step starts (GenViewer draws nothing in NONE, so only this tooltip shows). On the next click GenViewer
 * moves NONE on to COORDS; the mixin puts it back to NONE and ends the step, so that click clears. A click that does
 * not move the field (holding a centre-view key) is left alone.
 * <p>
 * The pane also learns which world it shows ({@link SeasonalPane}, from the screen mixins) and, like GenViewer Marker,
 * which blocks the image covers ({@code updateImage}). Every injection here is an {@code @Inject} with
 * {@code genviewerseasons$} names, so it sits beside GenViewer Marker's own PreviewPane mixin.
 */
@Mixin(value = PreviewPane.class, remap = false)
public abstract class PreviewPaneMixin implements SeasonalPane {
    @Unique private static Field genviewerseasons$modeField;

    @Unique private SeaLevelLookup genviewerseasons$lookup;
    @Unique private boolean genviewerseasons$showTemperature;
    @Unique private Object genviewerseasons$modeBefore;
    @Unique private boolean genviewerseasons$shown;
    @Unique private int genviewerseasons$x0;
    @Unique private int genviewerseasons$z0;
    @Unique private int genviewerseasons$sizeInBlocks;

    @Override
    public void genviewerseasons$setWorld(ChunkGeneratorExtension generator, long worldSeed) {
        genviewerseasons$lookup = generator instanceof TFCChunkGenerator tfc
            ? SeaLevelLookup.forWorld(genviewerseasons$lookup, tfc, worldSeed)
            : null;
    }

    @Inject(method = "updateImage", at = @At("TAIL"))
    private void genviewerseasons$imageShown(Image image, ColorTooltips colorTooltips, IScale<?> scale, int x0, int z0, CallbackInfo ci) {
        genviewerseasons$x0 = x0;
        genviewerseasons$z0 = z0;
        genviewerseasons$sizeInBlocks = image.size() * scale.blocksPerPixel();
        genviewerseasons$shown = true;
    }

    @Inject(method = "alterState", at = @At("HEAD"))
    private void genviewerseasons$imageGone(boolean error, CallbackInfo ci) {
        genviewerseasons$shown = false;
    }

    @Inject(method = "onClick", at = @At("HEAD"))
    private void genviewerseasons$beforeClick(double mouseX, double mouseY, int button, CallbackInfo ci) {
        genviewerseasons$modeBefore = genviewerseasons$mode();
    }

    @Inject(method = "onClick", at = @At("TAIL"))
    private void genviewerseasons$afterClick(double mouseX, double mouseY, int button, CallbackInfo ci) {
        Object before = genviewerseasons$modeBefore;
        Object after = genviewerseasons$mode();
        genviewerseasons$modeBefore = null;
        if (before == null || before == after) {
            return;
        }
        if (genviewerseasons$showTemperature) {
            genviewerseasons$showTemperature = false;
            genviewerseasons$setMode(before);
        } else if (genviewerseasons$lookup != null && "COLOR_DESC".equals(((Enum<?>) before).name()) && "NONE".equals(((Enum<?>) after).name())) {
            genviewerseasons$showTemperature = true;
        }
    }

    @Inject(method = "renderWidget", at = @At("TAIL"))
    private void genviewerseasons$drawTemperature(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        SeaLevelLookup lookup = genviewerseasons$lookup;
        if (!genviewerseasons$showTemperature || !genviewerseasons$shown || lookup == null || genviewerseasons$sizeInBlocks <= 0) {
            return;
        }
        AbstractWidget self = (AbstractWidget) (Object) this;
        if (!self.isMouseOver(mouseX, mouseY)) {
            return;
        }
        // The same mapping as GenViewer's own hover coordinates
        int x = (int) Mth.map(mouseX, self.getX(), self.getX() + self.getWidth(), genviewerseasons$x0, genviewerseasons$x0 + genviewerseasons$sizeInBlocks);
        int z = (int) Mth.map(mouseY, self.getY(), self.getY() + self.getHeight(), genviewerseasons$z0, genviewerseasons$z0 + genviewerseasons$sizeInBlocks);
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
