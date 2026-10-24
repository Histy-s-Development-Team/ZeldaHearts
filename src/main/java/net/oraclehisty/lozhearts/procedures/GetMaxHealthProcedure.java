package net.oraclehisty.lozhearts.procedures;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class GetMaxHealthProcedure {
   public static double execute(Entity entity) {
      if (entity == null) {
         return 0.0;
      } else {
         return entity instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1.0;
      }
   }
}
