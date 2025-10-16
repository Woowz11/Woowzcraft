package net.minecraft.client.multiplayer;

import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ServerboundDebugSubscriptionRequestPacket;
import net.minecraft.util.debug.DebugSubscription;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.util.debugchart.RemoteDebugSampleType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

public class ClientDebugSubscriber {
   private final ClientPacketListener connection;
   private final DebugScreenOverlay debugScreenOverlay;
   private Set<DebugSubscription<?>> remoteSubscriptions = Set.of();
   private final Map<DebugSubscription<?>, ClientDebugSubscriber.ValueMaps<?>> valuesBySubscription = new HashMap();

   public ClientDebugSubscriber(ClientPacketListener $$0, DebugScreenOverlay $$1) {
      this.debugScreenOverlay = $$1;
      this.connection = $$0;
   }

   private static void addFlag(Set<DebugSubscription<?>> $$0, DebugSubscription<?> $$1, boolean $$2) {
      if ($$2) {
         $$0.add($$1);
      }
   }

   private Set<DebugSubscription<?>> requestedSubscriptions() {
      Set<DebugSubscription<?>> $$0 = new ReferenceOpenHashSet<>();
      addFlag($$0, RemoteDebugSampleType.TICK_TIME.subscription(), this.debugScreenOverlay.showFpsCharts());
      if (SharedConstants.DEBUG_ENABLED) {
         addFlag($$0, DebugSubscriptions.BEES, SharedConstants.DEBUG_BEES);
         addFlag($$0, DebugSubscriptions.BEE_HIVES, SharedConstants.DEBUG_BEES);
         addFlag($$0, DebugSubscriptions.BRAINS, SharedConstants.DEBUG_BRAIN);
         addFlag($$0, DebugSubscriptions.BREEZES, SharedConstants.DEBUG_BREEZE_MOB);
         addFlag($$0, DebugSubscriptions.ENTITY_BLOCK_INTERSECTIONS, SharedConstants.DEBUG_ENTITY_BLOCK_INTERSECTION);
         addFlag($$0, DebugSubscriptions.ENTITY_PATHS, SharedConstants.DEBUG_PATHFINDING);
         addFlag($$0, DebugSubscriptions.GAME_EVENTS, SharedConstants.DEBUG_GAME_EVENT_LISTENERS);
         addFlag($$0, DebugSubscriptions.GAME_EVENT_LISTENERS, SharedConstants.DEBUG_GAME_EVENT_LISTENERS);
         addFlag($$0, DebugSubscriptions.GOAL_SELECTORS, SharedConstants.DEBUG_GOAL_SELECTOR || SharedConstants.DEBUG_BEES);
         addFlag($$0, DebugSubscriptions.NEIGHBOR_UPDATES, SharedConstants.DEBUG_NEIGHBORSUPDATE);
         addFlag($$0, DebugSubscriptions.POIS, SharedConstants.DEBUG_POI);
         addFlag($$0, DebugSubscriptions.RAIDS, SharedConstants.DEBUG_RAIDS);
         addFlag($$0, DebugSubscriptions.REDSTONE_WIRE_ORIENTATIONS, SharedConstants.DEBUG_EXPERIMENTAL_REDSTONEWIRE_UPDATE_ORDER);
         addFlag($$0, DebugSubscriptions.STRUCTURES, SharedConstants.DEBUG_STRUCTURES);
         addFlag($$0, DebugSubscriptions.VILLAGE_SECTIONS, SharedConstants.DEBUG_VILLAGE_SECTIONS);
      }

      return $$0;
   }

   public void clear() {
      this.remoteSubscriptions = Set.of();
      this.dropLevel();
   }

   public void tick(long $$0) {
      Set<DebugSubscription<?>> $$1 = this.requestedSubscriptions();
      if (!$$1.equals(this.remoteSubscriptions)) {
         this.remoteSubscriptions = $$1;
         this.onSubscriptionsChanged($$1);
      }

      this.valuesBySubscription.forEach(($$1x, $$2) -> {
         if ($$1x.expireAfterTicks() != 0) {
            $$2.purgeExpired($$0);
         }
      });
   }

   private void onSubscriptionsChanged(Set<DebugSubscription<?>> $$0) {
      this.valuesBySubscription.keySet().retainAll($$0);

      for(DebugSubscription<?> $$1 : $$0) {
         this.valuesBySubscription.computeIfAbsent($$1, $$0x -> new ClientDebugSubscriber.ValueMaps());
      }

      this.connection.send(new ServerboundDebugSubscriptionRequestPacket($$0));
   }

