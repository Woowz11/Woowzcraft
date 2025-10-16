package net.minecraft.client.resources.model;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.google.common.collect.Multimaps;
import com.google.common.collect.Sets;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.minecraft.Util;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.client.renderer.SpecialBlockModelRenderer;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.block.model.ItemModelGenerator;
import net.minecraft.client.renderer.item.ClientItem;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.texture.SpriteLoader;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.Zone;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.slf4j.Logger;

public class ModelManager implements PreparableReloadListener {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final FileToIdConverter MODEL_LISTER = FileToIdConverter.json("models");
   private Map<ResourceLocation, ItemModel> bakedItemStackModels = Map.of();
   private Map<ResourceLocation, ClientItem.Properties> itemProperties = Map.of();
   private final AtlasManager atlasManager;
   private final PlayerSkinRenderCache playerSkinRenderCache;
   private final BlockModelShaper blockModelShaper;
   private final BlockColors blockColors;
   private EntityModelSet entityModelSet = EntityModelSet.EMPTY;
   private SpecialBlockModelRenderer specialBlockModelRenderer = SpecialBlockModelRenderer.EMPTY;
   private ModelBakery.MissingModels missingModels;
   private Object2IntMap<BlockState> modelGroups = Object2IntMaps.emptyMap();

   public ModelManager(BlockColors $$0, AtlasManager $$1, PlayerSkinRenderCache $$2) {
      this.blockColors = $$0;
      this.atlasManager = $$1;
      this.playerSkinRenderCache = $$2;
      this.blockModelShaper = new BlockModelShaper(this);
   }

   public BlockStateModel getMissingBlockStateModel() {
      return this.missingModels.block();
   }

   public ItemModel getItemModel(ResourceLocation $$0) {
      return (ItemModel)this.bakedItemStackModels.getOrDefault($$0, this.missingModels.item());
   }

   public ClientItem.Properties getItemProperties(ResourceLocation $$0) {
      return (ClientItem.Properties)this.itemProperties.getOrDefault($$0, ClientItem.Properties.DEFAULT);
   }

   public BlockModelShaper getBlockModelShaper() {
      return this.blockModelShaper;
   }

   @Override
   public final CompletableFuture<Void> reload(
      PreparableReloadListener.SharedState $$0, Executor $$1, PreparableReloadListener.PreparationBarrier $$2, Executor $$3
   ) {
      ResourceManager $$4 = $$0.resourceManager();
      CompletableFuture<EntityModelSet> $$5 = CompletableFuture.supplyAsync(EntityModelSet::vanilla, $$1);
      CompletableFuture<SpecialBlockModelRenderer> $$6 = $$5.thenApplyAsync(
         $$0x -> SpecialBlockModelRenderer.vanilla(new SpecialModelRenderer.BakingContext.Simple($$0x, this.atlasManager, this.playerSkinRenderCache)), $$1
      );
      CompletableFuture<Map<ResourceLocation, UnbakedModel>> $$7 = loadBlockModels($$4, $$1);
      CompletableFuture<BlockStateModelLoader.LoadedModels> $$8 = BlockStateModelLoader.loadBlockStates($$4, $$1);
      CompletableFuture<ClientItemInfoLoader.LoadedClientInfos> $$9 = ClientItemInfoLoader.scheduleLoad($$4, $$1);
      CompletableFuture<ModelManager.ResolvedModels> $$10 = CompletableFuture.allOf($$7, $$8, $$9)
         .thenApplyAsync(
            $$3x -> discoverModelDependencies(
                  (Map<ResourceLocation, UnbakedModel>)$$7.join(),
                  (BlockStateModelLoader.LoadedModels)$$8.join(),
                  (ClientItemInfoLoader.LoadedClientInfos)$$9.join()
               ),
            $$1
         );
      CompletableFuture<Object2IntMap<BlockState>> $$11 = $$8.thenApplyAsync($$0x -> buildModelGroups(this.blockColors, $$0x), $$1);
      CompletableFuture<SpriteLoader.Preparations> $$12 = $$0.<AtlasManager.PendingStitchResults>get(AtlasManager.PENDING_STITCH).get(AtlasIds.BLOCKS);
      return CompletableFuture.allOf($$12, $$10, $$11, $$8, $$9, $$5, $$6, $$7)
         .thenComposeAsync(
            $$9x -> {
               SpriteLoader.Preparations $$10xx = (SpriteLoader.Preparations)$$12.join();
               ModelManager.ResolvedModels $$11xx = (ModelManager.ResolvedModels)$$10.join();
               Object2IntMap<BlockState> $$12xx = (Object2IntMap)$$11.join();
               Set<ResourceLocation> $$13 = Sets.<ResourceLocation>difference(((Map)$$7.join()).keySet(), $$11xx.models.keySet());
               if (!$$13.isEmpty()) {
                  LOGGER.debug("Unreferenced models: \n{}", $$13.stream().sorted().map($$0xx -> "\t" + $$0xx + "\n").collect(Collectors.joining()));
               }
      
               ModelBakery $$14 = new ModelBakery(
                  (EntityModelSet)$$5.join(),
                  this.atlasManager,
                  this.playerSkinRenderCache,
                  ((BlockStateModelLoader.LoadedModels)$$8.join()).models(),
                  ((ClientItemInfoLoader.LoadedClientInfos)$$9.join()).contents(),
                  $$11xx.models(),
                  $$11xx.missing()
               );
               return loadModels($$10xx, $$14, $$12xx, (EntityModelSet)$$5.join(), (SpecialBlockModelRenderer)$$6.join(), $$1);
            },
            $$1
         )
         .thenCompose($$2::wait)
         .thenAcceptAsync(this::apply, $$3);
   }

