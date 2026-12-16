package com.oceastra.oceastra_broom;

import net.neoforged.neoforge.common.ModConfigSpec;

public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    // Broom Entity Configuration
    public static final ModConfigSpec.IntValue CHECK_INTERVAL = BUILDER
            .comment("Smart hover mode player position check interval (ticks)")
            .defineInRange("checkInterval", 5, 1, 10);

    public static final ModConfigSpec.DoubleValue MAX_HORIZONTAL_SPEED = BUILDER
            .comment("Maximum horizontal speed (soft cap)")
            .defineInRange("maxHorizontalSpeed", 1.5D, 0.1D, 10.0D);

    public static final ModConfigSpec.DoubleValue ACC_LINEAR_FACTOR = BUILDER
            .comment("Linear acceleration factor (applied to all linear accelerations)")
            .defineInRange("accLinearFactor", 1.0D, 0.0D, 5.0D);

    public static final ModConfigSpec.DoubleValue ACC_ANGULAR_FACTOR = BUILDER
            .comment("Angular acceleration factor (applied to all angular accelerations)")
            .defineInRange("accAngularFactor", 1.0D, 0.0D, 5.0D);

    static final ModConfigSpec SPEC = BUILDER.build();
}