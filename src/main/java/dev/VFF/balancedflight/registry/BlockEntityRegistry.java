package dev.VFF.balancedflight.registry;

import dev.VFF.balancedflight.BalancedFlight;
import dev.VFF.balancedflight.content.gyroscope.AethericGyroscopeBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class BlockEntityRegistry {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, BalancedFlight.MOD_ID);

    @SuppressWarnings("ConstantConditions")
    public static final RegistryObject<BlockEntityType<AethericGyroscopeBlockEntity>>
            AETHERIC_GYROSCOPE = BLOCK_ENTITIES.register("aetheric_gyroscope", () ->
            BlockEntityType.Builder.of(
                    AethericGyroscopeBlockEntity::new,
                    BlockRegistry.AETHERIC_GYROSCOPE.get()
            ).build(null));

    public static void register(IEventBus bus) { BLOCK_ENTITIES.register(bus); }
}