   private static CompletableFuture<Map<ResourceLocation, UnbakedModel>> loadBlockModels(ResourceManager $$0, Executor $$1) {
      return CompletableFuture.supplyAsync(() -> MODEL_LISTER.listMatchingResources($$0), $$1)
         .thenCompose(
            $$1x -> {
               List<CompletableFuture<Pair<ResourceLocation, BlockModel>>> $$2 = new ArrayList($$1x.size());
      
               for(Entry<ResourceLocation, Resource> $$3 : $$1x.entrySet()) {
                  $$2.add(CompletableFuture.supplyAsync(() -> {
                     ResourceLocation $$1xxx = MODEL_LISTER.fileToId((ResourceLocation)$$3.getKey());
      
                     try {
                        Reader $$2xx = ((Resource)$$3.getValue()).openAsReader();
      
                        Pair var3;
                        try {
                           var3 = Pair.of($$1xxx, BlockModel.fromStream($$2xx));
                        } catch (Throwable var6) {
                           if ($$2xx != null) {
                              try {
                                 $$2xx.close();
                              } catch (Throwable var5) {
                                 var6.addSuppressed(var5);
                              }
                           }
      
                           throw var6;
                        }
      
                        if ($$2xx != null) {
                           $$2xx.close();
                        }
      
                        return var3;
                     } catch (Exception var7) {
                        LOGGER.error("Failed to load model {}", $$3.getKey(), var7);
                        return null;
                     }
                  }, $$1));
               }
      
               return Util.sequence($$2)
                  .thenApply($$0xx -> (Map)$$0xx.stream().filter(Objects::nonNull).collect(Collectors.toUnmodifiableMap(Pair::getFirst, Pair::getSecond)));
            }
         );
   }

   private static ModelManager.ResolvedModels discoverModelDependencies(
      Map<ResourceLocation, UnbakedModel> $$0, BlockStateModelLoader.LoadedModels $$1, ClientItemInfoLoader.LoadedClientInfos $$2
   ) {
      ModelManager.ResolvedModels var5;
      try (Zone $$3 = Profiler.get().zone("dependencies")) {
         ModelDiscovery $$4 = new ModelDiscovery($$0, MissingBlockModel.missingModel());
         $$4.addSpecialModel(ItemModelGenerator.GENERATED_ITEM_MODEL_ID, new ItemModelGenerator());
         $$1.models().values().forEach($$4::addRoot);
         $$2.contents().values().forEach($$1x -> $$4.addRoot($$1x.model()));
         var5 = new ModelManager.ResolvedModels($$4.missingModel(), $$4.resolve());
      }

      return var5;
   }

