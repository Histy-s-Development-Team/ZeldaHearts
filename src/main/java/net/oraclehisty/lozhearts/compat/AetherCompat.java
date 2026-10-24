package net.oraclehisty.lozhearts.compat;

import com.aetherteam.aether.AetherConfig;
import com.aetherteam.aether.attachment.AetherDataAttachments;
import com.aetherteam.aether.attachment.AetherPlayerAttachment;
import net.minecraft.world.entity.player.Player;

/**
 * Reads what The Aether uses for its silver Life Shard hearts (AetherOverlays#renderSilverLifeShardHearts on
 * 1.21.1-develop): its enable_silver_hearts client option, at least one Life Shard used, and the Life Shard health
 * modifier. The Zelda bar shows that much health as a silver aura over the first hearts.
 * Only call into this class when The Aether is loaded.
 */
public final class AetherCompat {
   private AetherCompat() {
   }

   /** Max health added by Life Shards, in points (quarter hearts); 0 when there are none or silver hearts are off. */
   public static int lifeShardHealth(Player player) {
      if (!AetherConfig.CLIENT.enable_silver_hearts.get()) {
         return 0;
      }

      AetherPlayerAttachment aetherPlayer = player.getData(AetherDataAttachments.AETHER_PLAYER);
      if (aetherPlayer.getLifeShardCount() <= 0) {
         return 0;
      }

      return Math.max(0, (int)Math.ceil(aetherPlayer.getLifeShardHealthAttributeModifier().amount()));
   }
}
