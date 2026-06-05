package dev.VFF.balancedflight.registry;

import dev.VFF.balancedflight.BalancedFlight;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ItemRegistry {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, BalancedFlight.MOD_ID);

    public static final RegistryObject<Item> AETHERIC_GYROSCOPE =
            ITEMS.register("aetheric_gyroscope", () ->
                    new BlockItem(
                            BlockRegistry.AETHERIC_GYROSCOPE.get(),
                            new Item.Properties()
                    ));

    public static void register(IEventBus bus) { ITEMS.register(bus); }
}
