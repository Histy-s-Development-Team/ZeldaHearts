package net.oraclehisty.lozhearts.configuration;

import java.util.List;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue;

public class ZeldaHeartsConfigConfiguration {
   public static final Builder BUILDER = new Builder();
   public static final ModConfigSpec SPEC;
   public static final ConfigValue<Double> START_HEALTH;
   public static final ConfigValue<Double> EXTRA_HEALTH;
   public static final ConfigValue<List<? extends String>> MOB_CAN_DROP;
   public static final ConfigValue<Double> MOB_DROP_CHANCE;
   public static final ConfigValue<Boolean> BOSS_TAG_DROPS;
   public static final ConfigValue<List<? extends String>> BOSS_CAN_DROP;
   public static final ConfigValue<Double> BOSS_DROP_CHANCE;

   // Order restored from the original bytecode: values must be defined before build() is called.
   static {
      BUILDER.push("health");
      START_HEALTH = BUILDER.comment("Player Start Health points (Default : 12 which equals 3 zelda style hearts)").define("start__health", 12.0);
      EXTRA_HEALTH = BUILDER.comment("How much Health points the player gets after using a heart container (Default : 4 which equals 1 zelda style heart)")
         .define("extra__health", 4.0);
      BUILDER.pop();
      BUILDER.push("heart_drop");
      MOB_CAN_DROP = BUILDER.comment("Adds or removes a mob to the list of mobs that can drop  a Heart Piece")
         .defineList("mob__can__drop", List.of("minecraft:zombie", "minecraft:skeleton"), entry -> true);
      MOB_DROP_CHANCE = BUILDER.comment("Change the chance of all listed mobs dropping a heart piece (Default is 1/100 or 1% chance)")
         .define("mob__drop__chance", 100.0);
      BOSS_TAG_DROPS = BUILDER.comment(
            "Bosses drop a Heart Container automatically: every mob in the c:bosses entity tag (the Ender Dragon, the Wither and bosses other mods tag, e.g. The Aether's and The Undergarden's)"
         )
         .define("boss__tag__drops", true);
      BOSS_CAN_DROP = BUILDER.comment(
            "More mobs that drop a Heart Container, for bosses a mod didn't put in the c:bosses tag (or every boss if boss__tag__drops is off)"
         )
         .defineList("boss__can__drop", List.of("minecraft:ender_dragon", "minecraft:wither"), entry -> true);
      BOSS_DROP_CHANCE = BUILDER.comment("Change the chance of all listed boss mobs dropping a heart container (Default is 1/1 or 100% chance)")
         .define("boss__drop__chance", 1.0);
      BUILDER.pop();
      SPEC = BUILDER.build();
   }
}