   @Nullable
   <V> ClientDebugSubscriber.ValueMaps<V> getValueMaps(DebugSubscription<V> $$0) {
      return (ClientDebugSubscriber.ValueMaps<V>)this.valuesBySubscription.get($$0);
   }

   @Nullable
   private <K, V> ClientDebugSubscriber.ValueMap<K, V> getValueMap(DebugSubscription<V> $$0, ClientDebugSubscriber.ValueMapType<K, V> $$1) {
      ClientDebugSubscriber.ValueMaps<V> $$2 = this.getValueMaps($$0);
      return $$2 != null ? $$1.get($$2) : null;
   }

   @Nullable
   <K, V> V getValue(DebugSubscription<V> $$0, K $$1, ClientDebugSubscriber.ValueMapType<K, V> $$2) {
      ClientDebugSubscriber.ValueMap<K, V> $$3 = this.getValueMap($$0, $$2);
      return $$3 != null ? $$3.getValue($$1) : null;
   }

   public DebugValueAccess createDebugValueAccess(final Level $$0) {
      return new DebugValueAccess() {
         @Override
         public <T> void forEachChunk(DebugSubscription<T> $$0x, BiConsumer<ChunkPos, T> $$1) {
            ClientDebugSubscriber.this.forEachValue($$0, ClientDebugSubscriber.chunks(), $$1);
         }

         @Nullable
         @Override
         public <T> T getChunkValue(DebugSubscription<T> $$0x, ChunkPos $$1) {
            return ClientDebugSubscriber.this.getValue($$0, $$1, ClientDebugSubscriber.chunks());
         }

         @Override
         public <T> void forEachBlock(DebugSubscription<T> $$0x, BiConsumer<BlockPos, T> $$1) {
            ClientDebugSubscriber.this.forEachValue($$0, ClientDebugSubscriber.blocks(), $$1);
         }

         @Nullable
         @Override
         public <T> T getBlockValue(DebugSubscription<T> $$0x, BlockPos $$1) {
            return ClientDebugSubscriber.this.getValue($$0, $$1, ClientDebugSubscriber.blocks());
         }

         @Override
         public <T> void forEachEntity(DebugSubscription<T> $$0x, BiConsumer<Entity, T> $$1) {
            ClientDebugSubscriber.this.forEachValue($$0, ClientDebugSubscriber.entities(), ($$2, $$3) -> {
               Entity $$4 = $$0.getEntity($$2);
               if ($$4 != null) {
                  $$1.accept($$4, $$3);
               }
            });
         }

         @Nullable
         @Override
         public <T> T getEntityValue(DebugSubscription<T> $$0x, Entity $$1) {
            return ClientDebugSubscriber.this.getValue($$0, $$1.getUUID(), ClientDebugSubscriber.entities());
         }

         @Override
         public <T> void forEachEvent(DebugSubscription<T> $$0x, DebugValueAccess.EventVisitor<T> $$1) {
            ClientDebugSubscriber.ValueMaps<T> $$2 = ClientDebugSubscriber.this.getValueMaps($$0);
            if ($$2 != null) {
               long $$3 = $$0.getGameTime();

               for(ClientDebugSubscriber.ValueWrapper<T> $$4 : $$2.events) {
                  int $$5 = (int)($$4.expiresAfterTime() - $$3);
                  int $$6 = $$0.expireAfterTicks();
                  $$1.accept($$4.value(), $$5, $$6);
               }
            }
         }
      };
   }

   public <T> void updateChunk(long $$0, ChunkPos $$1, DebugSubscription.Update<T> $$2) {
      this.updateMap($$0, $$1, $$2, chunks());
   }

   public <T> void updateBlock(long $$0, BlockPos $$1, DebugSubscription.Update<T> $$2) {
      this.updateMap($$0, $$1, $$2, blocks());
   }

   public <T> void updateEntity(long $$0, Entity $$1, DebugSubscription.Update<T> $$2) {
      this.updateMap($$0, $$1.getUUID(), $$2, entities());
   }

   public <T> void pushEvent(long $$0, DebugSubscription.Event<T> $$1) {
      ClientDebugSubscriber.ValueMaps<T> $$2 = this.getValueMaps($$1.subscription());
      if ($$2 != null) {
         $$2.events.add(new ClientDebugSubscriber.ValueWrapper($$1.value(), $$0 + (long)$$1.subscription().expireAfterTicks()));
      }
   }

