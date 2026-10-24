package net.oraclehisty.lozhearts.init;

import net.oraclehisty.lozhearts.client.model.ModelFlatTexture;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterLayerDefinitions;

@EventBusSubscriber({Dist.CLIENT})
public class LozHeartsModModels {
   @SubscribeEvent
   public static void registerLayerDefinitions(RegisterLayerDefinitions event) {
      event.registerLayerDefinition(ModelFlatTexture.LAYER_LOCATION, ModelFlatTexture::createBodyLayer);
   }
}
