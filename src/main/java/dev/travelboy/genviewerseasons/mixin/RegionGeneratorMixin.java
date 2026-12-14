package dev.travelboy.genviewerseasons.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.travelboy.genviewerseasons.client.SettingsHolder;
import net.dries007.tfc.world.region.RegionGenerator;
import net.dries007.tfc.world.settings.Settings;
import net.minecraft.util.RandomSource;

/**
 * Remembers the world settings a TFC 3.2 region generator was made from. GenViewer 1.5.1 hands the map drawing only
 * the generator, and the seasonal maps and the click step need the world's temperature scale from those settings.
 */
@Mixin(value = RegionGenerator.class, remap = false)
public abstract class RegionGeneratorMixin implements SettingsHolder {
    @Unique private Settings genviewerseasons$settings;

    @Inject(method = "<init>(Lnet/dries007/tfc/world/settings/Settings;Lnet/minecraft/util/RandomSource;)V", at = @At("TAIL"))
    private void genviewerseasons$remember(Settings settings, RandomSource random, CallbackInfo ci) {
        genviewerseasons$settings = settings;
    }

    @Override
    public Settings genviewerseasons$settings() {
        return genviewerseasons$settings;
    }
}
