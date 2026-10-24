package net.oraclehisty.lozhearts.compat;

import fuzs.overflowingbars.OverflowingBars;
import fuzs.overflowingbars.client.gui.RowCountRenderer;
import fuzs.overflowingbars.config.ClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Bridges to Overflowing Bars' own config and row count renderer so the Zelda bars follow the same settings.
 * Only call into this class when Overflowing Bars is loaded.
 */
public final class OverflowingBarsCompat {
   private OverflowingBarsCompat() {
   }

   private static ClientConfig config() {
      return OverflowingBars.CONFIG.get(ClientConfig.class);
   }

   public static boolean stackHealth() {
      return config().health.allowLayers;
   }

   public static boolean stackArmor() {
      return config().armor.allowLayers;
   }

   /** colorize_first_row: a single row already uses the top-layer colour. */
   public static boolean healthColorizeFirstRow() {
      return config().health.colorizeFirstRow;
   }

   /** inverse_coloring: the top layer keeps the normal look and the layers below it get the colour. */
   public static boolean healthInverseColoring() {
      return config().health.inverseColoring;
   }

   public static boolean armorColorizeFirstRow() {
      return config().armor.colorizeFirstRow;
   }

   public static boolean armorInverseColoring() {
      return config().armor.inverseColoring;
   }

   /** skip_empty_armor_points: when off, the rest of the armor row shows empty armor points. */
   public static boolean armorSkipEmpty() {
      return config().armor.skipEmptyArmorPoints;
   }

   public static boolean healthRowCount() {
      return config().health.allowCount;
   }

   public static boolean armorRowCount() {
      return config().armor.allowCount;
   }

   /** Draws the "2x" style counter left of a bar; value / perLayer is the number of layers. */
   public static void drawRowCount(GuiGraphics guiGraphics, int left, int top, int value, int perLayer) {
      RowCountRenderer.drawBarRowCount(guiGraphics, left - 2, top, value, true, perLayer, Minecraft.getInstance().font);
   }
}
