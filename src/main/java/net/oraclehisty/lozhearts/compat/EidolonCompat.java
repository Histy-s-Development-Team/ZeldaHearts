package net.oraclehisty.lozhearts.compat;

import alexthw.eidolon_repraised.api.capability.ISoul;
import alexthw.eidolon_repraised.registries.EidolonCapabilities;
import alexthw.eidolon_repraised.registries.EidolonPotions;
import net.minecraft.world.entity.player.Player;

/**
 * Reads Eidolon: Repraised's soul hearts. Ethereal health is an extra pool shown after the other hearts, with
 * containers up to its max; Chilled frosts over the filled health hearts (EidolonOverlays.EidolonHearts).
 * Only call into this class when Eidolon is loaded.
 */
public final class EidolonCompat {
   private EidolonCompat() {
   }

   /** Ethereal health in points (quarter hearts), rounded up so a sliver is still visible. */
   public static int etherealHealth(Player player) {
      ISoul soul = player.getCapability(EidolonCapabilities.SOUL_HEART_CAPABILITY);
      return soul != null ? Math.max(0, (int)Math.ceil(soul.getEtherealHealth())) : 0;
   }

   /** Max ethereal health in points; this many quarters get an ethereal container. */
   public static int maxEtherealHealth(Player player) {
      ISoul soul = player.getCapability(EidolonCapabilities.SOUL_HEART_CAPABILITY);
      return soul != null ? Math.max(0, (int)Math.ceil(soul.getMaxEtherealHealth())) : 0;
   }

   public static boolean isChilled(Player player) {
      return player.hasEffect(EidolonPotions.CHILLED_EFFECT);
   }
}
