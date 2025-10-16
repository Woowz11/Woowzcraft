package net.minecraft.client.resources.model;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.JsonOps;
import java.io.Reader;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Function;
import net.minecraft.Util;
import net.minecraft.client.renderer.block.model.BlockModelDefinition;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.StrictJsonParser;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import org.slf4j.Logger;

public class BlockStateModelLoader {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final FileToIdConverter BLOCKSTATE_LISTER = FileToIdConverter.json("blockstates");

   public static CompletableFuture<BlockStateModelLoader.LoadedModels> loadBlockStates(ResourceManager $$0, Executor $$1) {
      Function<ResourceLocation, StateDefinition<Block, BlockState>> $$2 = BlockStateDefinitions.definitionLocationToBlockStateMapper();
      return CompletableFuture.supplyAsync(() -> BLOCKSTATE_LISTER.listMatchingResourceStacks($$0), $$1)
         .thenCompose(
            $$2x -> {
               List<CompletableFuture<BlockStateModelLoader.LoadedModels>> $$3 = new ArrayList($$2x.size());
      
               for(Entry<ResourceLocation, List<Resource>> $$4 : $$2x.entrySet()) {
                  $$3.add(
                     CompletableFuture.supplyAsync(
                        () -> {
                           ResourceLocation $$2xxx = BLOCKSTATE_LISTER.fileToId((ResourceLocation)$$4.getKey());
                           StateDefinition<Block, BlockState> $$3xx = (StateDefinition)$$2.apply($$2xxx);
                           if ($$3xx == null) {
                              LOGGER.debug("Discovered unknown block state definition {}, ignoring", $$2xxx);
                              return null;
                           } else {
                              List<Resource> $$4xx = (List)$$4.getValue();
                              List<BlockStateModelLoader.LoadedBlockModelDefinition> $$5 = new ArrayList($$4xx.size());
            
                              for(Resource $$6 : $$4xx) {
                                 try {
                                    Reader $$7 = $$6.openAsReader();
            
                                    try {
                                       JsonElement $$8 = StrictJsonParser.parse($$7);
                                       BlockModelDefinition $$9 = (BlockModelDefinition)BlockModelDefinition.CODEC
                                          .parse(JsonOps.INSTANCE, $$8)
                                          .getOrThrow(JsonParseException::new);
                                       $$5.add(new BlockStateModelLoader.LoadedBlockModelDefinition($$6.sourcePackId(), $$9));
                                    } catch (Throwable var13) {
                                       if ($$7 != null) {
                                          try {
                                             $$7.close();
                                          } catch (Throwable var12) {
                                             var13.addSuppressed(var12);
                                          }
                                       }
            
                                       throw var13;
                                    }
            
                                    if ($$7 != null) {
                                       $$7.close();
                                    }
                                 } catch (Exception var14) {
                                    LOGGER.error("Failed to load blockstate definition {} from pack {}", $$2xxx, $$6.sourcePackId(), var14);
                                 }
                              }
            
                              try {
                                 return loadBlockStateDefinitionStack($$2xxx, $$3xx, $$5);
                              } catch (Exception var11) {
                                 LOGGER.error("Failed to load blockstate definition {}", $$2xxx, var11);
                                 return null;
                              }
                           }
                        },
                        $$1
                     )
                  );
               }
      
               return Util.sequence($$3).thenApply($$0xx -> {
                  Map<BlockState, BlockStateModel.UnbakedRoot> $$1xxx = new IdentityHashMap();
      
                  for(BlockStateModelLoader.LoadedModels $$2xxx : $$0xx) {
                     if ($$2xxx != null) {
                        $$1xxx.putAll($$2xxx.models());
                     }
                  }
      
                  return new BlockStateModelLoader.LoadedModels($$1xxx);
               });
            }
         );
   }

   private static BlockStateModelLoader.LoadedModels loadBlockStateDefinitionStack(
      ResourceLocation $$0, StateDefinition<Block, BlockState> $$1, List<BlockStateModelLoader.LoadedBlockModelDefinition> $$2
   ) {
      Map<BlockState, BlockStateModel.UnbakedRoot> $$3 = new IdentityHashMap();

      for(BlockStateModelLoader.LoadedBlockModelDefinition $$4 : $$2) {
         $$3.putAll($$4.contents.instantiate($$1, () -> $$0 + "/" + $$4.source));
      }

      return new BlockStateModelLoader.LoadedModels($$3);
   }

   static record LoadedBlockModelDefinition(String source, BlockModelDefinition contents) {
      final String source;
      final BlockModelDefinition contents;
   }

   public static record LoadedModels(Map<BlockState, BlockStateModel.UnbakedRoot> models) {
   }
}
