package net.oraclehisty.lozhearts.compat;

import net.oraclehisty.lozhearts.client.screens.FourWayHealthBarOverlay;
import net.oraclehisty.lozhearts.client.screens.FourWayHealthBarOverlay.FatHearts;
import net.oraclehisty.lozhearts.client.screens.FourWayHealthBarOverlay.HeartSet;
import net.oraclehisty.lozhearts.configuration.ZeldaRenderConfigConfiguration;

/**
 * The Undergarden's Virulence effect swaps the vanilla heart type to its own enum constant, UNDERGARDEN_VIRULENT,
 * through NeoForge's PlayerHeartTypeEvent. The Zelda bar fires that event too, so all this needs is textures for it.
 * Only call into this class when The Undergarden is loaded.
 */
public final class UndergardenCompat {
   public static final HeartSet VIRULENT = HeartSet.of("virulentfullheart", "virulentthreequarterheart", "virulenthalfheart", "virulentquarterheart");
   public static final HeartSet HARDCORE_VIRULENT = HeartSet.of(
      "hardcorevirulentfullheart", "hardcorevirulentthreequarterheart", "hardcorevirulenthalfheart", "hardcorevirulentquarterheart"
   );

   private UndergardenCompat() {
   }

   public static void register() {
      FourWayHealthBarOverlay.registerHeartType(
         "UNDERGARDEN_VIRULENT",
         ZeldaRenderConfigConfiguration.UNDERGARDEN_VIRULENT_HEARTS::get,
         VIRULENT,
         HARDCORE_VIRULENT,
         FatHearts.of("virulent"),
         FatHearts.of("hardcorevirulent")
      );
   }
}
