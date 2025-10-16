package net.minecraft.client.renderer;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSyntaxException;
import com.mojang.blaze3d.pipeline.CompiledRenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.preprocessor.GlslPreprocessor;
import com.mojang.blaze3d.shaders.ShaderType;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.JsonOps;
import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.FileUtil;
import net.minecraft.ResourceLocationException;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.StrictJsonParser;
import net.minecraft.util.profiling.ProfilerFiller;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;

public class ShaderManager extends SimplePreparableReloadListener<ShaderManager.Configs> implements AutoCloseable {
   static final Logger LOGGER = LogUtils.getLogger();
   public static final int MAX_LOG_LENGTH = 32768;
   public static final String SHADER_PATH = "shaders";
   private static final String SHADER_INCLUDE_PATH = "shaders/include/";
   private static final FileToIdConverter POST_CHAIN_ID_CONVERTER = FileToIdConverter.json("post_effect");
   final TextureManager textureManager;
   private final Consumer<Exception> recoveryHandler;
   private ShaderManager.CompilationCache compilationCache = new ShaderManager.CompilationCache(ShaderManager.Configs.EMPTY);
   final CachedOrthoProjectionMatrixBuffer postChainProjectionMatrixBuffer = new CachedOrthoProjectionMatrixBuffer("post", 0.1F, 1000.0F, false);

   public ShaderManager(TextureManager $$0, Consumer<Exception> $$1) {
      this.textureManager = $$0;
      this.recoveryHandler = $$1;
   }

   protected ShaderManager.Configs prepare(ResourceManager $$0, ProfilerFiller $$1) {
      Builder<ShaderManager.ShaderSourceKey, String> $$2 = ImmutableMap.builder();
      Map<ResourceLocation, Resource> $$3 = $$0.listResources("shaders", ShaderManager::isShader);

      for(Entry<ResourceLocation, Resource> $$4 : $$3.entrySet()) {
         ResourceLocation $$5 = (ResourceLocation)$$4.getKey();
         ShaderType $$6 = ShaderType.byLocation($$5);
         if ($$6 != null) {
            loadShader($$5, (Resource)$$4.getValue(), $$6, $$3, $$2);
         }
      }

      Builder<ResourceLocation, PostChainConfig> $$7 = ImmutableMap.builder();

      for(Entry<ResourceLocation, Resource> $$8 : POST_CHAIN_ID_CONVERTER.listMatchingResources($$0).entrySet()) {
         loadPostChain((ResourceLocation)$$8.getKey(), (Resource)$$8.getValue(), $$7);
      }

      return new ShaderManager.Configs($$2.build(), $$7.build());
   }

   private static void loadShader(
      ResourceLocation $$0, Resource $$1, ShaderType $$2, Map<ResourceLocation, Resource> $$3, Builder<ShaderManager.ShaderSourceKey, String> $$4
   ) {
      ResourceLocation $$5 = $$2.idConverter().fileToId($$0);
      GlslPreprocessor $$6 = createPreprocessor($$3, $$0);

      try {
         Reader $$7 = $$1.openAsReader();

         try {
            String $$8 = IOUtils.toString($$7);
            $$4.put(new ShaderManager.ShaderSourceKey($$5, $$2), String.join("", $$6.process($$8)));
         } catch (Throwable var11) {
            if ($$7 != null) {
               try {
                  $$7.close();
               } catch (Throwable var10) {
                  var11.addSuppressed(var10);
               }
            }

            throw var11;
         }

         if ($$7 != null) {
            $$7.close();
         }
      } catch (IOException var12) {
         LOGGER.error("Failed to load shader source at {}", $$0, var12);
      }
   }

   private static GlslPreprocessor createPreprocessor(final Map<ResourceLocation, Resource> $$0, ResourceLocation $$1) {
      final ResourceLocation $$2 = $$1.withPath(FileUtil::getFullResourcePath);
      return new GlslPreprocessor() {
         private final Set<ResourceLocation> importedLocations = new ObjectArraySet<>();

         @Override
         public String applyImport(boolean $$0x, String $$1) {
            ResourceLocation $$2;
            try {
               if ($$0) {
                  $$2 = $$2.withPath((UnaryOperator<String>)($$1x -> FileUtil.normalizeResourcePath($$1x + $$1)));
               } else {
                  $$2 = ResourceLocation.parse($$1).withPrefix("shaders/include/");
               }
            } catch (ResourceLocationException var8) {
               ShaderManager.LOGGER.error("Malformed GLSL import {}: {}", $$1, var8.getMessage());
               return "#error " + var8.getMessage();
            }

            if (!this.importedLocations.add($$2)) {
               return null;
            } else {
               try {
                  Reader $$6 = ((Resource)$$0.get($$2)).openAsReader();

                  String var5;
                  try {
                     var5 = IOUtils.toString($$6);
                  } catch (Throwable var9) {
                     if ($$6 != null) {
                        try {
                           $$6.close();
                        } catch (Throwable var7) {
                           var9.addSuppressed(var7);
                        }
                     }

                     throw var9;
                  }

                  if ($$6 != null) {
                     $$6.close();
                  }

                  return var5;
               } catch (IOException var10) {
                  ShaderManager.LOGGER.error("Could not open GLSL import {}: {}", $$2, var10.getMessage());
                  return "#error " + var10.getMessage();
               }
            }
         }
      };
   }

