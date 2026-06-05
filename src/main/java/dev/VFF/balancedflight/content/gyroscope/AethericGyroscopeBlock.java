package dev.VFF.balancedflight.content.gyroscope;

import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.block.IBE;
import dev.VFF.balancedflight.registry.BlockEntityRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class AethericGyroscopeBlock extends KineticBlock implements IBE<AethericGyroscopeBlockEntity> {

    public AethericGyroscopeBlock() {
        super(BlockBehaviour.Properties.of()
            .strength(5.0f, 1200.0f)
            .requiresCorrectToolForDrops()
            .sound(SoundType.NETHERITE_BLOCK)
            .lightLevel(state -> 15));
    }

    @Override
    public Class<AethericGyroscopeBlockEntity> getBlockEntityClass() {
        return AethericGyroscopeBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends AethericGyroscopeBlockEntity> getBlockEntityType() {
        return BlockEntityRegistry.AETHERIC_GYROSCOPE.get();
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos,
                                   BlockState state, Direction face) {
        return face == Direction.DOWN;
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return Direction.Axis.Y;
    }
}