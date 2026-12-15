package tech.jarno.more_interactions;

import net.blay09.mods.balm.api.Balm;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MoreInteractions {

    public static final String MOD_ID = "more_interactions";

    public static final Logger LOGGER = LoggerFactory.getLogger("More Interactions");

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    public static MoreInteractionsConfig config() {
        return Balm.getConfig().getActiveConfig(MoreInteractionsConfig.class);
    }

    /** Called by every loader once Balm is ready. */
    public static void initialize() {
        Balm.getConfig().registerConfig(MoreInteractionsConfig.class);
    }
}