   private static void loadPostChain(ResourceLocation $$0, Resource $$1, Builder<ResourceLocation, PostChainConfig> $$2) {
      ResourceLocation $$3 = POST_CHAIN_ID_CONVERTER.fileToId($$0);

      try {
         Reader $$4 = $$1.openAsReader();

         try {
            JsonElement $$5 = StrictJsonParser.parse($$4);
            $$2.put($$3, (PostChainConfig)PostChainConfig.CODEC.parse(JsonOps.INSTANCE, $$5).getOrThrow(JsonSyntaxException::new));
         } catch (Throwable var8) {
            if ($$4 != null) {
               try {
                  $$4.close();
               } catch (Throwable var7) {
                  var8.addSuppressed(var7);
               }
            }

            throw var8;
         }

         if ($$4 != null) {
            $$4.close();
         }
      } catch (JsonParseException | IOException var9) {
         LOGGER.error("Failed to parse post chain at {}", $$0, var9);
      }
   }

   private static boolean isShader(ResourceLocation $$0) {
      return ShaderType.byLocation($$0) != null || $$0.getPath().endsWith(".glsl");
   }

   protected void apply(ShaderManager.Configs $$0, ResourceManager $$1, ProfilerFiller $$2) {
      ShaderManager.CompilationCache $$3 = new ShaderManager.CompilationCache($$0);
      Set<RenderPipeline> $$4 = new HashSet(RenderPipelines.getStaticPipelines());
      List<ResourceLocation> $$5 = new ArrayList();
      GpuDevice $$6 = RenderSystem.getDevice();
      $$6.clearPipelineCache();

      for(RenderPipeline $$7 : $$4) {
         CompiledRenderPipeline $$8 = $$6.precompilePipeline($$7, $$3::getShaderSource);
         if (!$$8.isValid()) {
            $$5.add($$7.getLocation());
         }
      }

      if (!$$5.isEmpty()) {
         $$6.clearPipelineCache();
         throw new RuntimeException(
            "Failed to load required shader programs:\n" + (String)$$5.stream().map($$0x -> " - " + $$0x).collect(Collectors.joining("\n"))
         );
      } else {
         this.compilationCache.close();
         this.compilationCache = $$3;
      }
   }

   @Override
   public String getName() {
      return "Shader Loader";
   }

   private void tryTriggerRecovery(Exception $$0) {
      if (!this.compilationCache.triggeredRecovery) {
         this.recoveryHandler.accept($$0);
         this.compilationCache.triggeredRecovery = true;
      }
   }

   @Nullable
   public PostChain getPostChain(ResourceLocation $$0, Set<ResourceLocation> $$1) {
      try {
         return this.compilationCache.getOrLoadPostChain($$0, $$1);
      } catch (ShaderManager.CompilationException var4) {
         LOGGER.error("Failed to load post chain: {}", $$0, var4);
         this.compilationCache.postChains.put($$0, Optional.empty());
         this.tryTriggerRecovery(var4);
         return null;
      }
   }

   public void close() {
      this.compilationCache.close();
      this.postChainProjectionMatrixBuffer.close();
   }

   public String getShader(ResourceLocation $$0, ShaderType $$1) {
      return this.compilationCache.getShaderSource($$0, $$1);
   }

   class CompilationCache implements AutoCloseable {
      private final ShaderManager.Configs configs;
      final Map<ResourceLocation, Optional<PostChain>> postChains = new HashMap();
      boolean triggeredRecovery;

      CompilationCache(final ShaderManager.Configs param2) {
         this.configs = $$0;
      }

      @Nullable
      public PostChain getOrLoadPostChain(ResourceLocation $$0, Set<ResourceLocation> $$1) throws ShaderManager.CompilationException {
         Optional<PostChain> $$2 = (Optional)this.postChains.get($$0);
         if ($$2 != null) {
            return (PostChain)$$2.orElse(null);
         } else {
            PostChain $$3 = this.loadPostChain($$0, $$1);
            this.postChains.put($$0, Optional.of($$3));
            return $$3;
         }
      }

      private PostChain loadPostChain(ResourceLocation $$0, Set<ResourceLocation> $$1) throws ShaderManager.CompilationException {
         PostChainConfig $$2 = (PostChainConfig)this.configs.postChains.get($$0);
         if ($$2 == null) {
            throw new ShaderManager.CompilationException("Could not find post chain with id: " + $$0);
         } else {
            return PostChain.load($$2, ShaderManager.this.textureManager, $$1, $$0, ShaderManager.this.postChainProjectionMatrixBuffer);
         }
      }

      public void close() {
         this.postChains.values().forEach($$0 -> $$0.ifPresent(PostChain::close));
         this.postChains.clear();
      }

      public String getShaderSource(ResourceLocation $$0, ShaderType $$1) {
         return (String)this.configs.shaderSources.get(new ShaderManager.ShaderSourceKey($$0, $$1));
      }
   }

   public static class CompilationException extends Exception {
      public CompilationException(String $$0) {
         super($$0);
      }
   }

   public static record Configs(Map<ShaderManager.ShaderSourceKey, String> shaderSources, Map<ResourceLocation, PostChainConfig> postChains) {
      final Map<ShaderManager.ShaderSourceKey, String> shaderSources;
      final Map<ResourceLocation, PostChainConfig> postChains;
      public static final ShaderManager.Configs EMPTY = new ShaderManager.Configs(Map.of(), Map.of());
   }

   static record ShaderSourceKey(ResourceLocation id, ShaderType type) {
      public String toString() {
         return this.id + " (" + this.type + ")";
      }
   }
}
