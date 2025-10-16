package com.mojang.blaze3d.framegraph;

import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.resource.ResourceDescriptor;
import com.mojang.blaze3d.resource.ResourceHandle;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collection;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import javax.annotation.Nullable;

public class FrameGraphBuilder {
   private final List<FrameGraphBuilder.InternalVirtualResource<?>> internalResources = new ArrayList();
   private final List<FrameGraphBuilder.ExternalResource<?>> externalResources = new ArrayList();
   private final List<FrameGraphBuilder.Pass> passes = new ArrayList();

   public FramePass addPass(String $$0) {
      FrameGraphBuilder.Pass $$1 = new FrameGraphBuilder.Pass(this.passes.size(), $$0);
      this.passes.add($$1);
      return $$1;
   }

   public <T> ResourceHandle<T> importExternal(String $$0, T $$1) {
      FrameGraphBuilder.ExternalResource<T> $$2 = new FrameGraphBuilder.ExternalResource<>($$0, null, $$1);
      this.externalResources.add($$2);
      return $$2.handle;
   }

   public <T> ResourceHandle<T> createInternal(String $$0, ResourceDescriptor<T> $$1) {
      return this.createInternalResource($$0, $$1, null).handle;
   }

   <T> FrameGraphBuilder.InternalVirtualResource<T> createInternalResource(String $$0, ResourceDescriptor<T> $$1, @Nullable FrameGraphBuilder.Pass $$2) {
      int $$3 = this.internalResources.size();
      FrameGraphBuilder.InternalVirtualResource<T> $$4 = new FrameGraphBuilder.InternalVirtualResource<>($$3, $$0, $$2, $$1);
      this.internalResources.add($$4);
      return $$4;
   }

   public void execute(GraphicsResourceAllocator $$0) {
      this.execute($$0, FrameGraphBuilder.Inspector.NONE);
   }

   public void execute(GraphicsResourceAllocator $$0, FrameGraphBuilder.Inspector $$1) {
      BitSet $$2 = this.identifyPassesToKeep();
      List<FrameGraphBuilder.Pass> $$3 = new ArrayList($$2.cardinality());
      BitSet $$4 = new BitSet(this.passes.size());

      for(FrameGraphBuilder.Pass $$5 : this.passes) {
         this.resolvePassOrder($$5, $$2, $$4, $$3);
      }

      this.assignResourceLifetimes($$3);

      for(FrameGraphBuilder.Pass $$6 : $$3) {
         for(FrameGraphBuilder.InternalVirtualResource<?> $$7 : $$6.resourcesToAcquire) {
            $$1.acquireResource($$7.name);
            $$7.acquire($$0);
         }

         $$1.beforeExecutePass($$6.name);
         $$6.task.run();
         $$1.afterExecutePass($$6.name);

         for(int $$8 = $$6.resourcesToRelease.nextSetBit(0); $$8 >= 0; $$8 = $$6.resourcesToRelease.nextSetBit($$8 + 1)) {
            FrameGraphBuilder.InternalVirtualResource<?> $$9 = (FrameGraphBuilder.InternalVirtualResource)this.internalResources.get($$8);
            $$1.releaseResource($$9.name);
            $$9.release($$0);
         }
      }
   }

   private BitSet identifyPassesToKeep() {
      Deque<FrameGraphBuilder.Pass> $$0 = new ArrayDeque(this.passes.size());
      BitSet $$1 = new BitSet(this.passes.size());

      for(FrameGraphBuilder.VirtualResource<?> $$2 : this.externalResources) {
         FrameGraphBuilder.Pass $$3 = $$2.handle.createdBy;
         if ($$3 != null) {
            this.discoverAllRequiredPasses($$3, $$1, $$0);
         }
      }

      for(FrameGraphBuilder.Pass $$4 : this.passes) {
         if ($$4.disableCulling) {
            this.discoverAllRequiredPasses($$4, $$1, $$0);
         }
      }

      return $$1;
   }

   private void discoverAllRequiredPasses(FrameGraphBuilder.Pass $$0, BitSet $$1, Deque<FrameGraphBuilder.Pass> $$2) {
      $$2.add($$0);

      while(!$$2.isEmpty()) {
         FrameGraphBuilder.Pass $$3 = (FrameGraphBuilder.Pass)$$2.poll();
         if (!$$1.get($$3.id)) {
            $$1.set($$3.id);

            for(int $$4 = $$3.requiredPassIds.nextSetBit(0); $$4 >= 0; $$4 = $$3.requiredPassIds.nextSetBit($$4 + 1)) {
               $$2.add((FrameGraphBuilder.Pass)this.passes.get($$4));
            }
         }
      }
   }

