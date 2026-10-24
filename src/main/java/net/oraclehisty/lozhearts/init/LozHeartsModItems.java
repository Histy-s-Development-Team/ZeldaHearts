package net.oraclehisty.lozhearts.init;

import net.oraclehisty.lozhearts.item.HeartContainerItem;
import net.oraclehisty.lozhearts.item.HeartPieceItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredRegister.Items;

public class LozHeartsModItems {
   public static final Items REGISTRY = DeferredRegister.createItems("loz_hearts");
   public static final DeferredItem<Item> HEART_CONTAINER = REGISTRY.register("heart_container", HeartContainerItem::new);
   public static final DeferredItem<Item> HEART_PIECE = REGISTRY.register("heart_piece", HeartPieceItem::new);
}
