package net.minecraft.client.resources.model;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2ObjectFunction;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReferenceArray;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.block.model.TextureSlots;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

public class ModelDiscovery {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final Object2ObjectMap<ResourceLocation, ModelDiscovery.ModelWrapper> modelWrappers = new Object2ObjectOpenHashMap<>();
   private final ModelDiscovery.ModelWrapper missingModel;
   private final Object2ObjectFunction<ResourceLocation, ModelDiscovery.ModelWrapper> uncachedResolver;
   private final ResolvableModel.Resolver resolver;
   private final Queue<ModelDiscovery.ModelWrapper> parentDiscoveryQueue = new ArrayDeque();

   public ModelDiscovery(Map<ResourceLocation, UnbakedModel> $$0, UnbakedModel $$1) {
      this.missingModel = new ModelDiscovery.ModelWrapper(MissingBlockModel.LOCATION, $$1, true);
      this.modelWrappers.put(MissingBlockModel.LOCATION, this.missingModel);
      this.uncachedResolver = $$1x -> {
         ResourceLocation $$2 = (ResourceLocation)$$1x;
         UnbakedModel $$3 = (UnbakedModel)$$0.get($$2);
         if ($$3 == null) {
            LOGGER.warn("Missing block model: {}", $$2);
            return this.missingModel;
         } else {
            return this.createAndQueueWrapper($$2, $$3);
         }
      };
      this.resolver = this::getOrCreateModel;
   }

   private static boolean isRoot(UnbakedModel $$0) {
      return $$0.parent() == null;
   }

   private ModelDiscovery.ModelWrapper getOrCreateModel(ResourceLocation $$0) {
      return this.modelWrappers.computeIfAbsent($$0, this.uncachedResolver);
   }

   private ModelDiscovery.ModelWrapper createAndQueueWrapper(ResourceLocation $$0, UnbakedModel $$1) {
      boolean $$2 = isRoot($$1);
      ModelDiscovery.ModelWrapper $$3 = new ModelDiscovery.ModelWrapper($$0, $$1, $$2);
      if (!$$2) {
         this.parentDiscoveryQueue.add($$3);
      }

      return $$3;
   }

   public void addRoot(ResolvableModel $$0) {
      $$0.resolveDependencies(this.resolver);
   }

   public void addSpecialModel(ResourceLocation $$0, UnbakedModel $$1) {
      if (!isRoot($$1)) {
         LOGGER.warn("Trying to add non-root special model {}, ignoring", $$0);
      } else {
         ModelDiscovery.ModelWrapper $$2 = this.modelWrappers.put($$0, this.createAndQueueWrapper($$0, $$1));
         if ($$2 != null) {
            LOGGER.warn("Duplicate special model {}", $$0);
         }
      }
   }

   public ResolvedModel missingModel() {
      return this.missingModel;
   }

   public Map<ResourceLocation, ResolvedModel> resolve() {
      List<ModelDiscovery.ModelWrapper> $$0 = new ArrayList();
      this.discoverDependencies($$0);
      propagateValidity($$0);
      Builder<ResourceLocation, ResolvedModel> $$1 = ImmutableMap.builder();
      this.modelWrappers.forEach(($$1x, $$2) -> {
         if ($$2.valid) {
            $$1.put($$1x, $$2);
         } else {
            LOGGER.warn("Model {} ignored due to cyclic dependency", $$1x);
         }
      });
      return $$1.build();
   }

   private void discoverDependencies(List<ModelDiscovery.ModelWrapper> $$0) {
      ModelDiscovery.ModelWrapper $$1;
      while(($$1 = (ModelDiscovery.ModelWrapper)this.parentDiscoveryQueue.poll()) != null) {
         ResourceLocation $$2 = (ResourceLocation)Objects.requireNonNull($$1.wrapped.parent());
         ModelDiscovery.ModelWrapper $$3 = this.getOrCreateModel($$2);
         $$1.parent = $$3;
         if ($$3.valid) {
            $$1.valid = true;
         } else {
            $$0.add($$1);
         }
      }
   }

   private static void propagateValidity(List<ModelDiscovery.ModelWrapper> $$0) {
      boolean $$1 = true;

      while($$1) {
         $$1 = false;
         Iterator<ModelDiscovery.ModelWrapper> $$2 = $$0.iterator();

         while($$2.hasNext()) {
            ModelDiscovery.ModelWrapper $$3 = (ModelDiscovery.ModelWrapper)$$2.next();
            if (((ModelDiscovery.ModelWrapper)Objects.requireNonNull($$3.parent)).valid) {
               $$3.valid = true;
               $$2.remove();
               $$1 = true;
            }
         }
      }
   }

