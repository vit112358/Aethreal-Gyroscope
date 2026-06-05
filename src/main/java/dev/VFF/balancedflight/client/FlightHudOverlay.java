package dev.VFF.balancedflight.client;

import dev.VFF.balancedflight.BalancedFlight;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BalancedFlight.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class FlightHudOverlay {

    private static final ResourceLocation WINGS_TEXTURE =
        new ResourceLocation(BalancedFlight.MOD_ID, "textures/gui/wings_icon.png");

    @SubscribeEvent
    public static void onRenderHud(RenderGuiOverlayEvent.Post event) {
        if (event.getOverlay() != VanillaGuiOverlay.HOTBAR.type()) return;

        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) return;

        // Mostra apenas se tiver mayfly sem ser criativo/espectador
        if (!player.getAbilities().mayfly || player.isCreative() || player.isSpectator()) return;

        GuiGraphics g = event.getGuiGraphics();
        int sw = event.getWindow().getGuiScaledWidth();

        int x = sw - 28;
        int y = 10;

        // Fundo escuro semi-transparente
        g.fill(x - 3, y - 3, x + 20, y + 30, 0xAA111111);
        // Borda sutil
        g.fill(x - 3, y - 3, x + 20, y - 2, 0xAA444444); // topo
        g.fill(x - 3, y + 29, x + 20, y + 30, 0xAA444444); // base
        g.fill(x - 3, y - 2, x - 2, y + 29, 0xAA444444); // esq
        g.fill(x + 19, y - 2, x + 20, y + 29, 0xAA444444); // dir

        // Ícone de asas (16x16)
        g.blit(WINGS_TEXTURE, x, y, 0, 0, 16, 16, 16, 16);

        // Linha: "Ethereal Flight" em pequeno
        g.pose().pushPose();
        g.pose().translate(x - 1, y + 17, 0);
        g.pose().scale(0.6f, 0.6f, 1f);
        g.drawString(mc.font, "Ethereal Flight", 0, 0, 0xFFCCCCFF, false);
        g.pose().popPose();

        // Símbolo ∞ centralizado — cor laranja blaze
        String inf = "∞";
        int iw = mc.font.width(inf);
        g.drawString(mc.font, inf, x + 8 - iw / 2, y + 25, 0xFFFF9900, true);
    }
}