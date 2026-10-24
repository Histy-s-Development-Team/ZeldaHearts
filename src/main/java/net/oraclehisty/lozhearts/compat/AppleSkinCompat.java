package net.oraclehisty.lozhearts.compat;

import net.oraclehisty.lozhearts.client.screens.FourWayHealthBarOverlay;
import net.oraclehisty.lozhearts.configuration.ZeldaRenderConfigConfiguration;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.common.NeoForge;
import squeek.appleskin.api.event.HUDOverlayEvent;

/**
 * AppleSkin previews health restored by held food with vanilla half-heart icons at vanilla positions (2 HP per icon).
 * That lines up with nothing once hearts are 4 HP each, so we cancel its health preview and draw our own quarter-heart
 * preview over the Zelda hearts instead. Only loaded when AppleSkin is present.
 */
public final class AppleSkinCompat {
   private static final ResourceLocation HEALTH_RESTORED_LAYER = ResourceLocation.fromNamespaceAndPath("appleskin", "health_restored");
   // AppleSkin's default max_hud_overlay_flash_alpha
   private static final float MAX_FLASH_ALPHA = 0.65F;

   private AppleSkinCompat() {
   }

   public static void register() {
      NeoForge.EVENT_BUS.addListener(AppleSkinCompat::onHealthRestored);
      if (ModList.get().isLoaded("overflowingbars")) {
         // Overflowing Bars cancels AppleSkin's health preview because it can't line it up with its stacked hearts.
         // With Zelda hearts drawing the health bar that reason no longer applies, so let the layer run again.
         NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, true, RenderGuiLayerEvent.Pre.class, AppleSkinCompat::onRenderGuiLayer);
      }
   }

   private static boolean previewEnabled() {
      return FourWayHealthBarOverlay.isActive() && ZeldaRenderConfigConfiguration.APPLESKIN_HEALTH_PREVIEW.get();
   }

   private static void onRenderGuiLayer(RenderGuiLayerEvent.Pre event) {
      if (event.isCanceled() && event.getName().equals(HEALTH_RESTORED_LAYER) && previewEnabled()) {
         event.setCanceled(false);
      }
   }

   private static void onHealthRestored(HUDOverlayEvent.HealthRestored event) {
      if (!FourWayHealthBarOverlay.isActive()) {
         return;
      }

      event.setCanceled(true);
      Player player = Minecraft.getInstance().player;
      float alpha = flashAlpha(Minecraft.getInstance().gui.getGuiTicks());
      if (previewEnabled() && player != null && alpha > 0.0F) {
         FourWayHealthBarOverlay.drawHealthPreview(event.guiGraphics, player, event.modifiedHealth, alpha);
      }
   }

   /** Same triangle wave AppleSkin uses for its flashing overlays: -0.5 to 1.5 and back in steps of 0.125 per tick, clamped. */
   private static float flashAlpha(int guiTicks) {
      int phase = guiTicks % 32;
      float unclamped = phase < 16 ? -0.5F + phase * 0.125F : 1.5F - (phase - 16) * 0.125F;
      return Math.max(0.0F, Math.min(1.0F, unclamped)) * MAX_FLASH_ALPHA;
   }
}