   static class ModelWrapper implements ResolvedModel {
      private static final ModelDiscovery.Slot<Boolean> KEY_AMBIENT_OCCLUSION = slot(0);
      private static final ModelDiscovery.Slot<UnbakedModel.GuiLight> KEY_GUI_LIGHT = slot(1);
      private static final ModelDiscovery.Slot<UnbakedGeometry> KEY_GEOMETRY = slot(2);
      private static final ModelDiscovery.Slot<ItemTransforms> KEY_TRANSFORMS = slot(3);
      private static final ModelDiscovery.Slot<TextureSlots> KEY_TEXTURE_SLOTS = slot(4);
      private static final ModelDiscovery.Slot<TextureAtlasSprite> KEY_PARTICLE_SPRITE = slot(5);
      private static final ModelDiscovery.Slot<QuadCollection> KEY_DEFAULT_GEOMETRY = slot(6);
      private static final int SLOT_COUNT = 7;
      private final ResourceLocation id;
      boolean valid;
      @Nullable
      ModelDiscovery.ModelWrapper parent;
      final UnbakedModel wrapped;
      private final AtomicReferenceArray<Object> fixedSlots = new AtomicReferenceArray(7);
      private final Map<ModelState, QuadCollection> modelBakeCache = new ConcurrentHashMap();

      private static <T> ModelDiscovery.Slot<T> slot(int $$0) {
         Objects.checkIndex($$0, 7);
         return new ModelDiscovery.Slot<>($$0);
      }

      ModelWrapper(ResourceLocation $$0, UnbakedModel $$1, boolean $$2) {
         this.id = $$0;
         this.wrapped = $$1;
         this.valid = $$2;
      }

      @Override
      public UnbakedModel wrapped() {
         return this.wrapped;
      }

      @Nullable
      @Override
      public ResolvedModel parent() {
         return this.parent;
      }

      @Override
      public String debugName() {
         return this.id.toString();
      }

      @Nullable
      private <T> T getSlot(ModelDiscovery.Slot<T> $$0) {
         return (T)this.fixedSlots.get($$0.index);
      }

      private <T> T updateSlot(ModelDiscovery.Slot<T> $$0, T $$1) {
         T $$2 = (T)this.fixedSlots.compareAndExchange($$0.index, null, $$1);
         return (T)($$2 == null ? $$1 : $$2);
      }

      private <T> T getSimpleProperty(ModelDiscovery.Slot<T> $$0, Function<ResolvedModel, T> $$1) {
         T $$2 = this.getSlot($$0);
         return (T)($$2 != null ? $$2 : this.updateSlot($$0, (T)$$1.apply(this)));
      }

      @Override
      public boolean getTopAmbientOcclusion() {
         return this.getSimpleProperty(KEY_AMBIENT_OCCLUSION, ResolvedModel::findTopAmbientOcclusion);
      }

      @Override
      public UnbakedModel.GuiLight getTopGuiLight() {
         return this.getSimpleProperty(KEY_GUI_LIGHT, ResolvedModel::findTopGuiLight);
      }

      @Override
      public ItemTransforms getTopTransforms() {
         return this.getSimpleProperty(KEY_TRANSFORMS, ResolvedModel::findTopTransforms);
      }

      @Override
      public UnbakedGeometry getTopGeometry() {
         return this.getSimpleProperty(KEY_GEOMETRY, ResolvedModel::findTopGeometry);
      }

      @Override
      public TextureSlots getTopTextureSlots() {
         return this.getSimpleProperty(KEY_TEXTURE_SLOTS, ResolvedModel::findTopTextureSlots);
      }

      @Override
      public TextureAtlasSprite resolveParticleSprite(TextureSlots $$0, ModelBaker $$1) {
         TextureAtlasSprite $$2 = this.getSlot(KEY_PARTICLE_SPRITE);
         return $$2 != null ? $$2 : this.updateSlot(KEY_PARTICLE_SPRITE, ResolvedModel.resolveParticleSprite($$0, $$1, this));
      }

      private QuadCollection bakeDefaultState(TextureSlots $$0, ModelBaker $$1, ModelState $$2) {
         QuadCollection $$3 = this.getSlot(KEY_DEFAULT_GEOMETRY);
         return $$3 != null ? $$3 : this.updateSlot(KEY_DEFAULT_GEOMETRY, this.getTopGeometry().bake($$0, $$1, $$2, this));
      }

      @Override
      public QuadCollection bakeTopGeometry(TextureSlots $$0, ModelBaker $$1, ModelState $$2) {
         return $$2 == BlockModelRotation.X0_Y0 ? this.bakeDefaultState($$0, $$1, $$2) : (QuadCollection)this.modelBakeCache.computeIfAbsent($$2, $$2x -> {
            UnbakedGeometry $$3 = this.getTopGeometry();
            return $$3.bake($$0, $$1, $$2x, this);
         });
      }
   }

   static record Slot<T>(int index) {
      final int index;
   }
}
