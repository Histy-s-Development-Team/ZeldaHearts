package net.oraclehisty.lozhearts.procedures;

import javax.annotation.Nullable;
import net.oraclehisty.lozhearts.configuration.ZeldaHeartsConfigConfiguration;
import net.oraclehisty.lozhearts.init.LozHeartsModGameRules;
import net.oraclehisty.lozhearts.init.LozHeartsModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.LevelAccessor;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

@EventBusSubscriber
public class MobDropAddLootProcedure {
   @SubscribeEvent
   public static void onEntityDeath(LivingDeathEvent event) {
      if (event.getEntity() != null) {
         execute(event, event.getEntity().level(), event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ(), event.getEntity());
      }
   }

   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      execute(null, world, x, y, z, entity);
   }

   private static void execute(@Nullable Event event, LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         if (world.getLevelData().getGameRules().getBoolean(LozHeartsModGameRules.DO_HEART_CONTAINER)) {
            for (String stringiterator : ZeldaHeartsConfigConfiguration.MOB_CAN_DROP.get()) {
               if (BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString().equalsIgnoreCase(stringiterator.trim())
                  && 1 == Mth.nextInt(RandomSource.create(), 1, (int)((Double)ZeldaHeartsConfigConfiguration.MOB_DROP_CHANCE.get()).doubleValue())
                  && world instanceof ServerLevel _level) {
                  ItemEntity entityToSpawn = new ItemEntity(_level, x, y, z, new ItemStack((ItemLike)LozHeartsModItems.HEART_PIECE.get()));
                  entityToSpawn.setPickUpDelay(10);
                  _level.addFreshEntity(entityToSpawn);
               }
            }
         }
      }
   }
}
