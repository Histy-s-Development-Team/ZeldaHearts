package net.oraclehisty.lozhearts.compat;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * Registers optional integrations. Compat classes are only touched when their mod is loaded so they never classload
 * otherwise. The rest (Overflowing Bars, LSO, Aether, Eidolon, Farmer's Delight) are read from the HUD layers behind
 * the same kind of check and need no registration.
 */
@EventBusSubscriber({Dist.CLIENT})
public class CompatSetup {
   @SubscribeEvent
   public static void onClientSetup(FMLClientSetupEvent event) {
      ModList mods = ModList.get();
      if (mods.isLoaded("appleskin")) {
         AppleSkinCompat.register();
      }

      if (mods.isLoaded("undergarden")) {
         UndergardenCompat.register();
      }

      if (mods.isLoaded("overatingplus")) {
         OvereatingCompat.register();
      }

      if (mods.isLoaded("toughasnails")) {
         ToughAsNailsCompat.register();
      }
   }
}
