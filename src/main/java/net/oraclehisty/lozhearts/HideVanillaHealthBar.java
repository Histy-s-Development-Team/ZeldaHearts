package net.oraclehisty.lozhearts;

import net.oraclehisty.lozhearts.client.screens.FourWayHealthBarOverlay;
import net.oraclehisty.lozhearts.configuration.ZeldaRenderConfigConfiguration;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Pre;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@EventBusSubscriber({Dist.CLIENT})
public class HideVanillaHealthBar {
   // Other mods' heart layers that draw vanilla-sized hearts at vanilla positions; the Zelda bar draws these itself.
   private static final ResourceLocation AETHER_SILVER_HEARTS = ResourceLocation.fromNamespaceAndPath("aether", "silver_life_shard_hearts");
   private static final ResourceLocation LSO_HEALTH_OVERHAUL = ResourceLocation.fromNamespaceAndPath("legendarysurvivaloverhaul", "health_overhaul");
   private static final ResourceLocation EIDOLON_HEARTS = ResourceLocation.fromNamespaceAndPath("eidolon_repraised", "hearts");
   private static final ResourceLocation FARMERS_DELIGHT_COMFORT = ResourceLocation.fromNamespaceAndPath("farmersdelight", "comfort");
   private static final ResourceLocation OVEREATING_FAT_HEARTS = ResourceLocation.fromNamespaceAndPath("overatingplus", "fat_armor_hearts");
   private static final ResourceLocation OVEREATING_ABSORPTION = ResourceLocation.fromNamespaceAndPath("overatingplus", "relocated_absorption_hearts");

   // HIGHEST so other mods that take over these layers (e.g. Overflowing Bars) never draw a second health bar on top of ours.
   // The armor layer is left alone when the Zelda armor bar is turned off.
   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void onRenderGuiLayer(Pre event) {
      if (FourWayHealthBarOverlay.isActive()) {
         ResourceLocation name = event.getName();
         if (name.equals(VanillaGuiLayers.PLAYER_HEALTH)) {
            event.setCanceled(true);
         } else if (name.equals(VanillaGuiLayers.ARMOR_LEVEL) && FourWayHealthBarOverlay.drawsArmor()) {
            event.setCanceled(true);
         } else if (name.equals(AETHER_SILVER_HEARTS) && ZeldaRenderConfigConfiguration.AETHER_SILVER_HEARTS.get()) {
            event.setCanceled(true);
         } else if (name.equals(LSO_HEALTH_OVERHAUL) && ZeldaRenderConfigConfiguration.LSO_HEALTH_HEARTS.get()) {
            event.setCanceled(true);
         } else if (name.equals(EIDOLON_HEARTS) && ZeldaRenderConfigConfiguration.EIDOLON_HEARTS.get()) {
            event.setCanceled(true);
         } else if (name.equals(FARMERS_DELIGHT_COMFORT) && ZeldaRenderConfigConfiguration.FARMERS_DELIGHT_COMFORT.get()) {
            event.setCanceled(true);
         } else if ((name.equals(OVEREATING_FAT_HEARTS) || name.equals(OVEREATING_ABSORPTION))
            && ZeldaRenderConfigConfiguration.OVEREATING_FAT_HEARTS.get()) {
            // Overeating moves absorption into its own layer when fat armor outgrows the hearts; the Zelda bar draws
            // absorption after the fat containers instead.
            event.setCanceled(true);
         }
      }
   }
}
