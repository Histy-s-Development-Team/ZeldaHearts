package net.oraclehisty.lozhearts.procedures;

import javax.annotation.Nullable;
import net.oraclehisty.lozhearts.init.LozHeartsModGameRules;
import net.oraclehisty.lozhearts.network.LozHeartsModVariables;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.LevelAccessor;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;

@EventBusSubscriber
public class PlayerJoinWorldFirstTimeSetHealthProcedure {
   @SubscribeEvent
   public static void onPlayerLoggedIn(PlayerLoggedInEvent event) {
      execute(event, event.getEntity().level(), event.getEntity());
   }

   public static void execute(LevelAccessor world, Entity entity) {
      execute(null, world, entity);
   }

   private static void execute(@Nullable Event event, LevelAccessor world, Entity entity) {
      if (entity != null) {
         if (world.getLevelData().getGameRules().getBoolean(LozHeartsModGameRules.DO_HEART_CONTAINER)) {
            if (entity instanceof LivingEntity _livingEntity1 && _livingEntity1.getAttributes().hasAttribute(Attributes.MAX_HEALTH)) {
               _livingEntity1.getAttribute(Attributes.MAX_HEALTH)
                  .setBaseValue(
                     LozHeartsModVariables.MapVariables.get(world).Start_Health
                        + ((LozHeartsModVariables.PlayerVariables)entity.getData(LozHeartsModVariables.PLAYER_VARIABLES)).Player_Max_Health
                           * LozHeartsModVariables.MapVariables.get(world).Extra_Health
                  );
            }

            if (world instanceof ServerLevel _level) {
               _level.getServer().getPlayerList().broadcastSystemMessage(Component.literal("error").withColor(13369395), false);
            }
         }
      }
   }
}
