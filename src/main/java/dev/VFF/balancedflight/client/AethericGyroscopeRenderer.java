package dev.VFF.balancedflight.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import dev.VFF.balancedflight.content.gyroscope.AethericGyroscopeBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class AethericGyroscopeRenderer extends KineticBlockEntityRenderer<AethericGyroscopeBlockEntity> {

    // Compartilhado com BeamRenderHandler — acesso apenas na render thread
    public static final Set<BlockPos> ACTIVE_POSITIONS = ConcurrentHashMap.newKeySet();

    public AethericGyroscopeRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(AethericGyroscopeBlockEntity be, float partialTicks,
                               PoseStack ms, MultiBufferSource buffers,
                               int light, int overlay) {
        // Registra/remove da lista de raios ativos
        if (Math.abs(be.getSpeed()) >= 1f) {
            ACTIVE_POSITIONS.add(be.getBlockPos());
        } else {
            ACTIVE_POSITIONS.remove(be.getBlockPos());
        }
        super.renderSafe(be, partialTicks, ms, buffers, light, overlay);
    }

    @Override
    public boolean shouldRenderOffScreen(AethericGyroscopeBlockEntity be) {
        return true;
    }
}