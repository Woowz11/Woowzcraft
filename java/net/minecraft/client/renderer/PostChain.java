package net.minecraft.client.renderer;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Sets;
import com.google.common.collect.ImmutableList.Builder;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.resource.RenderTargetDescriptor;
import com.mojang.blaze3d.resource.ResourceHandle;
import com.mojang.blaze3d.shaders.UniformType;
import java.lang.runtime.SwitchBootstraps;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;

public class PostChain implements AutoCloseable {
   public static final ResourceLocation MAIN_TARGET_ID = ResourceLocation.withDefaultNamespace("main");
   private final List<PostPass> passes;
   private final Map<ResourceLocation, PostChainConfig.InternalTarget> internalTargets;
   private final Set<ResourceLocation> externalTargets;
   private final Map<ResourceLocation, RenderTarget> persistentTargets = new HashMap();
   private final CachedOrthoProjectionMatrixBuffer projectionMatrixBuffer;

   private PostChain(
      List<PostPass> $$0, Map<ResourceLocation, PostChainConfig.InternalTarget> $$1, Set<ResourceLocation> $$2, CachedOrthoProjectionMatrixBuffer $$3
   ) {
      this.passes = $$0;
      this.internalTargets = $$1;
      this.externalTargets = $$2;
      this.projectionMatrixBuffer = $$3;
   }

   public static PostChain load(
      PostChainConfig $$0, TextureManager $$1, Set<ResourceLocation> $$2, ResourceLocation $$3, CachedOrthoProjectionMatrixBuffer $$4
   ) throws ShaderManager.CompilationException {
      Stream<ResourceLocation> $$5 = $$0.passes().stream().flatMap(PostChainConfig.Pass::referencedTargets);
      Set<ResourceLocation> $$6 = (Set)$$5.filter($$1x -> !$$0.internalTargets().containsKey($$1x)).collect(Collectors.toSet());
      Set<ResourceLocation> $$7 = Sets.<ResourceLocation>difference($$6, $$2);
      if (!$$7.isEmpty()) {
         throw new ShaderManager.CompilationException("Referenced external targets are not available in this context: " + $$7);
      } else {
         Builder<PostPass> $$8 = ImmutableList.builder();

         for(int $$9 = 0; $$9 < $$0.passes().size(); ++$$9) {
            PostChainConfig.Pass $$10 = (PostChainConfig.Pass)$$0.passes().get($$9);
            $$8.add(createPass($$1, $$10, $$3.withSuffix("/" + $$9)));
         }

         return new PostChain($$8.build(), $$0.internalTargets(), $$6, $$4);
      }
   }

   // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
   private static PostPass createPass(TextureManager $$0, PostChainConfig.Pass $$1, ResourceLocation $$2) throws ShaderManager.CompilationException {
      RenderPipeline.Builder $$3 = RenderPipeline.builder(RenderPipelines.POST_PROCESSING_SNIPPET)
         .withFragmentShader($$1.fragmentShaderId())
         .withVertexShader($$1.vertexShaderId())
         .withLocation($$2);

      for(PostChainConfig.Input $$4 : $$1.inputs()) {
         $$3.withSampler($$4.samplerName() + "Sampler");
      }

      $$3.withUniform("SamplerInfo", UniformType.UNIFORM_BUFFER);

      for(String $$5 : $$1.uniforms().keySet()) {
         $$3.withUniform($$5, UniformType.UNIFORM_BUFFER);
      }

      RenderPipeline $$6 = $$3.build();
      List<PostPass.Input> $$7 = new ArrayList();

      for(PostChainConfig.Input $$8 : $$1.inputs()) {
         Objects.requireNonNull($$8);
         byte var9 = 0;
         Throwable var45;
         switch(SwitchBootstraps.typeSwitch<"typeSwitch",PostChainConfig.TextureInput,PostChainConfig.TargetInput>($$8, var9)) {
            case 0:
               PostChainConfig.TextureInput var10 = (PostChainConfig.TextureInput)$$8;
               PostChainConfig.TextureInput var53 = var10;

               try {
                  var54 = var53.samplerName();
               } catch (Throwable var30) {
                  var45 = var30;
                  boolean var66 = false;
                  break;
               }

               String var36 = var54;
               PostChainConfig.TextureInput var55 = var10;

               try {
                  var56 = var55.location();
               } catch (Throwable var29) {
                  var45 = var29;
                  boolean var67 = false;
                  break;
               }

               ResourceLocation var37 = var56;
               PostChainConfig.TextureInput var57 = var10;

               try {
                  var58 = var57.width();
               } catch (Throwable var28) {
                  var45 = var28;
                  boolean var68 = false;
                  break;
               }

               int var38 = var58;
               PostChainConfig.TextureInput var59 = var10;

               try {
                  var60 = var59.height();
               } catch (Throwable var27) {
                  var45 = var27;
                  boolean var69 = false;
                  break;
               }

               int var39 = var60;
               PostChainConfig.TextureInput var61 = var10;

               try {
                  var62 = var61.bilinear();
               } catch (Throwable var26) {
                  var45 = var26;
                  boolean var70 = false;
                  break;
               }

               boolean var40 = var62;
               AbstractTexture $$14 = $$0.getTexture(var37.withPath((UnaryOperator<String>)($$0x -> "textures/effect/" + $$0x + ".png")));
               $$14.setFilter(var40, false);
               $$7.add(new PostPass.TextureInput(var36, $$14, var38, var39));
               continue;
            case 1:
               PostChainConfig.TargetInput $$14 = (PostChainConfig.TargetInput)$$8;
               PostChainConfig.TargetInput var10000 = $$14;

               try {
                  var46 = var10000.samplerName();
               } catch (Throwable var25) {
                  var45 = var25;
                  boolean var10001 = false;
                  break;
               }

               String var21 = var46;
               PostChainConfig.TargetInput var47 = $$14;

               try {
                  var48 = var47.targetId();
               } catch (Throwable var24) {
                  var45 = var24;
                  boolean var63 = false;
                  break;
               }

               ResourceLocation var42 = var48;
               PostChainConfig.TargetInput var49 = $$14;

               try {
                  var50 = var49.useDepthBuffer();
               } catch (Throwable var23) {
                  var45 = var23;
                  boolean var64 = false;
                  break;
               }

               boolean var43 = var50;
               PostChainConfig.TargetInput var51 = $$14;

               try {
                  var52 = var51.bilinear();
               } catch (Throwable var22) {
                  var45 = var22;
                  boolean var65 = false;
                  break;
               }

               boolean var44 = var52;
               $$7.add(new PostPass.TargetInput(var21, var42, var43, var44));
               continue;
            default:
               throw new MatchException(null, null);
         }

         Throwable var35 = var45;
         throw new MatchException(var35.toString(), var35);
      }

      return new PostPass($$6, $$1.outputTarget(), $$1.uniforms(), $$7);
   }

