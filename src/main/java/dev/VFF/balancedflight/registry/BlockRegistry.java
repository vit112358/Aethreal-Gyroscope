package dev.VFF.balancedflight.registry;

import dev.VFF.balancedflight.BalancedFlight;
import dev.VFF.balancedflight.content.gyroscope.AethericGyroscopeBlock;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class BlockRegistry {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, BalancedFlight.MOD_ID);

    public static final RegistryObject<Block> AETHERIC_GYROSCOPE =
            BLOCKS.register("aetheric_gyroscope", AethericGyroscopeBlock::new);

    public static void register(IEventBus bus) { BLOCKS.register(bus); }
}
