package net.oraclehisty.lozhearts.compat.mixin;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.mixin.extensibility.IMixinConfig;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * Food API and Pufferfish's Attributes both use {@code @ModifyConstant} on the two {@code 4.0F} exhaustion constants in
 * {@code FoodData.tick}. Mixin lets only the highest-priority mixin have a constant (Pufferfish's is 1100, Food API's
 * the default 1000) and skips the rest. Pufferfish asks for {@code require = 0}, but Food API's config sets
 * {@code defaultRequire: 1}, so the skip is a "Critical injection failure" the first time a player is created:
 * <pre>Constant modifier method food_api$exhaustionCheck(F)F in food_api.mixins.json:FoodDataMixin ... (0/1) succeeded</pre>
 * Food API is the hunger system this mod hooks through, so Pufferfish's FoodData mixin is put one priority below Food
 * API's. Its constant modifiers then step aside quietly (as their {@code require = 0} allows), its natural regeneration
 * wrapper (no clash) still applies, and its Stamina is folded into Food API's threshold by
 * {@code compat.mixin.foodapi.PufferfishStaminaThresholdMixin}.
 *
 * <p>Mixin has no public way to change another config's priority. The {@code org.spongepowered.asm.mixin.transformer}
 * package isn't open to mods, so the priority field is written through {@code sun.misc.Unsafe}. If Mixin's internals
 * ever change, this logs a warning and leaves everything as it was.
 */
public final class HungerMixinPriority {
   private static final Logger LOGGER = LogManager.getLogger("loz_hearts/compat");
   private static final String CONFIG_CLASS = "org.spongepowered.asm.mixin.transformer.Config";
   private static final String FOOD_API_CONFIG = "food_api.mixins.json";
   private static final String FOOD_API_MIXIN = "net.axosotle.food_api.mixin.FoodDataMixin";
   private static final String PUFFERFISH_CONFIG = "puffish_attributes.mixins.json";
   private static final String PUFFERFISH_MIXIN = "net.puffish.attributesmod.mixin.HungerManagerMixin";
   private static boolean done;

   private HungerMixinPriority() {
   }

   static synchronized void letFoodApiOwnExhaustion() {
      if (done) {
         return;
      }

      try {
         sun.misc.Unsafe unsafe = unsafe();
         IMixinInfo foodApi = find(unsafe, FOOD_API_CONFIG, FOOD_API_MIXIN);
         IMixinInfo pufferfish = find(unsafe, PUFFERFISH_CONFIG, PUFFERFISH_MIXIN);
         if (foodApi == null || pufferfish == null) {
            LOGGER.warn(
               "Food API / Pufferfish's Attributes hunger compat: mixin {} not found, leaving mixin priorities alone",
               foodApi == null ? FOOD_API_MIXIN : PUFFERFISH_MIXIN
            );
            return;
         }

         done = true;
         int target = foodApi.getPriority() - 1;
         int old = pufferfish.getPriority();
         if (old <= target) {
            return;
         }

         unsafe.putInt(pufferfish, unsafe.objectFieldOffset(field(pufferfish.getClass(), "priority")), target);
         if (pufferfish.getPriority() != target) {
            LOGGER.warn("Food API / Pufferfish's Attributes hunger compat: could not change {}'s priority", PUFFERFISH_MIXIN);
            return;
         }

         LOGGER.info(
            "Food API / Pufferfish's Attributes hunger compat: {} priority {} -> {}, so Food API keeps the FoodData exhaustion constants",
            PUFFERFISH_MIXIN,
            old,
            target
         );
      } catch (Throwable e) {
         LOGGER.warn("Food API / Pufferfish's Attributes hunger compat failed, the two mods may still clash", e);
      }
   }

   private static IMixinInfo find(sun.misc.Unsafe unsafe, String configName, String mixinClass) throws ReflectiveOperationException {
      // Mixins.getConfigs() only holds configs not yet picked up, so read every config from Config.allConfigs
      Field allConfigsField = field(Class.forName(CONFIG_CLASS), "allConfigs");
      Object allConfigs = unsafe.getObject(unsafe.staticFieldBase(allConfigsField), unsafe.staticFieldOffset(allConfigsField));
      if (!(allConfigs instanceof Map<?, ?> configs)) {
         return null;
      }

      for (Object config : List.copyOf(configs.values())) {
         Object mixinConfig = unsafe.getObject(config, unsafe.objectFieldOffset(field(config.getClass(), "config")));
         if (!(mixinConfig instanceof IMixinConfig named) || !configName.equals(named.getName())) {
            continue;
         }

         Object mixins = unsafe.getObject(mixinConfig, unsafe.objectFieldOffset(field(mixinConfig.getClass(), "mixins")));
         if (mixins instanceof List<?> list) {
            for (Object mixin : list) {
               if (mixin instanceof IMixinInfo info && mixinClass.equals(info.getClassName())) {
                  return info;
               }
            }
         }
      }

      return null;
   }

   private static Field field(Class<?> type, String name) throws NoSuchFieldException {
      for (Class<?> c = type; c != null; c = c.getSuperclass()) {
         try {
            return c.getDeclaredField(name);
         } catch (NoSuchFieldException ignored) {
         }
      }

      throw new NoSuchFieldException(type.getName() + "." + name);
   }

   private static sun.misc.Unsafe unsafe() throws ReflectiveOperationException {
      Field theUnsafe = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
      theUnsafe.setAccessible(true);
      return (sun.misc.Unsafe)theUnsafe.get(null);
   }
}
