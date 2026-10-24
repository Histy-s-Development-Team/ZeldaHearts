package net.oraclehisty.lozhearts.gametest;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.oraclehisty.lozhearts.LozHeartsMod;
import net.oraclehisty.lozhearts.configuration.ZeldaHeartsConfigConfiguration;
import net.oraclehisty.lozhearts.init.LozHeartsModItems;
import net.oraclehisty.lozhearts.procedures.BossDropAddLootProcedure;

/**
 * Heart Container / Heart Piece drops. Run with ./gradlew runGameTestServer -PnoCompatMods.
 * Deaths fire LivingDeathEvent synchronously, so drops are checked right after the kill.
 */
@GameTestHolder(LozHeartsMod.MODID)
@PrefixGameTestTemplate(false)
public class HeartContainerDropTests {
   // NeoForge adds the mod id namespace: loz_hearts:empty5 (src/gametest/resources/data/loz_hearts/structure)
   private static final String EMPTY = "empty5";
   private static final BlockPos MIDDLE = new BlockPos(2, 2, 2);

   @GameTest(template = EMPTY)
   public static void witherDropsOneHeartContainer(GameTestHelper helper) {
      LivingEntity wither = helper.spawn(EntityType.WITHER, MIDDLE);
      wither.hurt(helper.getLevel().damageSources().genericKill(), Float.MAX_VALUE);
      assertDrops(helper, LozHeartsModItems.HEART_CONTAINER.get(), 1);
      helper.succeed();
   }

   /** The dragon's killing blow (explosions always hurt it) fires the death event before its dying animation. */
   @GameTest(template = EMPTY)
   public static void enderDragonDropsOneHeartContainer(GameTestHelper helper) {
      LivingEntity dragon = helper.spawn(EntityType.ENDER_DRAGON, MIDDLE);
      dragon.hurt(helper.getLevel().damageSources().explosion(null, null), Float.MAX_VALUE);
      assertDrops(helper, LozHeartsModItems.HEART_CONTAINER.get(), 1);
      helper.succeed();
   }

   @GameTest(template = EMPTY)
   public static void pigDropsNoHeartContainer(GameTestHelper helper) {
      LivingEntity pig = helper.spawn(EntityType.PIG, MIDDLE);
      pig.hurt(helper.getLevel().damageSources().genericKill(), Float.MAX_VALUE);
      assertDrops(helper, LozHeartsModItems.HEART_CONTAINER.get(), 0);
      helper.succeed();
   }

   /** With an empty boss list, the Ender Dragon and the Wither are still found through the c:bosses tag. */
   @GameTest(template = EMPTY, batch = "config")
   public static void bossesFoundByTagAlone(GameTestHelper helper) {
      withBossConfig(true, List.of(), () -> {
         assertBoss(helper, EntityType.WITHER, true);
         assertBoss(helper, EntityType.ENDER_DRAGON, true);
         assertBoss(helper, EntityType.PIG, false);
      });
      helper.succeed();
   }

   /** With the tag switched off, only the list counts, matched ignoring case and stray spaces. */
   @GameTest(template = EMPTY, batch = "config")
   public static void bossListMatchesIgnoringCase(GameTestHelper helper) {
      withBossConfig(false, List.of(" Minecraft:Wither "), () -> {
         assertBoss(helper, EntityType.WITHER, true);
         assertBoss(helper, EntityType.ENDER_DRAGON, false);
      });
      withBossConfig(false, List.of(), () -> assertBoss(helper, EntityType.WITHER, false));
      helper.succeed();
   }

   /** Mob list entries match ignoring case too, e.g. "Minecraft:Zombie" from an old or hand-edited config. */
   @GameTest(template = EMPTY, batch = "config")
   public static void listedMobDropsHeartPieceIgnoringCase(GameTestHelper helper) {
      List<? extends String> mobs = ZeldaHeartsConfigConfiguration.MOB_CAN_DROP.get();
      double chance = ZeldaHeartsConfigConfiguration.MOB_DROP_CHANCE.get();
      try {
         ZeldaHeartsConfigConfiguration.MOB_CAN_DROP.set(List.of("Minecraft:Zombie "));
         ZeldaHeartsConfigConfiguration.MOB_DROP_CHANCE.set(1.0);
         LivingEntity zombie = helper.spawn(EntityType.ZOMBIE, MIDDLE);
         zombie.hurt(helper.getLevel().damageSources().genericKill(), Float.MAX_VALUE);
         assertDrops(helper, LozHeartsModItems.HEART_PIECE.get(), 1);
      } finally {
         ZeldaHeartsConfigConfiguration.MOB_CAN_DROP.set(mobs);
         ZeldaHeartsConfigConfiguration.MOB_DROP_CHANCE.set(chance);
      }

      helper.succeed();
   }

   private static void withBossConfig(boolean tag, List<String> list, Runnable check) {
      boolean oldTag = ZeldaHeartsConfigConfiguration.BOSS_TAG_DROPS.get();
      List<? extends String> oldList = ZeldaHeartsConfigConfiguration.BOSS_CAN_DROP.get();
      try {
         ZeldaHeartsConfigConfiguration.BOSS_TAG_DROPS.set(tag);
         ZeldaHeartsConfigConfiguration.BOSS_CAN_DROP.set(list);
         check.run();
      } finally {
         ZeldaHeartsConfigConfiguration.BOSS_TAG_DROPS.set(oldTag);
         ZeldaHeartsConfigConfiguration.BOSS_CAN_DROP.set(oldList);
      }
   }

   private static void assertBoss(GameTestHelper helper, EntityType<?> type, boolean expected) {
      Entity entity = type.create(helper.getLevel());
      helper.assertTrue(entity != null, "could not create " + type);
      boolean boss = BossDropAddLootProcedure.isBoss(entity);
      entity.discard();
      helper.assertTrue(boss == expected, type.toShortString() + " isBoss: expected " + expected + ", got " + boss);
   }

   private static void assertDrops(GameTestHelper helper, Item item, int expected) {
      AABB area = new AABB(helper.absolutePos(MIDDLE)).inflate(8.0);
      int count = helper.getLevel()
         .getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, area, e -> e.getItem().is(item))
         .stream()
         .mapToInt(e -> e.getItem().getCount())
         .sum();
      helper.assertTrue(count == expected, "expected " + expected + " " + item + ", found " + count);
   }
}
