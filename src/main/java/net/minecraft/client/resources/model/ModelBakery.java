package net.minecraft.client.resources.model;

import com.mojang.logging.LogUtils;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.block.model.SimpleModelWrapper;
import net.minecraft.client.renderer.block.model.SingleVariant;
import net.minecraft.client.renderer.block.model.TextureSlots;
import net.minecraft.client.renderer.item.ClientItem;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.MissingItemModel;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.thread.ParallelMapTransform;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;

public class ModelBakery {
   public static final Material FIRE_0 = Sheets.BLOCKS_MAPPER.defaultNamespaceApply("fire_0");
   public static final Material FIRE_1 = Sheets.BLOCKS_MAPPER.defaultNamespaceApply("fire_1");
   public static final Material LAVA_FLOW = Sheets.BLOCKS_MAPPER.defaultNamespaceApply("lava_flow");
   public static final Material WATER_FLOW = Sheets.BLOCKS_MAPPER.defaultNamespaceApply("water_flow");
   public static final Material WATER_OVERLAY = Sheets.BLOCKS_MAPPER.defaultNamespaceApply("water_overlay");
   public static final Material BANNER_BASE = new Material(Sheets.BANNER_SHEET, ResourceLocation.withDefaultNamespace("entity/banner_base"));
   public static final Material SHIELD_BASE = new Material(Sheets.SHIELD_SHEET, ResourceLocation.withDefaultNamespace("entity/shield_base"));
   public static final Material NO_PATTERN_SHIELD = new Material(Sheets.SHIELD_SHEET, ResourceLocation.withDefaultNamespace("entity/shield_base_nopattern"));
   public static final int DESTROY_STAGE_COUNT = 10;
   public static final List<ResourceLocation> DESTROY_STAGES = (List<ResourceLocation>)IntStream.range(0, 10)
      .mapToObj($$0 -> ResourceLocation.withDefaultNamespace("block/destroy_stage_" + $$0))
      .collect(Collectors.toList());
   public static final List<ResourceLocation> BREAKING_LOCATIONS = (List<ResourceLocation>)DESTROY_STAGES.stream()
      .map($$0 -> $$0.withPath((UnaryOperator<String>)($$0x -> "textures/" + $$0x + ".png")))
      .collect(Collectors.toList());
   public static final List<RenderType> DESTROY_TYPES = (List<RenderType>)BREAKING_LOCATIONS.stream().map(RenderType::crumbling).collect(Collectors.toList());
   static final Logger LOGGER = LogUtils.getLogger();
   private final EntityModelSet entityModelSet;
   private final MaterialSet materials;
   private final PlayerSkinRenderCache playerSkinRenderCache;
   private final Map<BlockState, BlockStateModel.UnbakedRoot> unbakedBlockStateModels;
   private final Map<ResourceLocation, ClientItem> clientInfos;
   final Map<ResourceLocation, ResolvedModel> resolvedModels;
   final ResolvedModel missingModel;

   public ModelBakery(
      EntityModelSet $$0,
      MaterialSet $$1,
      PlayerSkinRenderCache $$2,
      Map<BlockState, BlockStateModel.UnbakedRoot> $$3,
      Map<ResourceLocation, ClientItem> $$4,
      Map<ResourceLocation, ResolvedModel> $$5,
      ResolvedModel $$6
   ) {
      this.entityModelSet = $$0;
      this.materials = $$1;
      this.playerSkinRenderCache = $$2;
      this.unbakedBlockStateModels = $$3;
      this.clientInfos = $$4;
      this.resolvedModels = $$5;
      this.missingModel = $$6;
   }

