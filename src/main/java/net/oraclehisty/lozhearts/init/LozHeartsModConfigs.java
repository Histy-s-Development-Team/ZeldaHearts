package net.oraclehisty.lozhearts.init;

import net.oraclehisty.lozhearts.configuration.ZeldaHeartsConfigConfiguration;
import net.oraclehisty.lozhearts.configuration.ZeldaRenderConfigConfiguration;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.fml.event.lifecycle.FMLConstructModEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

public class LozHeartsModConfigs {
   @EventBusSubscriber({Dist.CLIENT})
   public static class ClientRegistry {
      @SubscribeEvent
      public static void register(FMLConstructModEvent event) {
         event.enqueueWork(() -> {
            ModContainer container = (ModContainer)ModList.get().getModContainerById("loz_hearts").get();
            container.registerConfig(Type.CLIENT, ZeldaRenderConfigConfiguration.SPEC, "Zelda Hearts Client.toml");
            container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
         });
      }
   }

   @EventBusSubscriber
   public static class CommonRegistry {
      @SubscribeEvent
      public static void register(FMLConstructModEvent event) {
         event.enqueueWork(() -> {
            ModContainer container = (ModContainer)ModList.get().getModContainerById("loz_hearts").get();
            container.registerConfig(Type.SERVER, ZeldaHeartsConfigConfiguration.SPEC, "Zelda Hearts Server.toml");
         });
      }
   }
}
