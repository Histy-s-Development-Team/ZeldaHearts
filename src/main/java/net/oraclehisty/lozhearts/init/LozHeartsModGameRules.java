package net.oraclehisty.lozhearts.init;

import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameRules.BooleanValue;
import net.minecraft.world.level.GameRules.Category;
import net.minecraft.world.level.GameRules.Key;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

@EventBusSubscriber
public class LozHeartsModGameRules {
   public static Key<BooleanValue> DO_HEART_CONTAINER;

   @SubscribeEvent
   public static void registerGameRules(FMLCommonSetupEvent event) {
      DO_HEART_CONTAINER = GameRules.register("doHeartContainer", Category.PLAYER, BooleanValue.create(true));
   }
}
