package net.yuguang.morecreateburnerswithemberburner.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public class CommonConfig {

    public static final ModConfigSpec COMMON_CONFIG;
    public static final ModConfigSpec.ConfigValue<Double> EMBER_BURNER_MAX_CAPACITY;
    public static final ModConfigSpec.ConfigValue<Double> EMBER_BURNER_EMBER_COST;
    public static final ModConfigSpec.ConfigValue<Double> EMBER_BURNER_HEATING_RATE;
    public static final ModConfigSpec.ConfigValue<Double> EMBER_BURNER_COOLING_RATE;
    public static final ModConfigSpec.ConfigValue<Double> EMBER_BURNER_RATE_BELLOWS_MULTIPLIER;
    public static final ModConfigSpec.ConfigValue<Double> EMBER_BURNER_MAX_HEAT;
    public static final ModConfigSpec.ConfigValue<Double> EMBER_BURNER_MAX_HEAT_BELLOWS_1;
    public static final ModConfigSpec.ConfigValue<Double> EMBER_BURNER_MAX_HEAT_BELLOWS_2;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.comment("Settings for ember burner's parameters")
                .push("ember_burner");

        EMBER_BURNER_MAX_CAPACITY = builder
                .comment("The max amount of ember capacity.")
                .define("max_capacity", 6000.0);
        EMBER_BURNER_EMBER_COST = builder
                .comment("The amount of ember consumed per tick.")
                .define("ember_cost", 1.0);
        EMBER_BURNER_HEATING_RATE = builder
                .comment("The amount of heat gained per second when consuming ember.")
                .define("heating_rate", 1.5);
        EMBER_BURNER_COOLING_RATE = builder
                .comment("The amount of heat lost per second when not consuming ember.")
                .define("cooling_rate", 1.0);
        EMBER_BURNER_RATE_BELLOWS_MULTIPLIER = builder
                .comment("The value to multiply on the heating rate and the cooling rate when ember burner is adjacent to atmospheric bellows.")
                .define("rate_multiplier", 2.0);
        EMBER_BURNER_MAX_HEAT = builder
                .comment("The maximum heat value the ember burner can reach without atmospheric bellows.")
                .define("max_heat", 300.0);
        EMBER_BURNER_MAX_HEAT_BELLOWS_1 = builder
                .comment("The maximum heat value the ember burner adjacent to atmospheric bellows can reach.")
                .define("max_heat_1", 400.0);
        EMBER_BURNER_MAX_HEAT_BELLOWS_2 = builder
                .comment("The maximum heat value the ember burner one block away from atmospheric bellows can reach.")
                .define("max_heat_2", 340.0);

        builder.pop();

        COMMON_CONFIG = builder.build();
    }
}
