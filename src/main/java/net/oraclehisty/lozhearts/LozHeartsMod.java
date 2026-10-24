package net.oraclehisty.lozhearts;

import it.unimi.dsi.fastutil.ints.IntObjectImmutablePair;
import it.unimi.dsi.fastutil.ints.IntObjectPair;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.oraclehisty.lozhearts.init.LozHeartsModItems;
import net.oraclehisty.lozhearts.init.LozHeartsModTabs;
import net.oraclehisty.lozhearts.network.LozHeartsModVariables;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.server.TickTask;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.util.thread.SidedThreadGroups;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent.Post;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadHandler;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod("loz_hearts")
public class LozHeartsMod {
   public static final Logger LOGGER = LogManager.getLogger(LozHeartsMod.class);
   public static final String MODID = "loz_hearts";
   private static boolean networkingRegistered = false;
   private static final Map<Type<?>, LozHeartsMod.NetworkMessage<?>> MESSAGES = new HashMap<>();
   private static final Queue<IntObjectPair<Runnable>> workToBeScheduled = new ConcurrentLinkedQueue<>();
   private static final PriorityQueue<TickTask> workQueue = new PriorityQueue<>(Comparator.comparingInt(TickTask::getTick));

   public LozHeartsMod(IEventBus modEventBus) {
      NeoForge.EVENT_BUS.register(this);
      modEventBus.addListener(this::registerNetworking);
      LozHeartsModItems.REGISTRY.register(modEventBus);
      LozHeartsModTabs.REGISTRY.register(modEventBus);
      LozHeartsModVariables.ATTACHMENT_TYPES.register(modEventBus);
   }

   public static <T extends CustomPacketPayload> void addNetworkMessage(
      Type<T> id, StreamCodec<? extends FriendlyByteBuf, T> reader, IPayloadHandler<T> handler
   ) {
      if (networkingRegistered) {
         throw new IllegalStateException("Cannot register new network messages after networking has been registered");
      } else {
         MESSAGES.put(id, new LozHeartsMod.NetworkMessage(reader, handler));
      }
   }

   private void registerNetworking(RegisterPayloadHandlersEvent event) {
      PayloadRegistrar registrar = event.registrar("loz_hearts");
      MESSAGES.forEach((id, networkMessage) -> registrar.playBidirectional(id, ((NetworkMessage) networkMessage).reader(), ((NetworkMessage) networkMessage).handler()));
      networkingRegistered = true;
   }

   public static void queueServerWork(int delay, Runnable action) {
      if (Thread.currentThread().getThreadGroup() == SidedThreadGroups.SERVER) {
         workToBeScheduled.add(new IntObjectImmutablePair(delay, action));
      }
   }

   @SubscribeEvent
   public void tick(Post event) {
      int currentTick = event.getServer().getTickCount();

      IntObjectPair<Runnable> work;
      while ((work = workToBeScheduled.poll()) != null) {
         workQueue.add(new TickTask(currentTick + work.leftInt(), (Runnable)work.right()));
      }

      while (!workQueue.isEmpty() && currentTick >= workQueue.peek().getTick()) {
         workQueue.poll().run();
      }
   }

   private record NetworkMessage<T extends CustomPacketPayload>(StreamCodec<? extends FriendlyByteBuf, T> reader, IPayloadHandler<T> handler) {
   }
}
