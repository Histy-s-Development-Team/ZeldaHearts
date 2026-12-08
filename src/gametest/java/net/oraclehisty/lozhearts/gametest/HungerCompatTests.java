package net.oraclehisty.lozhearts.gametest;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.oraclehisty.lozhearts.LozHeartsMod;
import net.oraclehisty.lozhearts.init.LozHeartsModItems;
import net.oraclehisty.lozhearts.network.LozHeartsModVariables;

/**
 * Hunger with Food API, Pufferfish's Attributes and Apothic Attributes, in any mix. Run with
 * ./gradlew runGameTestServer -PnoCompatMods -PhungerMods (all three) or -PhungerMods=foodapi,pufferfish etc.
 * Without them the tests check vanilla behaviour. Attributes are looked up by id so nothing here needs those mods.
 */
@GameTestHolder(LozHeartsMod.MODID)
@PrefixGameTestTemplate(false)
public class HungerCompatTests {
   private static final String EMPTY = "empty5";
   private static final String HUNGER_RATE = "food_api:hunger_rate";
   private static final String MAX_HUNGER = "food_api:max_hunger";
   private static final String STAMINA = "puffish_attributes:stamina";

   /**
    * The threshold is stamina / hunger rate: Food API's 4 / rate with Pufferfish's stamina in place of the 4.
    * Hunger rate 2 and stamina 8 make 4, the vanilla value, so this also holds with either mod (or both) missing.
    * Creating the player is what used to crash with Food API and Pufferfish together.
    */
   @GameTest(template = EMPTY, batch = "hunger")
   public static void exhaustionThresholdCombinesBothMods(GameTestHelper helper) {
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      setBase(player, HUNGER_RATE, 2.0);
      setBase(player, STAMINA, 8.0);
      assertTick(helper, player, 3.9F, 3.9F);
      assertTick(helper, player, 5.0F, 1.0F);
      helper.succeed();
   }

   /** Food API's hunger rate alone: rate 2 halves the threshold to 2. */
   @GameTest(template = EMPTY, batch = "hunger")
   public static void foodApiHungerRateApplies(GameTestHelper helper) {
      if (!ModList.get().isLoaded("food_api")) {
         helper.succeed();
         return;
      }

      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      setBase(player, HUNGER_RATE, 2.0);
      assertTick(helper, player, 1.5F, 1.5F);
      assertTick(helper, player, 3.0F, 1.0F);
      helper.succeed();
   }

   /** Pufferfish's stamina alone (default hunger rate): stamina 8 doubles the threshold to 8. */
   @GameTest(template = EMPTY, batch = "hunger")
   public static void pufferfishStaminaApplies(GameTestHelper helper) {
      if (!ModList.get().isLoaded("puffish_attributes")) {
         helper.succeed();
         return;
      }

      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      setBase(player, STAMINA, 8.0);
      assertTick(helper, player, 5.0F, 5.0F);
      assertTick(helper, player, 9.0F, 1.0F);
      helper.succeed();
   }

   /** A hunger rate of 0 still turns drain off whatever the stamina. */
   @GameTest(template = EMPTY, batch = "hunger")
   public static void zeroHungerRateStopsDrain(GameTestHelper helper) {
      if (!ModList.get().isLoaded("food_api")) {
         helper.succeed();
         return;
      }

      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      setBase(player, HUNGER_RATE, 0.0);
      setBase(player, STAMINA, 1.0);
      assertTick(helper, player, 9.0F, 9.0F);
      helper.succeed();
   }

   /** A Heart Container (20 food) fills Food API's bigger bar, and still counts as a used Heart Container. */
   @GameTest(template = EMPTY, batch = "hunger")
   public static void heartContainerFillsFoodApiBar(GameTestHelper helper) {
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      boolean foodApi = setBase(player, MAX_HUNGER, 40.0);
      FoodData food = player.getFoodData();
      food.setFoodLevel(10);
      double hearts = player.getData(LozHeartsModVariables.PLAYER_VARIABLES).Player_Max_Health;
      ItemStack stack = new ItemStack(LozHeartsModItems.HEART_CONTAINER.get());
      stack.finishUsingItem(helper.getLevel(), player);
      int expected = foodApi ? 30 : 20;
      helper.assertTrue(food.getFoodLevel() == expected, "food level: expected " + expected + ", got " + food.getFoodLevel());
      double after = player.getData(LozHeartsModVariables.PLAYER_VARIABLES).Player_Max_Health;
      helper.assertTrue(after == hearts + 1.0, "heart containers used: expected " + (hearts + 1.0) + ", got " + after);
      helper.succeed();
   }

   private static void assertTick(GameTestHelper helper, Player player, float start, float expected) {
      FoodData food = player.getFoodData();
      food.setFoodLevel(20);
      food.setSaturation(5.0F);
      food.setExhaustion(start);
      food.tick(player);
      float actual = food.getExhaustionLevel();
      helper.assertTrue(Math.abs(actual - expected) < 1.0E-4F, "exhaustion " + start + ": expected " + expected + " after a tick, got " + actual);
   }

   /** Sets an attribute's base value if that attribute exists. Returns whether it did. */
   private static boolean setBase(Player player, String id, double value) {
      Holder<Attribute> holder = BuiltInRegistries.ATTRIBUTE.getHolder(ResourceLocation.parse(id)).orElse(null);
      AttributeInstance instance = holder == null ? null : player.getAttribute(holder);
      if (instance == null) {
         return false;
      }

      instance.setBaseValue(value);
      return true;
   }
}
