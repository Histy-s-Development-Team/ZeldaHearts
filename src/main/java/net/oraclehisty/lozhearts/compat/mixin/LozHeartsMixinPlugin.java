package net.oraclehisty.lozhearts.compat.mixin;

import java.util.List;
import java.util.Set;
import net.neoforged.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * Gates the compat mixins on the mods they need, so none of them is applied (or classloads its target) otherwise.
 * Mixins in {@code compat.mixin.foodapi} need Food API, and the ones named {@code Pufferfish*} also need Pufferfish's
 * Attributes. With both installed, this also settles the hunger tick clash between them (see {@link HungerMixinPriority}).
 */
public class LozHeartsMixinPlugin implements IMixinConfigPlugin {
   static final String FOOD_API = "food_api";
   static final String PUFFERFISH = "puffish_attributes";
   private static final String FOOD_API_PACKAGE = "net.oraclehisty.lozhearts.compat.mixin.foodapi.";

   static boolean isLoaded(String modId) {
      LoadingModList mods = LoadingModList.get();
      return mods != null && mods.getModFileById(modId) != null;
   }

   @Override
   public void onLoad(String mixinPackage) {
   }

   @Override
   public String getRefMapperConfig() {
      return null;
   }

   @Override
   public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
      if (mixinClassName.startsWith(FOOD_API_PACKAGE)) {
         if (!isLoaded(FOOD_API)) {
            return false;
         }

         String simpleName = mixinClassName.substring(FOOD_API_PACKAGE.length());
         if (simpleName.startsWith("Pufferfish")) {
            return isLoaded(PUFFERFISH);
         }
      }

      return true;
   }

   /** Runs once every mixin config is prepared, before any game class is transformed. */
   @Override
   public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
      if (isLoaded(FOOD_API) && isLoaded(PUFFERFISH)) {
         HungerMixinPriority.letFoodApiOwnExhaustion();
      }
   }

   @Override
   public List<String> getMixins() {
      return null;
   }

   @Override
   public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
   }

   @Override
   public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
   }
}
