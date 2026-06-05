package dev.VFF.balancedflight.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import dev.VFF.balancedflight.content.gyroscope.AethericGyroscopeBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class AethericGyroscopeRenderer extends KineticBlockEntityRenderer<AethericGyroscopeBlockEntity> {

    /** Shared with BeamRenderHandler — render thread only. */
    public static final Set<BlockPos> ACTIVE_POSITIONS = ConcurrentHashMap.newKeySet();

    private static final Map<BlockPos, GyroscopeSoundInstance> ACTIVE_SOUNDS = new HashMap<>();

    private static final ResourceLocation GLOW_TEX =
        new ResourceLocation("balancedflight", "textures/block/gyro_glow.png");
    private static final RenderType NUCLEUS_RT = RenderType.beaconBeam(GLOW_TEX, true);

    public AethericGyroscopeRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(AethericGyroscopeBlockEntity be, float partialTicks,
                               PoseStack ms, MultiBufferSource buffers,
                               int light, int overlay) {
        float speed = Math.abs(be.getSpeed());
        BlockPos pos = be.getBlockPos();

        if (speed >= 1f) {
            ACTIVE_POSITIONS.add(pos);
            manageSound(pos);
        } else {
            ACTIVE_POSITIONS.remove(pos);
            stopSound(pos);
        }

        // Render static model (base + glass) via KineticBER — nucleus removed from JSON
        super.renderSafe(be, partialTicks, ms, buffers, light, overlay);

        // Render spinning gyroscope nucleus on top, with independent rotation speed
        if (speed >= 1f && be.getLevel() != null) {
            float angle = (be.getLevel().getGameTime() + partialTicks) * be.getSpeed() * 0.3f;
            renderNucleus(ms, buffers, angle);
        }
    }

    private static void manageSound(BlockPos pos) {
        GyroscopeSoundInstance existing = ACTIVE_SOUNDS.get(pos);
        if (existing == null || existing.isStopped()) {
            GyroscopeSoundInstance sound = new GyroscopeSoundInstance(pos);
            Minecraft.getInstance().getSoundManager().play(sound);
            ACTIVE_SOUNDS.put(pos, sound);
        }
    }

    private static void stopSound(BlockPos pos) {
        GyroscopeSoundInstance sound = ACTIVE_SOUNDS.remove(pos);
        if (sound != null) Minecraft.getInstance().getSoundManager().stop(sound);
    }

    private static void renderNucleus(PoseStack ms, MultiBufferSource buffers, float angle) {
        ms.pushPose();
        // Rotate around Y through block center (0.5, _, 0.5)
        ms.translate(0.5, 0, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(angle));
        ms.translate(-0.5, 0, -0.5);

        VertexConsumer vc = buffers.getBuffer(NUCLEUS_RT);

        // Horizontal gyroscope disc — thin slab spanning full width
        renderBox(ms, vc, 0.125f, 0.500f, 0.125f, 0.875f, 0.5313f, 0.875f,
                  0.3f, 0.9f, 1.0f, 0.9f);
        // Vertical gyroscope blade — thin tall blade (perpendicular indicator)
        renderBox(ms, vc, 0.469f, 0.3125f, 0.125f, 0.531f, 0.6875f, 0.875f,
                  0.3f, 0.9f, 1.0f, 0.85f);

        ms.popPose();
    }

    private static void renderBox(PoseStack ms, VertexConsumer vc,
                                   float x0, float y0, float z0,
                                   float x1, float y1, float z1,
                                   float r, float g, float b, float a) {
        Matrix4f m = ms.last().pose();
        Matrix3f n = ms.last().normal();
        int lv = LightTexture.FULL_BRIGHT;
        quad(vc,m,n, x0,y0,z1, x1,y0,z1, x1,y0,z0, x0,y0,z0, r,g,b,a,lv, 0,-1,0);
        quad(vc,m,n, x0,y1,z0, x1,y1,z0, x1,y1,z1, x0,y1,z1, r,g,b,a,lv, 0,1,0);
        quad(vc,m,n, x1,y1,z0, x0,y1,z0, x0,y0,z0, x1,y0,z0, r,g,b,a,lv, 0,0,-1);
        quad(vc,m,n, x0,y1,z1, x1,y1,z1, x1,y0,z1, x0,y0,z1, r,g,b,a,lv, 0,0,1);
        quad(vc,m,n, x0,y1,z0, x0,y1,z1, x0,y0,z1, x0,y0,z0, r,g,b,a,lv, -1,0,0);
        quad(vc,m,n, x1,y1,z1, x1,y1,z0, x1,y0,z0, x1,y0,z1, r,g,b,a,lv, 1,0,0);
    }

    private static void quad(VertexConsumer vc, Matrix4f m, Matrix3f n,
                              float ax, float ay, float az,
                              float bx, float by, float bz,
                              float cx, float cy, float cz,
                              float dx, float dy, float dz,
                              float r, float g, float b, float a, int light,
                              float nx, float ny, float nz) {
        vc.vertex(m,ax,ay,az).color(r,g,b,a).uv(0,0).uv2(light).normal(n,nx,ny,nz).endVertex();
        vc.vertex(m,bx,by,bz).color(r,g,b,a).uv(1,0).uv2(light).normal(n,nx,ny,nz).endVertex();
        vc.vertex(m,cx,cy,cz).color(r,g,b,a).uv(1,1).uv2(light).normal(n,nx,ny,nz).endVertex();
        vc.vertex(m,dx,dy,dz).color(r,g,b,a).uv(0,1).uv2(light).normal(n,nx,ny,nz).endVertex();
    }

    @Override
    public boolean shouldRenderOffScreen(AethericGyroscopeBlockEntity be) {
        return true;
    }
}