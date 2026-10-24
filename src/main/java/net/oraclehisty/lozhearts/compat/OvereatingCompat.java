package net.oraclehisty.lozhearts.compat;

import com.overatingplus.attachment.OversaturationAttachments;
import com.overatingplus.attachment.OversaturationData;
import com.overatingplus.client.OversaturationHudLayers;
import com.overatingplus.logic.OversaturationLogic;
import net.oraclehisty.lozhearts.client.screens.FourWayHealthBarOverlay;
import net.oraclehisty.lozhearts.configuration.ZeldaRenderConfigConfiguration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Reads Overeating Plus fat armor. Fat armor is drawn over the health hearts from the left, and only runs past them
 * when its capacity is bigger (OversaturationHudLayers / HudHeartLayout). Only call into this class when Overeating
 * Plus is loaded.
 */
public final class OvereatingCompat {
   private OvereatingCompat() {
   }

   public static void register() {
      NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, RenderGuiLayerEvent.Pre.class, OvereatingCompat::onRenderGuiLayer);
   }

   public static boolean enabled() {
      return FourWayHealthBarOverlay.isActive() && ZeldaRenderConfigConfiguration.OVEREATING_FAT_HEARTS.get();
   }

   /** Fat armor in points (quarter hearts), rounded up so a sliver is still visible. */
   public static int fatArmor(Player player) {
      return Math.max(0, (int)Math.ceil(OversaturationAttachments.get(player).getFatArmor()));
   }

   /** Fat armor capacity in points; this many quarters get a fat slot. */
   public static int maxFatArmor(Player player) {
      OversaturationData data = OversaturationAttachments.get(player);
      int stack = OversaturationLogic.getLevel(data.getPoints());
      return Math.max(0, (int)Math.ceil(OversaturationLogic.getMaxFatArmorHp(stack)));
   }

   /**
    * Overeating pushes the vanilla armor and air layers up to clear room for fat hearts it measures in vanilla's 2 point
    * hearts. The Zelda bar already reserves that room through Gui.leftHeight, so undo the push. Runs after Overeating's
    * own listener, inside the pose it pushed (and pops again in its Post listener).
    */
   private static void onRenderGuiLayer(RenderGuiLayerEvent.Pre event) {
      if (!enabled() || !(VanillaGuiLayers.ARMOR_LEVEL.equals(event.getName()) || VanillaGuiLayers.AIR_LEVEL.equals(event.getName()))) {
         return;
      }

      LocalPlayer player = Minecraft.getInstance().player;
      if (player != null) {
         int offset = OversaturationHudLayers.computeVanillaHudOffset(player);
         if (offset > 0) {
            event.getGuiGraphics().pose().translate(0.0F, offset, 0.0F);
         }
      }
   }
}
