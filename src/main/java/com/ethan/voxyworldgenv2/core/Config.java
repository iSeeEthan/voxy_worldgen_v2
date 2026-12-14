package com.ethan.voxyworldgenv2.core;

import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

public final class Config {
    public static final Config DATA;
    public static final ModConfigSpec CONFIG_SPEC;

    public final ModConfigSpec.ConfigValue<Boolean> enabled;
    public final ModConfigSpec.ConfigValue<Integer> generationRadius;
    public final ModConfigSpec.ConfigValue<Integer> update_interval; // legacy field for Compat
    public final ModConfigSpec.ConfigValue<Integer> maxQueueSize;
    public final ModConfigSpec.ConfigValue<Integer> maxActiveTasks;

    private Config(ModConfigSpec.Builder builder) {
        enabled = builder
                .comment("Completely enable or disable the mod's generation logic.")
                .translation("config.voxyworldgenv2.option.enabled")
                .define("mod_enabled", true);

        generationRadius = builder
                .comment("The radius (in chunks) around players to generate.")
                .translation("config.voxyworldgenv2.option.radius")
                .defineInRange("generation_radius", 128, 1, 512);

        update_interval = builder
                .comment("How often to scan for new ungenerated chunks.")
                .translation("config.voxyworldgenv2.option.update_interval")
                .defineInRange("update_interval", 20, 1, 200);

        maxQueueSize = builder
                .comment("Maximum number of chunks to keep in the pending queue.")
                .translation("config.voxyworldgenv2.option.max_queue")
                .define("max_queue", 20000);

        maxActiveTasks = builder
                .comment("Maximum number of chunks generating simultaneously.")
                .translation("config.voxyworldgenv2.option.max_active")
                .defineInRange("max_active", 20, 1, 128);

        builder.build();
    }

    static {
        Pair<Config, ModConfigSpec> pair =
                new ModConfigSpec.Builder().configure(Config::new);

        //Store the resulting values
        DATA = pair.getLeft();
        CONFIG_SPEC = pair.getRight();
    }
}