   private void resolvePassOrder(FrameGraphBuilder.Pass $$0, BitSet $$1, BitSet $$2, List<FrameGraphBuilder.Pass> $$3) {
      if ($$2.get($$0.id)) {
         String $$4 = (String)$$2.stream().mapToObj($$0x -> ((FrameGraphBuilder.Pass)this.passes.get($$0x)).name).collect(Collectors.joining(", "));
         throw new IllegalStateException("Frame graph cycle detected between " + $$4);
      } else if ($$1.get($$0.id)) {
         $$2.set($$0.id);
         $$1.clear($$0.id);

         for(int $$5 = $$0.requiredPassIds.nextSetBit(0); $$5 >= 0; $$5 = $$0.requiredPassIds.nextSetBit($$5 + 1)) {
            this.resolvePassOrder((FrameGraphBuilder.Pass)this.passes.get($$5), $$1, $$2, $$3);
         }

         for(FrameGraphBuilder.Handle<?> $$6 : $$0.writesFrom) {
            for(int $$7 = $$6.readBy.nextSetBit(0); $$7 >= 0; $$7 = $$6.readBy.nextSetBit($$7 + 1)) {
               if ($$7 != $$0.id) {
                  this.resolvePassOrder((FrameGraphBuilder.Pass)this.passes.get($$7), $$1, $$2, $$3);
               }
            }
         }

         $$3.add($$0);
         $$2.clear($$0.id);
      }
   }

   private void assignResourceLifetimes(Collection<FrameGraphBuilder.Pass> $$0) {
      FrameGraphBuilder.Pass[] $$1 = new FrameGraphBuilder.Pass[this.internalResources.size()];

      for(FrameGraphBuilder.Pass $$2 : $$0) {
         for(int $$3 = $$2.requiredResourceIds.nextSetBit(0); $$3 >= 0; $$3 = $$2.requiredResourceIds.nextSetBit($$3 + 1)) {
            FrameGraphBuilder.InternalVirtualResource<?> $$4 = (FrameGraphBuilder.InternalVirtualResource)this.internalResources.get($$3);
            FrameGraphBuilder.Pass $$5 = $$1[$$3];
            $$1[$$3] = $$2;
            if ($$5 == null) {
               $$2.resourcesToAcquire.add($$4);
            } else {
               $$5.resourcesToRelease.clear($$3);
            }

            $$2.resourcesToRelease.set($$3);
         }
      }
   }

   static class ExternalResource<T> extends FrameGraphBuilder.VirtualResource<T> {
      private final T resource;

      public ExternalResource(String $$0, @Nullable FrameGraphBuilder.Pass $$1, T $$2) {
         super($$0, $$1);
         this.resource = $$2;
      }

      @Override
      public T get() {
         return this.resource;
      }
   }

   static class Handle<T> implements ResourceHandle<T> {
      final FrameGraphBuilder.VirtualResource<T> holder;
      private final int version;
      @Nullable
      final FrameGraphBuilder.Pass createdBy;
      final BitSet readBy = new BitSet();
      @Nullable
      private FrameGraphBuilder.Handle<T> aliasedBy;

      Handle(FrameGraphBuilder.VirtualResource<T> $$0, int $$1, @Nullable FrameGraphBuilder.Pass $$2) {
         this.holder = $$0;
         this.version = $$1;
         this.createdBy = $$2;
      }

      @Override
      public T get() {
         return this.holder.get();
      }

      FrameGraphBuilder.Handle<T> writeAndAlias(FrameGraphBuilder.Pass $$0) {
         if (this.holder.handle != this) {
            throw new IllegalStateException("Handle " + this + " is no longer valid, as its contents were moved into " + this.aliasedBy);
         } else {
            FrameGraphBuilder.Handle<T> $$1 = new FrameGraphBuilder.Handle<>(this.holder, this.version + 1, $$0);
            this.holder.handle = $$1;
            this.aliasedBy = $$1;
            return $$1;
         }
      }

      public String toString() {
         return this.createdBy != null ? this.holder + "#" + this.version + " (from " + this.createdBy + ")" : this.holder + "#" + this.version;
      }
   }

   public interface Inspector {
      FrameGraphBuilder.Inspector NONE = new FrameGraphBuilder.Inspector() {
      };

