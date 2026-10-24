package net.oraclehisty.lozhearts.network;

import java.util.function.Supplier;
import net.oraclehisty.lozhearts.LozHeartsMod;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.util.INBTSerializable;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.Clone;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerRespawnEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent.Post;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries.Keys;

@EventBusSubscriber
public class LozHeartsModVariables {
   public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(Keys.ATTACHMENT_TYPES, "loz_hearts");
   public static final Supplier<AttachmentType<LozHeartsModVariables.PlayerVariables>> PLAYER_VARIABLES = ATTACHMENT_TYPES.register(
      "player_variables", () -> AttachmentType.serializable(LozHeartsModVariables.PlayerVariables::new).build()
   );

   @SubscribeEvent
   public static void init(FMLCommonSetupEvent event) {
      LozHeartsMod.addNetworkMessage(
         LozHeartsModVariables.SavedDataSyncMessage.TYPE,
         LozHeartsModVariables.SavedDataSyncMessage.STREAM_CODEC,
         LozHeartsModVariables.SavedDataSyncMessage::handleData
      );
      LozHeartsMod.addNetworkMessage(
         LozHeartsModVariables.PlayerVariablesSyncMessage.TYPE,
         LozHeartsModVariables.PlayerVariablesSyncMessage.STREAM_CODEC,
         LozHeartsModVariables.PlayerVariablesSyncMessage::handleData
      );
   }

