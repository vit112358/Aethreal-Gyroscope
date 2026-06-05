package dev.VFF.balancedflight;

import dev.VFF.balancedflight.config.BalancedFlightConfig;
import dev.VFF.balancedflight.registry.BlockEntityRegistry;
import dev.VFF.balancedflight.registry.BlockRegistry;
import dev.VFF.balancedflight.registry.CreativeTabRegistry;
import dev.VFF.balancedflight.registry.ItemRegistry;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(BalancedFlight.MOD_ID)
public class BalancedFlight {
    public static final String MOD_ID = "balancedflight";

    public BalancedFlight() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        BlockRegistry.register(bus);
        BlockEntityRegistry.register(bus);
        ItemRegistry.register(bus);
        CreativeTabRegistry.register(bus);
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, BalancedFlightConfig.SPEC, "balancedflight.toml");
    }
}