      default void acquireResource(String $$0) {
      }

      default void releaseResource(String $$0) {
      }

      default void beforeExecutePass(String $$0) {
      }

      default void afterExecutePass(String $$0) {
      }
   }

   static class InternalVirtualResource<T> extends FrameGraphBuilder.VirtualResource<T> {
      final int id;
      private final ResourceDescriptor<T> descriptor;
      @Nullable
      private T physicalResource;

      public InternalVirtualResource(int $$0, String $$1, @Nullable FrameGraphBuilder.Pass $$2, ResourceDescriptor<T> $$3) {
         super($$1, $$2);
         this.id = $$0;
         this.descriptor = $$3;
      }

      @Override
      public T get() {
         return (T)Objects.requireNonNull(this.physicalResource, "Resource is not currently available");
      }

      public void acquire(GraphicsResourceAllocator $$0) {
         if (this.physicalResource != null) {
            throw new IllegalStateException("Tried to acquire physical resource, but it was already assigned");
         } else {
            this.physicalResource = $$0.acquire(this.descriptor);
         }
      }

      public void release(GraphicsResourceAllocator $$0) {
         if (this.physicalResource == null) {
            throw new IllegalStateException("Tried to release physical resource that was not allocated");
         } else {
            $$0.release(this.descriptor, this.physicalResource);
            this.physicalResource = null;
         }
      }
   }

   class Pass implements FramePass {
      final int id;
      final String name;
      final List<FrameGraphBuilder.Handle<?>> writesFrom = new ArrayList();
      final BitSet requiredResourceIds = new BitSet();
      final BitSet requiredPassIds = new BitSet();
      Runnable task = () -> {
      };
      final List<FrameGraphBuilder.InternalVirtualResource<?>> resourcesToAcquire = new ArrayList();
      final BitSet resourcesToRelease = new BitSet();
      boolean disableCulling;

      public Pass(final int param2, final String param3) {
         this.id = $$0;
         this.name = $$1;
      }

      private <T> void markResourceRequired(FrameGraphBuilder.Handle<T> $$0) {
         FrameGraphBuilder.VirtualResource var3 = $$0.holder;
         if (var3 instanceof FrameGraphBuilder.InternalVirtualResource $$1) {
            this.requiredResourceIds.set($$1.id);
         }
      }

      private void markPassRequired(FrameGraphBuilder.Pass $$0) {
         this.requiredPassIds.set($$0.id);
      }

      @Override
      public <T> ResourceHandle<T> createsInternal(String $$0, ResourceDescriptor<T> $$1) {
         FrameGraphBuilder.InternalVirtualResource<T> $$2 = FrameGraphBuilder.this.createInternalResource($$0, $$1, this);
         this.requiredResourceIds.set($$2.id);
         return $$2.handle;
      }

      @Override
      public <T> void reads(ResourceHandle<T> $$0) {
         this._reads((FrameGraphBuilder.Handle<T>)$$0);
      }

      private <T> void _reads(FrameGraphBuilder.Handle<T> $$0) {
         this.markResourceRequired($$0);
         if ($$0.createdBy != null) {
            this.markPassRequired($$0.createdBy);
         }

         $$0.readBy.set(this.id);
      }

      @Override
      public <T> ResourceHandle<T> readsAndWrites(ResourceHandle<T> $$0) {
         return this._readsAndWrites((FrameGraphBuilder.Handle<T>)$$0);
      }

      @Override
      public void requires(FramePass $$0) {
         this.requiredPassIds.set(((FrameGraphBuilder.Pass)$$0).id);
      }

      @Override
      public void disableCulling() {
         this.disableCulling = true;
      }

      private <T> FrameGraphBuilder.Handle<T> _readsAndWrites(FrameGraphBuilder.Handle<T> $$0) {
         this.writesFrom.add($$0);
         this._reads($$0);
         return $$0.writeAndAlias(this);
      }

      @Override
      public void executes(Runnable $$0) {
         this.task = $$0;
      }

      public String toString() {
         return this.name;
      }
   }

   abstract static class VirtualResource<T> {
      public final String name;
      public FrameGraphBuilder.Handle<T> handle;

      public VirtualResource(String $$0, @Nullable FrameGraphBuilder.Pass $$1) {
         this.name = $$0;
         this.handle = new FrameGraphBuilder.Handle<>(this, 0, $$1);
      }

      public abstract T get();

      public String toString() {
         return this.name;
      }
   }
}
