package dev.VFF.balancedflight.registry;

import dev.VFF.balancedflight.BalancedFlight;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class CreativeTabRegistry {
    public static final DeferredRegister<CreativeModeTab> TABS =
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB, BalancedFlight.MOD_ID);

    public static final RegistryObject<CreativeModeTab> TAB =
        TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.balancedflight"))
            .icon(() -> ItemRegistry.AETHERIC_GYROSCOPE.get().getDefaultInstance())
            .displayItems((params, output) -> output.accept(ItemRegistry.AETHERIC_GYROSCOPE.get()))
            .build());

    public static void register(IEventBus bus) { TABS.register(bus); }
}