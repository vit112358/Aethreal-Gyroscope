package dev.VFF.balancedflight.client;

import dev.VFF.balancedflight.content.gyroscope.AethericGyroscopeBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

public class GyroscopeSoundInstance extends AbstractTickableSoundInstance {

    private final BlockPos pos;

    public GyroscopeSoundInstance(BlockPos pos) {
        super(SoundEvents.BEACON_AMBIENT, SoundSource.BLOCKS, RandomSource.create());
        this.pos = pos;
        this.looping = true;
        this.delay = 0;
        this.volume = 0.3f;
        this.pitch = 0.8f;
        this.x = pos.getX() + 0.5;
        this.y = pos.getY() + 0.5;
        this.z = pos.getZ() + 0.5;
        this.attenuation = Attenuation.LINEAR;
    }

    @Override
    public void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) { stop(); return; }
        if (!(mc.level.getBlockEntity(pos) instanceof AethericGyroscopeBlockEntity be)
                || Math.abs(be.getSpeed()) < 1f) {
            stop();
            return;
        }
        float speed = Math.abs(be.getSpeed());
        this.volume = Math.min(1.0f, speed / 64f) * 0.45f + 0.1f;
        this.pitch  = 0.6f + Math.min(speed, 256f) / 256f * 0.5f;
    }

    @Override
    public boolean canPlaySound() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return false;
        return mc.level.getBlockEntity(pos) instanceof AethericGyroscopeBlockEntity be
            && Math.abs(be.getSpeed()) >= 1f;
    }

    @Override
    public boolean canStartSilent() { return true; }
}