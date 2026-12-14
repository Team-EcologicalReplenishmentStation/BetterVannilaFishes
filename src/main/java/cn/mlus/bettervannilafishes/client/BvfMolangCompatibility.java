package cn.mlus.bettervannilafishes.client;

import cn.mlus.bettervannilafishes.BetterVannilaFishes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import software.bernie.geckolib.loading.math.MathParser;

/** Keeps legacy Blockbench expressions compatible with GeckoLib 4.9.x. */
@EventBusSubscriber(modid = BetterVannilaFishes.MODID, value = Dist.CLIENT)
public final class BvfMolangCompatibility {
    private BvfMolangCompatibility() {}

    @SubscribeEvent
    public static void registerLegacyVariables(RegisterClientReloadListenersEvent event) {
        // Register before animation baking. 4.8.2 treated NaN as a variable defaulting to zero.
        // Preserve an existing value if another mod has already registered the same variable.
        MathParser.getVariableFor("nan");
    }
}
