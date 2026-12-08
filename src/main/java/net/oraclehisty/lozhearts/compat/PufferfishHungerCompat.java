package net.oraclehisty.lozhearts.compat;

import net.axosotle.food_api.util.FoodUtil;
import net.minecraft.world.entity.player.Player;
import net.puffish.attributesmod.api.PuffishAttributes;

/**
 * Pufferfish's Stamina (default 4) is the exhaustion it takes to lose one food point, which is Food API's threshold
 * before its hunger rate: Food API uses 4 / hunger_rate. With both installed the threshold is stamina / hunger_rate, so
 * default stamina gives exactly Food API's value and a hunger rate of 1 gives exactly Pufferfish's. A hunger rate of 0
 * still turns drain off. Only call into this class when both mods are loaded.
 */
public final class PufferfishHungerCompat {
   private PufferfishHungerCompat() {
   }

   public static float applyStamina(Player player, float foodApiThreshold) {
      if (player == null || foodApiThreshold >= FoodUtil.NO_EXHAUSTION) {
         return foodApiThreshold;
      }

      double stamina = player.getAttributeValue(PuffishAttributes.STAMINA);
      if (Double.isNaN(stamina) || stamina < 0.0) {
         return foodApiThreshold;
      }

      return (float)(foodApiThreshold * stamina / FoodUtil.EXHAUSTION);
   }
}