   private static CompletableFuture<ModelManager.ReloadState> loadModels(
      final SpriteLoader.Preparations $$0, ModelBakery $$1, Object2IntMap<BlockState> $$2, EntityModelSet $$3, SpecialBlockModelRenderer $$4, Executor $$5
   ) {
      final Multimap<String, Material> $$6 = Multimaps.synchronizedMultimap(HashMultimap.create());
      final Multimap<String, String> $$7 = Multimaps.synchronizedMultimap(HashMultimap.create());
      return $$1.bakeModels(new SpriteGetter() {
            private final TextureAtlasSprite missingSprite = $$0.missing();
   
            @Override
            public TextureAtlasSprite get(Material $$0x, ModelDebugName $$1) {
               if ($$0.atlasLocation().equals(TextureAtlas.LOCATION_BLOCKS)) {
                  TextureAtlasSprite $$2 = $$0.getSprite($$0.texture());
                  if ($$2 != null) {
                     return $$2;
                  }
               }
   
               $$6.put($$1.debugName(), $$0);
               return this.missingSprite;
            }
   
            @Override
            public TextureAtlasSprite reportMissingReference(String $$0x, ModelDebugName $$1) {
               $$7.put($$1.debugName(), $$0);
               return this.missingSprite;
            }
         }, $$5)
         .thenApply(
            $$5x -> {
               $$6.asMap()
                  .forEach(
                     ($$0xx, $$1xx) -> LOGGER.warn(
                           "Missing textures in model {}:\n{}",
                           $$0xx,
                           $$1xx.stream()
                              .sorted(Material.COMPARATOR)
                              .map($$0xxx -> "    " + $$0xxx.atlasLocation() + ":" + $$0xxx.texture())
                              .collect(Collectors.joining("\n"))
                        )
                  );
               $$7.asMap()
                  .forEach(
                     ($$0xx, $$1xx) -> LOGGER.warn(
                           "Missing texture references in model {}:\n{}",
                           $$0xx,
                           $$1xx.stream().sorted().map($$0xxx -> "    " + $$0xxx).collect(Collectors.joining("\n"))
                        )
                  );
               Map<BlockState, BlockStateModel> $$6xx = createBlockStateToModelDispatch($$5x.blockStateModels(), $$5x.missingModels().block());
               return new ModelManager.ReloadState($$5x, $$2, $$6xx, $$3, $$4);
            }
         );
   }

   private static Map<BlockState, BlockStateModel> createBlockStateToModelDispatch(Map<BlockState, BlockStateModel> $$0, BlockStateModel $$1) {
      Object var8;
      try (Zone $$2 = Profiler.get().zone("block state dispatch")) {
         Map<BlockState, BlockStateModel> $$3 = new IdentityHashMap($$0);

         for(Block $$4 : BuiltInRegistries.BLOCK) {
            $$4.getStateDefinition().getPossibleStates().forEach($$2x -> {
               if ($$0.putIfAbsent($$2x, $$1) == null) {
                  LOGGER.warn("Missing model for variant: '{}'", $$2x);
               }
            });
         }

         var8 = $$3;
      }

      return (Map<BlockState, BlockStateModel>)var8;
   }

   private static Object2IntMap<BlockState> buildModelGroups(BlockColors $$0, BlockStateModelLoader.LoadedModels $$1) {
      Object2IntMap var3;
      try (Zone $$2 = Profiler.get().zone("block groups")) {
         var3 = ModelGroupCollector.build($$0, $$1);
      }

      return var3;
   }

   private void apply(ModelManager.ReloadState $$0) {
      ModelBakery.BakingResult $$1 = $$0.bakedModels;
      this.bakedItemStackModels = $$1.itemStackModels();
      this.itemProperties = $$1.itemProperties();
      this.modelGroups = $$0.modelGroups;
      this.missingModels = $$1.missingModels();
      this.blockModelShaper.replaceCache($$0.modelCache);
      this.specialBlockModelRenderer = $$0.specialBlockModelRenderer;
      this.entityModelSet = $$0.entityModelSet;
   }

   public boolean requiresRender(BlockState $$0, BlockState $$1) {
      if ($$0 == $$1) {
         return false;
      } else {
         int $$2 = this.modelGroups.getInt($$0);
         if ($$2 != -1) {
            int $$3 = this.modelGroups.getInt($$1);
            if ($$2 == $$3) {
               FluidState $$4 = $$0.getFluidState();
               FluidState $$5 = $$1.getFluidState();
               return $$4 != $$5;
            }
         }

         return true;
      }
   }

   public Supplier<SpecialBlockModelRenderer> specialBlockModelRenderer() {
      return () -> this.specialBlockModelRenderer;
   }

   public Supplier<EntityModelSet> entityModels() {
      return () -> this.entityModelSet;
   }

   static record ReloadState(
      ModelBakery.BakingResult bakedModels,
      Object2IntMap<BlockState> modelGroups,
      Map<BlockState, BlockStateModel> modelCache,
      EntityModelSet entityModelSet,
      SpecialBlockModelRenderer specialBlockModelRenderer
   ) {
      final ModelBakery.BakingResult bakedModels;
      final Object2IntMap<BlockState> modelGroups;
      final Map<BlockState, BlockStateModel> modelCache;
      final EntityModelSet entityModelSet;
      final SpecialBlockModelRenderer specialBlockModelRenderer;
   }

   static record ResolvedModels(ResolvedModel missing, Map<ResourceLocation, ResolvedModel> models) {
      final Map<ResourceLocation, ResolvedModel> models;
   }
}
