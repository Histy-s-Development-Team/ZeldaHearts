package net.oraclehisty.lozhearts.compat.mixin.foodapi;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.player.Player;
import net.oraclehisty.lozhearts.compat.PufferfishHungerCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * With Food API owning the exhaustion constants in FoodData.tick (see HungerMixinPriority), Pufferfish's Stamina is
 * applied on top of Food API's own threshold, so both attributes keep working. Only applied when Food API and
 * Pufferfish's Attributes are both installed.
 */
@Pseudo
@Mixin(targets = "net.axosotle.food_api.util.HungerUtil", remap = false)
public abstract class PufferfishStaminaThresholdMixin {
   @ModifyReturnValue(method = "getExhaustionThreshold", at = @At("RETURN"))
   private static float loz_hearts$applyStamina(float threshold, @Local(argsOnly = true) Player player) {
      return PufferfishHungerCompat.applyStamina(player, threshold);
   }
}