   private <K, V> void updateMap(long $$0, K $$1, DebugSubscription.Update<V> $$2, ClientDebugSubscriber.ValueMapType<K, V> $$3) {
      ClientDebugSubscriber.ValueMap<K, V> $$4 = this.getValueMap($$2.subscription(), $$3);
      if ($$4 != null) {
         $$4.apply($$0, $$1, $$2);
      }
   }

   <K, V> void forEachValue(DebugSubscription<V> $$0, ClientDebugSubscriber.ValueMapType<K, V> $$1, BiConsumer<K, V> $$2) {
      ClientDebugSubscriber.ValueMap<K, V> $$3 = this.getValueMap($$0, $$1);
      if ($$3 != null) {
         $$3.forEach($$2);
      }
   }

   public void dropLevel() {
      this.valuesBySubscription.clear();
   }

   public void dropChunk(ChunkPos $$0) {
      if (!this.valuesBySubscription.isEmpty()) {
         for(ClientDebugSubscriber.ValueMaps<?> $$1 : this.valuesBySubscription.values()) {
            $$1.dropChunkAndBlocks($$0);
         }
      }
   }

   public void dropEntity(Entity $$0) {
      if (!this.valuesBySubscription.isEmpty()) {
         for(ClientDebugSubscriber.ValueMaps<?> $$1 : this.valuesBySubscription.values()) {
            $$1.entityValues.removeKey($$0.getUUID());
         }
      }
   }

   static <T> ClientDebugSubscriber.ValueMapType<UUID, T> entities() {
      return $$0 -> $$0.entityValues;
   }

   static <T> ClientDebugSubscriber.ValueMapType<BlockPos, T> blocks() {
      return $$0 -> $$0.blockValues;
   }

   static <T> ClientDebugSubscriber.ValueMapType<ChunkPos, T> chunks() {
      return $$0 -> $$0.chunkValues;
   }

   static class ValueMap<K, V> {
      private final Map<K, ClientDebugSubscriber.ValueWrapper<V>> values = new HashMap();

      public void removeValues(Predicate<ClientDebugSubscriber.ValueWrapper<V>> $$0) {
         this.values.values().removeIf($$0);
      }

      public void removeKey(K $$0) {
         this.values.remove($$0);
      }

      public void removeKeys(Predicate<K> $$0) {
         this.values.keySet().removeIf($$0);
      }

      @Nullable
      public V getValue(K $$0) {
         ClientDebugSubscriber.ValueWrapper<V> $$1 = (ClientDebugSubscriber.ValueWrapper)this.values.get($$0);
         return $$1 != null ? $$1.value() : null;
      }

      public void apply(long $$0, K $$1, DebugSubscription.Update<V> $$2) {
         if ($$2.value().isPresent()) {
            this.values.put($$1, new ClientDebugSubscriber.ValueWrapper<Object>($$2.value().get(), $$0 + (long)$$2.subscription().expireAfterTicks()));
         } else {
            this.values.remove($$1);
         }
      }

      public void forEach(BiConsumer<K, V> $$0) {
         this.values.forEach(($$1, $$2) -> $$0.accept($$1, $$2.value()));
      }
   }

   @FunctionalInterface
   interface ValueMapType<K, V> {
      ClientDebugSubscriber.ValueMap<K, V> get(ClientDebugSubscriber.ValueMaps<V> var1);
   }

   static class ValueMaps<V> {
      final ClientDebugSubscriber.ValueMap<ChunkPos, V> chunkValues = new ClientDebugSubscriber.ValueMap<>();
      final ClientDebugSubscriber.ValueMap<BlockPos, V> blockValues = new ClientDebugSubscriber.ValueMap<>();
      final ClientDebugSubscriber.ValueMap<UUID, V> entityValues = new ClientDebugSubscriber.ValueMap<>();
      final List<ClientDebugSubscriber.ValueWrapper<V>> events = new ArrayList();

      public void purgeExpired(long $$0) {
         Predicate<ClientDebugSubscriber.ValueWrapper<V>> $$1 = $$1x -> $$1x.hasExpired($$0);
         this.chunkValues.removeValues($$1);
         this.blockValues.removeValues($$1);
         this.entityValues.removeValues($$1);
         this.events.removeIf($$1);
      }

      public void dropChunkAndBlocks(ChunkPos $$0) {
         this.chunkValues.removeKey($$0);
         this.blockValues.removeKeys($$0::contains);
      }
   }

   static record ValueWrapper<T>(T value, long expiresAfterTime) {
      private static final long NO_EXPIRY = -1L;

      public boolean hasExpired(long $$0) {
         if (this.expiresAfterTime == -1L) {
            return false;
         } else {
            return $$0 >= this.expiresAfterTime;
         }
      }
   }
}
