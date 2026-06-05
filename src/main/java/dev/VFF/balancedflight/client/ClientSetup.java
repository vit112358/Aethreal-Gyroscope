package dev.VFF.balancedflight.client;

import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import dev.VFF.balancedflight.BalancedFlight;
import dev.VFF.balancedflight.registry.BlockEntityRegistry;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BalancedFlight.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(
            BlockEntityRegistry.AETHERIC_GYROSCOPE.get(),
            AethericGyroscopeRenderer::new
        );
    }
}