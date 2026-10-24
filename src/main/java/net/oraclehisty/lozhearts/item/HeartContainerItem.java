package net.oraclehisty.lozhearts.item;

import net.oraclehisty.lozhearts.procedures.HeartContainerUsedProcedure;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties.Builder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;

public class HeartContainerItem extends Item {
   public HeartContainerItem() {
      super(new Properties().rarity(Rarity.EPIC).food(new Builder().nutrition(20).saturationModifier(20.0F).alwaysEdible().build()));
   }

   public int getUseDuration(ItemStack itemstack, LivingEntity livingEntity) {
      return 1;
   }

   public ItemStack finishUsingItem(ItemStack itemstack, Level world, LivingEntity entity) {
      ItemStack retval = super.finishUsingItem(itemstack, world, entity);
      double x = entity.getX();
      double y = entity.getY();
      double z = entity.getZ();
      HeartContainerUsedProcedure.execute(world, entity);
      return retval;
   }
}
