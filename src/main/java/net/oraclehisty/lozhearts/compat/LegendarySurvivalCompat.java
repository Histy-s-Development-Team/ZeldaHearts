package net.oraclehisty.lozhearts.compat;

import net.minecraft.world.entity.player.Player;
import sfiomn.legendarysurvivaloverhaul.api.health.HealthUtil;
import sfiomn.legendarysurvivaloverhaul.config.Config;
import sfiomn.legendarysurvivaloverhaul.util.AttachmentUtil;

/**
 * Reads Legendary Survival Overhaul's health overhaul state. Broken hearts are whole vanilla hearts (2 points) taken off
 * max health, shield health is a separate damage pool. Only call into this class when the mod is loaded.
 */
public final class LegendarySurvivalCompat {
   private LegendarySurvivalCompat() {
   }

   public static boolean healthOverhaulEnabled() {
      return Config.Baked.healthOverhaulEnabled;
   }

   /** Broken health in points (quarter hearts). */
   public static int brokenHealth(Player player) {
      return Math.max(0, HealthUtil.getEffectiveBrokenHearts(player)) * 2;
   }

   /** Shield health in points (quarter hearts), rounded up so a sliver of shield is still visible. */
   public static int shieldHealth(Player player) {
      return Math.max(0, (int)Math.ceil(AttachmentUtil.getHealthAttachment(player).getShieldHealth()));
   }
}
