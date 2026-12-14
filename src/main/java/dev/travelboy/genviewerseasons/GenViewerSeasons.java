package dev.travelboy.genviewerseasons;

import dev.travelboy.genviewerseasons.client.SeasonLayers;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;

/**
 * GenViewer Seasons for Forge 1.20.1 (TFC GenViewer 1.5.1, TFC 3.2.30).
 * <p>
 * GenViewer 1.5.1 has one fixed list of map types (an extensible enum, all drawn on the client), so on this version
 * the whole add-on is client side: {@link SeasonLayers} adds the "Winter Low" and "Summer High" types to that enum,
 * and the mixins add the third click step. GenViewer shows the two new types to anyone allowed to see its own
 * Temperature map. On a dedicated server the mod does nothing and is not needed.
 */
@Mod(GenViewerSeasons.MOD_ID)
public final class GenViewerSeasons {
    public static final String MOD_ID = "genviewerseasons";

    public GenViewerSeasons() {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            SeasonLayers.register();
        }
    }
}
