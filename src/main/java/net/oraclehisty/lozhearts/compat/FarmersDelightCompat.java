package net.oraclehisty.lozhearts.compat;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import vectorwing.farmersdelight.common.registry.ModEffects;

/**
 * Farmer's Delight's Comfort shows a sheen sweeping across the bottom row of hearts while it is healing you
 * (HUDOverlays.ComfortOverlay). The Zelda hearts have the same outline as vanilla's, so this draws Farmer's Delight's
 * own sheen sprite over the bottom Zelda row. Only call into this class when Farmer's Delight is loaded.
 */
public final class FarmersDelightCompat {
   // Loaded from Farmer's Delight's own jar at runtime; nothing is copied.
   private static final ResourceLocation FD_ICONS = ResourceLocation.fromNamespaceAndPath("farmersdelight", "textures/gui/fd_icons.png");
   private static final int[] SHEEN_WIDTH = {5, 9};

   private FarmersDelightCompat() {
   }

   /** Same conditions as Farmer's Delight: Comfort, no saturation, missing health, and not already regenerating. */
   public static boolean showComfort(Player player) {
      return player.hasEffect(ModEffects.COMFORT)
         && player.getFoodData().getSaturationLevel() == 0.0F
         && player.isHurt()
         && !player.hasEffect(MobEffects.REGENERATION);
   }

   /** Sweeps the sheen across `slots` icons starting at (left, top), one column every two ticks, like Farmer's Delight. */
   public static void drawComfort(GuiGraphics guiGraphics, int left, int top, int slots, int guiTicks) {
      int sheen = guiTicks % 50;
      int frame = sheen % 2;
      RenderSystem.enableBlend();
      for (int column = 0; column < slots; column++) {
         int x = left + column * 8;
         if (column == sheen / 2) {
            guiGraphics.blit(FD_ICONS, x, top, 0, 9, SHEEN_WIDTH[frame], 9);
         }

         if (column == sheen / 2 - 1 && frame == 0) {
            guiGraphics.blit(FD_ICONS, x + 5, top, 5, 9, 4, 9);
         }
      }
      RenderSystem.disableBlend();
   }
}
