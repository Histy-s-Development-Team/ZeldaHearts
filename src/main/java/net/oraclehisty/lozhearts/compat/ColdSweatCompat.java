package net.oraclehisty.lozhearts.compat;

import com.momosoftworks.coldsweat.api.temperature.effect.TempEffect;
import com.momosoftworks.coldsweat.common.capability.handler.EntityTempManager;
import com.momosoftworks.coldsweat.config.ConfigSettings;
import com.momosoftworks.coldsweat.core.init.ModTempEffects;
import net.minecraft.world.entity.player.Player;

/**
 * Cold Sweat freezes part of the player's max health when they are cold (FreezeHeartsEffect, drawn from its
 * MixinHeartRender / RenderHeartEvent hook on vanilla's heart drawing, which the Zelda bar replaces). The frozen amount
 * is max health x the hearts_freezing_percentage setting x how far into the freezing range the body temperature is,
 * laid over the first hearts. Only call into this class when Cold Sweat is loaded.
 */
public final class ColdSweatCompat {
   private ColdSweatCompat() {
   }

   /** Frozen health in points (quarter hearts), counted from the first heart; 0 when nothing is frozen. */
   public static int frozenHealth(Player player) {
      if (!ConfigSettings.SHOW_FROZEN_HEALTH.get()) {
         return 0;
      }

      double percentage = ConfigSettings.HEARTS_FREEZING_PERCENTAGE.get();
      if (percentage <= 0.0) {
         return 0;
      }

      double factor = EntityTempManager.getTemperatureCap(player)
         .map(cap -> cap.getTempEffects().get(ModTempEffects.FREEZE_HEARTS.get()))
         .map(effect -> effectFactor(effect, player))
         .orElse(0.0);
      return Math.max(0, (int)Math.round(player.getMaxHealth() * percentage * factor));
   }

   private static double effectFactor(TempEffect effect, Player player) {
      return player.isCreative() || player.isSpectator() ? 0.0 : effect.getEffectFactor(player);
   }
}
