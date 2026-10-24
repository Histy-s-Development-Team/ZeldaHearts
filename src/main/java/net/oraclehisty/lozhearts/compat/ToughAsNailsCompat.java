package net.oraclehisty.lozhearts.compat;

import net.oraclehisty.lozhearts.client.screens.FourWayHealthBarOverlay;
import net.oraclehisty.lozhearts.client.screens.FourWayHealthBarOverlay.FatHearts;
import net.oraclehisty.lozhearts.client.screens.FourWayHealthBarOverlay.HeartSet;
import net.oraclehisty.lozhearts.configuration.ZeldaRenderConfigConfiguration;
import net.minecraft.world.entity.player.Player;
import toughasnails.api.temperature.TemperatureHelper;

/**
 * Tough As Nails replaces normal hearts with overheated ones while the player is fully hyperthermic (MixinGui /
 * TemperatureHooksClient.heartBlit). That mixin only reaches vanilla's heart drawing, which the Zelda bar replaces, so
 * the same rule is applied here. Hypothermia freezes the player the vanilla way, so frozen hearts need nothing extra.
 * Only call into this class when Tough As Nails is loaded.
 */
public final class ToughAsNailsCompat {
   public static final HeartSet OVERHEATED = HeartSet.of(
      "overheatedfullheart", "overheatedthreequarterheart", "overheatedhalfheart", "overheatedquarterheart"
   );
   public static final HeartSet HARDCORE_OVERHEATED = HeartSet.of(
      "hardcoreoverheatedfullheart", "hardcoreoverheatedthreequarterheart", "hardcoreoverheatedhalfheart", "hardcoreoverheatedquarterheart"
   );

   private ToughAsNailsCompat() {
   }

   public static void register() {
      FourWayHealthBarOverlay.registerNormalHeartsOverride(
         ZeldaRenderConfigConfiguration.TOUGH_AS_NAILS_HEARTS::get,
         ToughAsNailsCompat::isOverheated,
         OVERHEATED,
         HARDCORE_OVERHEATED,
         FatHearts.of("overheated"),
         FatHearts.of("hardcoreoverheated")
      );
   }

   private static boolean isOverheated(Player player) {
      return TemperatureHelper.isTemperatureEnabled() && TemperatureHelper.isFullyHyperthermic(player);
   }
}
