package net.oraclehisty.lozhearts.procedures;

import net.oraclehisty.lozhearts.init.LozHeartsModGameRules;
import net.oraclehisty.lozhearts.network.LozHeartsModVariables;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.LevelAccessor;

public class HeartContainerUsedProcedure {
   public static void execute(LevelAccessor world, Entity entity) {
      if (entity != null) {
         if (world.getLevelData().getGameRules().getBoolean(LozHeartsModGameRules.DO_HEART_CONTAINER)) {
            LozHeartsModVariables.PlayerVariables _vars = (LozHeartsModVariables.PlayerVariables)entity.getData(LozHeartsModVariables.PLAYER_VARIABLES);
            _vars.Player_Max_Health = ((LozHeartsModVariables.PlayerVariables)entity.getData(LozHeartsModVariables.PLAYER_VARIABLES)).Player_Max_Health + 1.0;
            _vars.markSyncDirty();
            if (entity instanceof LivingEntity _livingEntity1 && _livingEntity1.getAttributes().hasAttribute(Attributes.MAX_HEALTH)) {
               _livingEntity1.getAttribute(Attributes.MAX_HEALTH)
                  .setBaseValue(
                     LozHeartsModVariables.MapVariables.get(world).Start_Health
                        + ((LozHeartsModVariables.PlayerVariables)entity.getData(LozHeartsModVariables.PLAYER_VARIABLES)).Player_Max_Health
                           * LozHeartsModVariables.MapVariables.get(world).Extra_Health
                  );
            }

            if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide()) {
               _entity.addEffect(
                  new MobEffectInstance(
                     MobEffects.REGENERATION,
                     60,
                     (int)((LozHeartsModVariables.PlayerVariables)entity.getData(LozHeartsModVariables.PLAYER_VARIABLES)).Player_Max_Health,
                     false,
                     false
                  )
               );
            }

            if (world instanceof ServerLevel _level) {
               _level.getServer().getPlayerList().broadcastSystemMessage(Component.literal("error").withColor(13369395), false);
            }
         }
      }
   }
}