   @SubscribeEvent
   public static void onPlayerLoggedInSyncPlayerVariables(PlayerLoggedInEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         PacketDistributor.sendToPlayer(
            player,
            new LozHeartsModVariables.PlayerVariablesSyncMessage((LozHeartsModVariables.PlayerVariables)player.getData(PLAYER_VARIABLES)),
            new CustomPacketPayload[0]
         );
      }
   }

   @SubscribeEvent
   public static void onPlayerRespawnedSyncPlayerVariables(PlayerRespawnEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         PacketDistributor.sendToPlayer(
            player,
            new LozHeartsModVariables.PlayerVariablesSyncMessage((LozHeartsModVariables.PlayerVariables)player.getData(PLAYER_VARIABLES)),
            new CustomPacketPayload[0]
         );
      }
   }

   @SubscribeEvent
   public static void onPlayerChangedDimensionSyncPlayerVariables(PlayerChangedDimensionEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         PacketDistributor.sendToPlayer(
            player,
            new LozHeartsModVariables.PlayerVariablesSyncMessage((LozHeartsModVariables.PlayerVariables)player.getData(PLAYER_VARIABLES)),
            new CustomPacketPayload[0]
         );
      }
   }

   @SubscribeEvent
   public static void onPlayerTickUpdateSyncPlayerVariables(Post event) {
      if (event.getEntity() instanceof ServerPlayer player && ((LozHeartsModVariables.PlayerVariables)player.getData(PLAYER_VARIABLES))._syncDirty) {
         PacketDistributor.sendToPlayer(
            player,
            new LozHeartsModVariables.PlayerVariablesSyncMessage((LozHeartsModVariables.PlayerVariables)player.getData(PLAYER_VARIABLES)),
            new CustomPacketPayload[0]
         );
         ((LozHeartsModVariables.PlayerVariables)player.getData(PLAYER_VARIABLES))._syncDirty = false;
      }
   }

   @SubscribeEvent
   public static void clonePlayer(Clone event) {
      LozHeartsModVariables.PlayerVariables original = (LozHeartsModVariables.PlayerVariables)event.getOriginal().getData(PLAYER_VARIABLES);
      LozHeartsModVariables.PlayerVariables clone = new LozHeartsModVariables.PlayerVariables();
      clone.Player_Max_Health = original.Player_Max_Health;
      if (!event.isWasDeath()) {
      }

      event.getEntity().setData(PLAYER_VARIABLES, clone);
   }

   @SubscribeEvent
   public static void onPlayerLoggedIn(PlayerLoggedInEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         SavedData mapdata = LozHeartsModVariables.MapVariables.get(player.level());
         SavedData worlddata = LozHeartsModVariables.WorldVariables.get(player.level());
         if (mapdata != null) {
            PacketDistributor.sendToPlayer(player, new LozHeartsModVariables.SavedDataSyncMessage(0, mapdata), new CustomPacketPayload[0]);
         }

         if (worlddata != null) {
            PacketDistributor.sendToPlayer(player, new LozHeartsModVariables.SavedDataSyncMessage(1, worlddata), new CustomPacketPayload[0]);
         }
      }
   }

   @SubscribeEvent
   public static void onPlayerChangedDimension(PlayerChangedDimensionEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         SavedData worlddata = LozHeartsModVariables.WorldVariables.get(player.level());
         if (worlddata != null) {
            PacketDistributor.sendToPlayer(player, new LozHeartsModVariables.SavedDataSyncMessage(1, worlddata), new CustomPacketPayload[0]);
         }
      }
   }

   @SubscribeEvent
   public static void onWorldTick(net.neoforged.neoforge.event.tick.LevelTickEvent.Post event) {
      if (event.getLevel() instanceof ServerLevel level) {
         LozHeartsModVariables.WorldVariables worldVariables = LozHeartsModVariables.WorldVariables.get(level);
         if (worldVariables._syncDirty) {
            PacketDistributor.sendToPlayersInDimension(level, new LozHeartsModVariables.SavedDataSyncMessage(1, worldVariables), new CustomPacketPayload[0]);
            worldVariables._syncDirty = false;
         }

         LozHeartsModVariables.MapVariables mapVariables = LozHeartsModVariables.MapVariables.get(level);
         if (mapVariables._syncDirty) {
            PacketDistributor.sendToAllPlayers(new LozHeartsModVariables.SavedDataSyncMessage(0, mapVariables), new CustomPacketPayload[0]);
            mapVariables._syncDirty = false;
         }
      }
   }

   public static class MapVariables extends SavedData {
      public static final String DATA_NAME = "loz_hearts_mapvars";
      boolean _syncDirty = false;
      public double Start_Health = 12.0;
      public double Extra_Health = 4.0;
      static LozHeartsModVariables.MapVariables clientSide = new LozHeartsModVariables.MapVariables();

      public static LozHeartsModVariables.MapVariables load(CompoundTag tag, Provider lookupProvider) {
         LozHeartsModVariables.MapVariables data = new LozHeartsModVariables.MapVariables();
         data.read(tag, lookupProvider);
         return data;
      }

      public void read(CompoundTag nbt, Provider lookupProvider) {
         this.Start_Health = nbt.getDouble("Start_Health");
         this.Extra_Health = nbt.getDouble("Extra_Health");
      }

      public CompoundTag save(CompoundTag nbt, Provider lookupProvider) {
         nbt.putDouble("Start_Health", this.Start_Health);
         nbt.putDouble("Extra_Health", this.Extra_Health);
         return nbt;
      }

      public void markSyncDirty() {
         this.setDirty();
         this._syncDirty = true;
      }

      public static LozHeartsModVariables.MapVariables get(LevelAccessor world) {
         return world instanceof ServerLevelAccessor serverLevelAcc
            ? (LozHeartsModVariables.MapVariables)serverLevelAcc.getLevel()
               .getServer()
               .getLevel(Level.OVERWORLD)
               .getDataStorage()
               .computeIfAbsent(new Factory<>(LozHeartsModVariables.MapVariables::new, LozHeartsModVariables.MapVariables::load), "loz_hearts_mapvars")
            : clientSide;
      }
   }

   public static class PlayerVariables implements INBTSerializable<CompoundTag> {
      boolean _syncDirty = false;
      public double Player_Max_Health = 0.0;

      public CompoundTag serializeNBT(Provider lookupProvider) {
         CompoundTag nbt = new CompoundTag();
         nbt.putDouble("Player_Max_Health", this.Player_Max_Health);
         return nbt;
      }

      public void deserializeNBT(Provider lookupProvider, CompoundTag nbt) {
         this.Player_Max_Health = nbt.getDouble("Player_Max_Health");
      }

      public void markSyncDirty() {
         this._syncDirty = true;
      }
   }

   public record PlayerVariablesSyncMessage(LozHeartsModVariables.PlayerVariables data) implements CustomPacketPayload {
      public static final Type<LozHeartsModVariables.PlayerVariablesSyncMessage> TYPE = new Type(
         ResourceLocation.fromNamespaceAndPath("loz_hearts", "player_variables_sync")
      );
      public static final StreamCodec<RegistryFriendlyByteBuf, LozHeartsModVariables.PlayerVariablesSyncMessage> STREAM_CODEC = StreamCodec.of(
         (buffer, message) -> buffer.writeNbt(message.data().serializeNBT(buffer.registryAccess())),
         buffer -> {
            LozHeartsModVariables.PlayerVariablesSyncMessage message = new LozHeartsModVariables.PlayerVariablesSyncMessage(
               new LozHeartsModVariables.PlayerVariables()
            );
            message.data.deserializeNBT(buffer.registryAccess(), buffer.readNbt());
            return message;
         }
      );

      public Type<LozHeartsModVariables.PlayerVariablesSyncMessage> type() {
         return TYPE;
      }

      public static void handleData(LozHeartsModVariables.PlayerVariablesSyncMessage message, IPayloadContext context) {
         if (context.flow() == PacketFlow.CLIENTBOUND && message.data != null) {
            context.enqueueWork(
                  () -> ((LozHeartsModVariables.PlayerVariables)context.player().getData(LozHeartsModVariables.PLAYER_VARIABLES))
                     .deserializeNBT(context.player().registryAccess(), message.data.serializeNBT(context.player().registryAccess()))
               )
               .exceptionally(e -> {
                  context.connection().disconnect(Component.literal(e.getMessage()));
                  return null;
               });
         }
      }
   }

   public record SavedDataSyncMessage(int dataType, SavedData data) implements CustomPacketPayload {
      public static final Type<LozHeartsModVariables.SavedDataSyncMessage> TYPE = new Type(
         ResourceLocation.fromNamespaceAndPath("loz_hearts", "saved_data_sync")
      );
      public static final StreamCodec<RegistryFriendlyByteBuf, LozHeartsModVariables.SavedDataSyncMessage> STREAM_CODEC = StreamCodec.of((buffer, message) -> {
         buffer.writeInt(message.dataType);
         if (message.data != null) {
            buffer.writeNbt(message.data.save(new CompoundTag(), buffer.registryAccess()));
         }
      }, buffer -> {
         int dataType = buffer.readInt();
         CompoundTag nbt = buffer.readNbt();
         SavedData data = null;
         if (nbt != null) {
            data = (SavedData)(dataType == 0 ? new LozHeartsModVariables.MapVariables() : new LozHeartsModVariables.WorldVariables());
            if (data instanceof LozHeartsModVariables.MapVariables mapVariables) {
               mapVariables.read(nbt, buffer.registryAccess());
            } else if (data instanceof LozHeartsModVariables.WorldVariables worldVariables) {
               worldVariables.read(nbt, buffer.registryAccess());
            }
         }

         return new LozHeartsModVariables.SavedDataSyncMessage(dataType, data);
      });

      public Type<LozHeartsModVariables.SavedDataSyncMessage> type() {
         return TYPE;
      }

      public static void handleData(LozHeartsModVariables.SavedDataSyncMessage message, IPayloadContext context) {
         if (context.flow() == PacketFlow.CLIENTBOUND && message.data != null) {
            context.enqueueWork(
                  () -> {
                     if (message.dataType == 0) {
                        LozHeartsModVariables.MapVariables.clientSide
                           .read(message.data.save(new CompoundTag(), context.player().registryAccess()), context.player().registryAccess());
                     } else {
                        LozHeartsModVariables.WorldVariables.clientSide
                           .read(message.data.save(new CompoundTag(), context.player().registryAccess()), context.player().registryAccess());
                     }
                  }
               )
               .exceptionally(e -> {
                  context.connection().disconnect(Component.literal(e.getMessage()));
                  return null;
               });
         }
      }
   }

   public static class WorldVariables extends SavedData {
      public static final String DATA_NAME = "loz_hearts_worldvars";
      boolean _syncDirty = false;
      static LozHeartsModVariables.WorldVariables clientSide = new LozHeartsModVariables.WorldVariables();

      public static LozHeartsModVariables.WorldVariables load(CompoundTag tag, Provider lookupProvider) {
         LozHeartsModVariables.WorldVariables data = new LozHeartsModVariables.WorldVariables();
         data.read(tag, lookupProvider);
         return data;
      }

      public void read(CompoundTag nbt, Provider lookupProvider) {
      }

      public CompoundTag save(CompoundTag nbt, Provider lookupProvider) {
         return nbt;
      }

      public void markSyncDirty() {
         this.setDirty();
         this._syncDirty = true;
      }

      public static LozHeartsModVariables.WorldVariables get(LevelAccessor world) {
         return world instanceof ServerLevel level
            ? (LozHeartsModVariables.WorldVariables)level.getDataStorage()
               .computeIfAbsent(new Factory<>(LozHeartsModVariables.WorldVariables::new, LozHeartsModVariables.WorldVariables::load), "loz_hearts_worldvars")
            : clientSide;
      }
   }
}
