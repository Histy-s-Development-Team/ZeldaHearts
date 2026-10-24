package net.oraclehisty.lozhearts.procedures;

import javax.annotation.Nullable;
import net.oraclehisty.lozhearts.configuration.ZeldaHeartsConfigConfiguration;
import net.oraclehisty.lozhearts.network.LozHeartsModVariables;
import net.minecraft.world.level.LevelAccessor;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;

@EventBusSubscriber
public class ConfigSetProcedure {
   @SubscribeEvent
   public static void onPlayerLoggedIn(PlayerLoggedInEvent event) {
      execute(event, event.getEntity().level());
   }

   public static void execute(LevelAccessor world) {
      execute(null, world);
   }

   private static void execute(@Nullable Event event, LevelAccessor world) {
      LozHeartsModVariables.MapVariables.get(world).Start_Health = (Double)ZeldaHeartsConfigConfiguration.START_HEALTH.get();
      LozHeartsModVariables.MapVariables.get(world).Extra_Health = (Double)ZeldaHeartsConfigConfiguration.EXTRA_HEALTH.get();
      LozHeartsModVariables.MapVariables.get(world).markSyncDirty();
   }
}