   public CompletableFuture<ModelBakery.BakingResult> bakeModels(SpriteGetter $$0, Executor $$1) {
      ModelBakery.MissingModels $$2 = ModelBakery.MissingModels.bake(this.missingModel, $$0);
      ModelBakery.ModelBakerImpl $$3 = new ModelBakery.ModelBakerImpl($$0);
      CompletableFuture<Map<BlockState, BlockStateModel>> $$4 = ParallelMapTransform.schedule(this.unbakedBlockStateModels, ($$1x, $$2x) -> {
         try {
            return $$2x.bake($$1x, $$3);
         } catch (Exception var4xx) {
            LOGGER.warn("Unable to bake model: '{}': {}", $$1x, var4xx);
            return null;
         }
      }, $$1);
      CompletableFuture<Map<ResourceLocation, ItemModel>> $$5 = ParallelMapTransform.schedule(
         this.clientInfos,
         ($$2x, $$3x) -> {
            try {
               return $$3x.model()
                  .bake(new ItemModel.BakingContext($$3, this.entityModelSet, this.materials, this.playerSkinRenderCache, $$2.item, $$3x.registrySwapper()));
            } catch (Exception var6xx) {
               LOGGER.warn("Unable to bake item model: '{}'", $$2x, var6xx);
               return null;
            }
         },
         $$1
      );
      Map<ResourceLocation, ClientItem.Properties> $$6 = new HashMap(this.clientInfos.size());
      this.clientInfos.forEach(($$1x, $$2x) -> {
         ClientItem.Properties $$3xx = $$2x.properties();
         if (!$$3xx.equals(ClientItem.Properties.DEFAULT)) {
            $$6.put($$1x, $$3xx);
         }
      });
      return $$4.thenCombine($$5, ($$2x, $$3x) -> new ModelBakery.BakingResult($$2, $$2x, $$3x, $$6));
   }

   public static record BakingResult(
      ModelBakery.MissingModels missingModels,
      Map<BlockState, BlockStateModel> blockStateModels,
      Map<ResourceLocation, ItemModel> itemStackModels,
      Map<ResourceLocation, ClientItem.Properties> itemProperties
   ) {
   }

   public static record MissingModels(BlockStateModel block, ItemModel item) {
      final ItemModel item;

      public static ModelBakery.MissingModels bake(ResolvedModel $$0, final SpriteGetter $$1) {
         ModelBaker $$2 = new ModelBaker() {
            @Override
            public ResolvedModel getModel(ResourceLocation $$0) {
               throw new IllegalStateException("Missing model can't have dependencies, but asked for " + $$0);
            }

            @Override
            public <T> T compute(ModelBaker.SharedOperationKey<T> $$0) {
               return $$0.compute(this);
            }

            @Override
            public SpriteGetter sprites() {
               return $$1;
            }
         };
         TextureSlots $$3 = $$0.getTopTextureSlots();
         boolean $$4 = $$0.getTopAmbientOcclusion();
         boolean $$5 = $$0.getTopGuiLight().lightLikeBlock();
         ItemTransforms $$6 = $$0.getTopTransforms();
         QuadCollection $$7 = $$0.bakeTopGeometry($$3, $$2, BlockModelRotation.X0_Y0);
         TextureAtlasSprite $$8 = $$0.resolveParticleSprite($$3, $$2);
         BlockStateModel $$9 = new SingleVariant(new SimpleModelWrapper($$7, $$4, $$8));
         ItemModel $$10 = new MissingItemModel($$7.getAll(), new ModelRenderProperties($$5, $$8, $$6));
         return new ModelBakery.MissingModels($$9, $$10);
      }
   }

   class ModelBakerImpl implements ModelBaker {
      private final SpriteGetter sprites;
      private final Map<ModelBaker.SharedOperationKey<Object>, Object> operationCache = new ConcurrentHashMap();
      private final Function<ModelBaker.SharedOperationKey<Object>, Object> cacheComputeFunction = $$0x -> $$0x.compute(this);

      ModelBakerImpl(final SpriteGetter param2) {
         this.sprites = $$0;
      }

      @Override
      public SpriteGetter sprites() {
         return this.sprites;
      }

      @Override
      public ResolvedModel getModel(ResourceLocation $$0) {
         ResolvedModel $$1 = (ResolvedModel)ModelBakery.this.resolvedModels.get($$0);
         if ($$1 == null) {
            ModelBakery.LOGGER.warn("Requested a model that was not discovered previously: {}", $$0);
            return ModelBakery.this.missingModel;
         } else {
            return $$1;
         }
      }

      @Override
      public <T> T compute(ModelBaker.SharedOperationKey<T> $$0) {
         return (T)this.operationCache.computeIfAbsent($$0, this.cacheComputeFunction);
      }
   }
}
