package net.oraclehisty.lozhearts.configuration;

import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue;

public class ZeldaRenderConfigConfiguration {
   public static final Builder BUILDER = new Builder();
   public static final ModConfigSpec SPEC;
   public static final ConfigValue<Boolean> FOUR_WAY_HEARTS;
   public static final ConfigValue<Boolean> MALICE_HEARTS;
   public static final ConfigValue<Boolean> ZELDA_ARMOR_BAR;
   public static final ConfigValue<Boolean> OVERFLOWING_BARS_STYLE;
   public static final ConfigValue<Boolean> OVERFLOWING_BARS_LAYER_COLORS;
   public static final ConfigValue<Boolean> APPLESKIN_HEALTH_PREVIEW;
   public static final ConfigValue<Boolean> AETHER_SILVER_HEARTS;
   public static final ConfigValue<Boolean> LSO_HEALTH_HEARTS;
   public static final ConfigValue<Boolean> UNDERGARDEN_VIRULENT_HEARTS;
   public static final ConfigValue<Boolean> EIDOLON_HEARTS;
   public static final ConfigValue<Boolean> FARMERS_DELIGHT_COMFORT;
   public static final ConfigValue<Boolean> OVEREATING_FAT_HEARTS;
   public static final ConfigValue<Boolean> TOUGH_AS_NAILS_HEARTS;
   public static final ConfigValue<Boolean> COLD_SWEAT_HEARTS;

   // Order restored from the original bytecode: values must be defined before build() is called.
   static {
      BUILDER.push("render");
      FOUR_WAY_HEARTS = BUILDER.comment(
            "Controls if the custom hearts are used or just the vanilla hearts are used ( true = four way hearts, false = vanilla hearts)"
         )
         .define("four__way__hearts", true);
      MALICE_HEARTS = BUILDER.comment(
            "Changes the look of wither hearts to be purple instead of black to match the look of malice hearts from TOTK  and make them more visible(Default is false which is the vanilla black wither hearts)"
         )
         .define("malice__hearts", false);
      ZELDA_ARMOR_BAR = BUILDER.comment("Draws armor as a row of quarter armor icons above the hearts (false = leave the armor bar to vanilla or other mods)")
         .define("zelda__armor__bar", true);
      BUILDER.pop();
      BUILDER.push("compat");
      OVERFLOWING_BARS_STYLE = BUILDER.comment(
            "When Overflowing Bars is installed, stack health and armor in its layered style (one row, orange/cyan overflow layers, row count) using quarter icons"
         )
         .define("overflowing__bars__style", true);
      OVERFLOWING_BARS_LAYER_COLORS = BUILDER.comment(
            "With Overflowing Bars stacking, give every layer its own colour (hearts: orange, yellow, lime, teal, blue, purple, pink; armor: cyan, gold, lime, purple, red; then repeating), each drawn over the colour before it. Off: exactly like Overflowing Bars, where every layer is orange / cyan over the normal look. Not used with Overflowing Bars' inverse_coloring"
         )
         .define("overflowing__bars__layer__colors", true);
      APPLESKIN_HEALTH_PREVIEW = BUILDER.comment(
            "When AppleSkin is installed, show its estimated health gain from held food as flashing quarter hearts instead of misaligned vanilla hearts"
         )
         .define("appleskin__health__preview", true);
      AETHER_SILVER_HEARTS = BUILDER.comment("When The Aether is installed, frame the hearts granted by Life Shards in silver like Aether does (also needs Aether's own enable_silver_hearts)")
         .define("aether__silver__hearts", true);
      LSO_HEALTH_HEARTS = BUILDER.comment(
            "When Legendary Survival Overhaul's health overhaul is enabled, draw its broken hearts and shield health as quarter hearts in the Zelda bar"
         )
         .define("lso__health__hearts", true);
      UNDERGARDEN_VIRULENT_HEARTS = BUILDER.comment("When The Undergarden is installed, show Virulence as purple quarter hearts")
         .define("undergarden__virulent__hearts", true);
      EIDOLON_HEARTS = BUILDER.comment(
            "When Eidolon: Repraised is installed, draw its ethereal hearts as quarter hearts after the others, and Chilled as frost on the hearts"
         )
         .define("eidolon__hearts", true);
      FARMERS_DELIGHT_COMFORT = BUILDER.comment("When Farmer's Delight is installed, run the Comfort sheen across the bottom row of quarter hearts")
         .define("farmers__delight__comfort", true);
      OVEREATING_FAT_HEARTS = BUILDER.comment("When Overeating Plus is installed, draw fat armor as quarter hearts over the health hearts")
         .define("overeating__fat__hearts", true);
      TOUGH_AS_NAILS_HEARTS = BUILDER.comment("When Tough As Nails is installed, show its overheated hearts (hyperthermia) as quarter hearts; its cold side uses the frozen hearts")
         .define("tough__as__nails__hearts", true);
      COLD_SWEAT_HEARTS = BUILDER.comment("When Cold Sweat is installed, show its frozen health as ice over the first quarter hearts")
         .define("cold__sweat__hearts", true);
      BUILDER.pop();
      SPEC = BUILDER.build();
   }
}
