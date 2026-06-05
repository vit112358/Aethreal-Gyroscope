package dev.VFF.balancedflight.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.VFF.balancedflight.BalancedFlight;
import dev.VFF.balancedflight.content.gyroscope.AethericGyroscopeBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.util.Iterator;

@Mod.EventBusSubscriber(modid = BalancedFlight.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class BeamRenderHandler {

    private static final ResourceLocation BEAM_TEXTURE =
        new ResourceLocation("textures/entity/beacon_beam.png");

    private static final RenderType BEAM_INNER = RenderType.beaconBeam(BEAM_TEXTURE, false);
    private static final RenderType BEAM_OUTER = RenderType.beaconBeam(BEAM_TEXTURE, true);

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.isPaused()) return;

        RandomSource rand = mc.level.getRandom();
        for (BlockPos pos : AethericGyroscopeRenderer.ACTIVE_POSITIONS) {
            if (!(mc.level.getBlockEntity(pos) instanceof AethericGyroscopeBlockEntity be)
                    || Math.abs(be.getSpeed()) < 1f) continue;

            // 1–2 END_ROD particles per tick inside the glass box
            int count = 1 + rand.nextInt(2);
            for (int i = 0; i < count; i++) {
                double px = pos.getX() + 0.30 + rand.nextDouble() * 0.40;
                double py = pos.getY() + 0.35 + rand.nextDouble() * 0.55;
                double pz = pos.getZ() + 0.30 + rand.nextDouble() * 0.40;
                double vx = (rand.nextDouble() - 0.5) * 0.02;
                double vy = rand.nextDouble() * 0.015 + 0.003;
                double vz = (rand.nextDouble() - 0.5) * 0.02;
                mc.level.addParticle(ParticleTypes.END_ROD, px, py, pz, vx, vy, vz);
            }
        }
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;

        Vec3 cam = event.getCamera().getPosition();
        PoseStack ms = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        float pt = event.getPartialTick();
        long gameTime = mc.level.getGameTime();
        float scroll = -(gameTime + pt) * 0.025f;

        Iterator<BlockPos> iter = AethericGyroscopeRenderer.ACTIVE_POSITIONS.iterator();
        while (iter.hasNext()) {
            BlockPos pos = iter.next();
            if (!(mc.level.getBlockEntity(pos) instanceof AethericGyroscopeBlockEntity be)
                    || Math.abs(be.getSpeed()) < 1f) {
                iter.remove();
                continue;
            }

            // ── Skyward beam ──────────────────────────────────────────────
            ms.pushPose();
            ms.translate(pos.getX() - cam.x + 0.5, pos.getY() - cam.y + 1.0, pos.getZ() - cam.z + 0.5);
            drawLayer(ms, buffers.getBuffer(BEAM_INNER), 1f, 0.6f, 0f, 0.9f, 0.08f, scroll);
            drawLayer(ms, buffers.getBuffer(BEAM_OUTER), 1f, 0.6f, 0f, 0.25f, 0.14f, scroll * 0.7f);
            ms.popPose();

            // ── Ground glow — flat orange halo directly below the block ───
            ms.pushPose();
            ms.translate(pos.getX() - cam.x + 0.5, pos.getY() - cam.y - 0.01, pos.getZ() - cam.z + 0.5);
            drawGroundGlow(ms, buffers.getBuffer(BEAM_OUTER), 1f, 0.55f, 0f, 0.20f, 2.5f);
            ms.popPose();
        }

        buffers.endBatch(BEAM_INNER);
        buffers.endBatch(BEAM_OUTER);
    }

    /** Four vertical panels forming a beacon-style beam. */
    private static void drawLayer(PoseStack ms, VertexConsumer vc,
                                   float r, float g, float b, float a,
                                   float radius, float scroll) {
        Matrix4f mat = ms.last().pose();
        Matrix3f nrm = ms.last().normal();
        int h = 1024;
        float v0 = scroll, v1 = scroll + h * 0.25f;
        float[][] c = {{-radius,-radius},{radius,-radius},{radius,radius},{-radius,radius}};
        for (int i = 0; i < 4; i++) {
            float x0=c[i][0], z0=c[i][1], x1=c[(i+1)%4][0], z1=c[(i+1)%4][1];
            vc.vertex(mat,x0,h,z0).color(r,g,b,a).uv(1,v0).uv2(LightTexture.FULL_BRIGHT).normal(nrm,0,1,0).endVertex();
            vc.vertex(mat,x0,0,z0).color(r,g,b,a).uv(1,v1).uv2(LightTexture.FULL_BRIGHT).normal(nrm,0,1,0).endVertex();
            vc.vertex(mat,x1,0,z1).color(r,g,b,a).uv(0,v1).uv2(LightTexture.FULL_BRIGHT).normal(nrm,0,1,0).endVertex();
            vc.vertex(mat,x1,h,z1).color(r,g,b,a).uv(0,v0).uv2(LightTexture.FULL_BRIGHT).normal(nrm,0,1,0).endVertex();
        }
    }

    /** Single horizontal quad for the ground glow pool, facing upward. */
    private static void drawGroundGlow(PoseStack ms, VertexConsumer vc,
                                        float r, float g, float b, float a,
                                        float halfSize) {
        Matrix4f mat = ms.last().pose();
        Matrix3f nrm = ms.last().normal();
        int lv = LightTexture.FULL_BRIGHT;
        vc.vertex(mat,-halfSize,0,-halfSize).color(r,g,b,a).uv(0,0).uv2(lv).normal(nrm,0,1,0).endVertex();
        vc.vertex(mat,-halfSize,0, halfSize).color(r,g,b,a).uv(0,1).uv2(lv).normal(nrm,0,1,0).endVertex();
        vc.vertex(mat, halfSize,0, halfSize).color(r,g,b,a).uv(1,1).uv2(lv).normal(nrm,0,1,0).endVertex();
        vc.vertex(mat, halfSize,0,-halfSize).color(r,g,b,a).uv(1,0).uv2(lv).normal(nrm,0,1,0).endVertex();
    }
}