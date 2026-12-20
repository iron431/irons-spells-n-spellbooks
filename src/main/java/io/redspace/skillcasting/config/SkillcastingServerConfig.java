package io.redspace.skillcasting.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class SkillcastingServerConfig {
    public static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.ConfigValue<Boolean> CAN_ATTACK_OWN_SUMMONS;

    static {
        BUILDER.comment("Lets owners and their spells hurt their own summons.");
        CAN_ATTACK_OWN_SUMMONS = BUILDER.define("canAttackOwnSummons", false);
        SPEC = BUILDER.build();
    }
}