   public void addToFrame(FrameGraphBuilder $$0, int $$1, int $$2, PostChain.TargetBundle $$3) {
      GpuBufferSlice $$4 = this.projectionMatrixBuffer.getBuffer((float)$$1, (float)$$2);
      Map<ResourceLocation, ResourceHandle<RenderTarget>> $$5 = new HashMap(this.internalTargets.size() + this.externalTargets.size());

      for(ResourceLocation $$6 : this.externalTargets) {
         $$5.put($$6, $$3.getOrThrow($$6));
      }

      for(Entry<ResourceLocation, PostChainConfig.InternalTarget> $$7 : this.internalTargets.entrySet()) {
         ResourceLocation $$8 = (ResourceLocation)$$7.getKey();
         PostChainConfig.InternalTarget $$9 = (PostChainConfig.InternalTarget)$$7.getValue();
         RenderTargetDescriptor $$10 = new RenderTargetDescriptor($$9.width().orElse($$1), $$9.height().orElse($$2), true, $$9.clearColor());
         if ($$9.persistent()) {
            RenderTarget $$11 = this.getOrCreatePersistentTarget($$8, $$10);
            $$5.put($$8, $$0.importExternal($$8.toString(), $$11));
         } else {
            $$5.put($$8, $$0.createInternal($$8.toString(), $$10));
         }
      }

      for(PostPass $$12 : this.passes) {
         $$12.addToFrame($$0, $$5, $$4);
      }

      for(ResourceLocation $$13 : this.externalTargets) {
         $$3.replace($$13, (ResourceHandle<RenderTarget>)$$5.get($$13));
      }
   }

   @Deprecated
   public void process(RenderTarget $$0, GraphicsResourceAllocator $$1) {
      FrameGraphBuilder $$2 = new FrameGraphBuilder();
      PostChain.TargetBundle $$3 = PostChain.TargetBundle.of(MAIN_TARGET_ID, $$2.importExternal("main", $$0));
      this.addToFrame($$2, $$0.width, $$0.height, $$3);
      $$2.execute($$1);
   }

   private RenderTarget getOrCreatePersistentTarget(ResourceLocation $$0, RenderTargetDescriptor $$1) {
      RenderTarget $$2 = (RenderTarget)this.persistentTargets.get($$0);
      if ($$2 == null || $$2.width != $$1.width() || $$2.height != $$1.height()) {
         if ($$2 != null) {
            $$2.destroyBuffers();
         }

         $$2 = $$1.allocate();
         $$1.prepare($$2);
         this.persistentTargets.put($$0, $$2);
      }

      return $$2;
   }

   public void close() {
      this.persistentTargets.values().forEach(RenderTarget::destroyBuffers);
      this.persistentTargets.clear();

      for(PostPass $$0 : this.passes) {
         $$0.close();
      }
   }

   public interface TargetBundle {
      static PostChain.TargetBundle of(final ResourceLocation $$0, final ResourceHandle<RenderTarget> $$1) {
         return new PostChain.TargetBundle() {
            private ResourceHandle<RenderTarget> handle = $$1;

            @Override
            public void replace(ResourceLocation $$0x, ResourceHandle<RenderTarget> $$1x) {
               if ($$0.equals($$0)) {
                  this.handle = $$1;
               } else {
                  throw new IllegalArgumentException("No target with id " + $$0);
               }
            }

            @Nullable
            @Override
            public ResourceHandle<RenderTarget> get(ResourceLocation $$0x) {
               return $$0.equals($$0) ? this.handle : null;
            }
         };
      }

      void replace(ResourceLocation var1, ResourceHandle<RenderTarget> var2);

      @Nullable
      ResourceHandle<RenderTarget> get(ResourceLocation var1);

      default ResourceHandle<RenderTarget> getOrThrow(ResourceLocation $$0) {
         ResourceHandle<RenderTarget> $$1 = this.get($$0);
         if ($$1 == null) {
            throw new IllegalArgumentException("Missing target with id " + $$0);
         } else {
            return $$1;
         }
      }
   }
}
