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
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

@EventBusSubscriber
public class BossDropAddLootProcedure {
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
            if (isBoss(entity)
               && 1 == Mth.nextInt(RandomSource.create(), 1, (int)((Double)ZeldaHeartsConfigConfiguration.BOSS_DROP_CHANCE.get()).doubleValue())
               && world instanceof ServerLevel _level) {
               ItemEntity entityToSpawn = new ItemEntity(_level, x, y, z, new ItemStack((ItemLike)LozHeartsModItems.HEART_CONTAINER.get()));
               entityToSpawn.setPickUpDelay(10);
               _level.addFreshEntity(entityToSpawn);
            }
         }
      }
   }

   /**
    * Bosses are found automatically through the shared c:bosses entity tag: NeoForge puts the Ender Dragon and the
    * Wither in it, and mods add their own bosses (e.g. The Aether and The Undergarden do). The boss__can__drop list adds
    * any boss a mod didn't tag. Checked once, so a boss on both drops a single Heart Container.
    */
   public static boolean isBoss(Entity entity) {
      if (ZeldaHeartsConfigConfiguration.BOSS_TAG_DROPS.get() && entity.getType().is(Tags.EntityTypes.BOSSES)) {
         return true;
      }

      String id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();
      for (String listed : ZeldaHeartsConfigConfiguration.BOSS_CAN_DROP.get()) {
         if (id.equalsIgnoreCase(listed.trim())) {
            return true;
         }
      }

      return false;
   }
}
