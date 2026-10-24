package net.oraclehisty.lozhearts.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Item.Properties;

public class HeartPieceItem extends Item {
   public HeartPieceItem() {
      super(new Properties().rarity(Rarity.RARE));
   }
}
