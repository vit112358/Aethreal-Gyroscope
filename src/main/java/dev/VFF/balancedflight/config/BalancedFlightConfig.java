package dev.VFF.balancedflight.config;

import net.minecraftforge.common.ForgeConfigSpec;

public class BalancedFlightConfig {

    public static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.IntValue MAX_RADIUS;
    public static final ForgeConfigSpec.DoubleValue STRESS_PER_PLAYER;
    public static final ForgeConfigSpec.IntValue REVOKE_COOLDOWN_TICKS;

    static {
        BUILDER.comment("Balanced Flight Reimagined — Server Config").push("gameplay");

        MAX_RADIUS = BUILDER
            .comment("Maximum flight radius in blocks (1 RPM = 1 block). Hard cap.")
            .defineInRange("maxRadius", 256, 1, 1024);

        STRESS_PER_PLAYER = BUILDER
            .comment("Extra stress units added per player currently in flight.")
            .defineInRange("stressPerPlayer", 8.0, 0.0, 128.0);

        REVOKE_COOLDOWN_TICKS = BUILDER
            .comment("Ticks before a player can re-receive flight after it was revoked (20 = 1 second).")
            .defineInRange("revokeCooldownTicks", 60, 0, 1200);

        BUILDER.pop();
        SPEC = BUILDER.build();
    }
}