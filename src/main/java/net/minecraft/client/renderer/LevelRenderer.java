package net.minecraft.client.renderer;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.framegraph.FramePass;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.resource.RenderTargetDescriptor;
import com.mojang.blaze3d.resource.ResourceHandle;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.SheetedDecalTextureGenerator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectFunction;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.SortedSet;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.PrioritizeChunkUpdates;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.chunk.ChunkSectionLayerGroup;
import net.minecraft.client.renderer.chunk.ChunkSectionsToRender;
import net.minecraft.client.renderer.chunk.CompiledSectionMesh;
import net.minecraft.client.renderer.chunk.RenderRegionCache;
import net.minecraft.client.renderer.chunk.SectionBuffers;
import net.minecraft.client.renderer.chunk.SectionMesh;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.chunk.TranslucencyPointOfView;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.client.renderer.debug.GameTestBlockHighlightRenderer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.BlockBreakingRenderState;
import net.minecraft.client.renderer.state.BlockOutlineRenderState;
import net.minecraft.client.renderer.state.LevelRenderState;
import net.minecraft.client.renderer.state.ParticlesRenderState;
import net.minecraft.client.renderer.state.SkyRenderState;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.BlockDestructionProgress;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.util.ARGB;
import net.minecraft.util.Brightness;
import net.minecraft.util.Mth;
import net.minecraft.util.VisibleForDebug;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.TickRateManager;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.slf4j.Logger;

public class LevelRenderer implements ResourceManagerReloadListener, AutoCloseable {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final ResourceLocation TRANSPARENCY_POST_CHAIN_ID = ResourceLocation.withDefaultNamespace("transparency");
   private static final ResourceLocation ENTITY_OUTLINE_POST_CHAIN_ID = ResourceLocation.withDefaultNamespace("entity_outline");
   public static final int SECTION_SIZE = 16;
   public static final int HALF_SECTION_SIZE = 8;
   public static final int NEARBY_SECTION_DISTANCE_IN_BLOCKS = 32;
   private static final int MINIMUM_TRANSPARENT_SORT_COUNT = 15;
   private final Minecraft minecraft;
   private final EntityRenderDispatcher entityRenderDispatcher;
   private final BlockEntityRenderDispatcher blockEntityRenderDispatcher;
   private final RenderBuffers renderBuffers;
   private final SkyRenderer skyRenderer = new SkyRenderer();
   private final CloudRenderer cloudRenderer = new CloudRenderer();
   private final WorldBorderRenderer worldBorderRenderer = new WorldBorderRenderer();
   private final WeatherEffectRenderer weatherEffectRenderer = new WeatherEffectRenderer();
   private final ParticlesRenderState particlesRenderState = new ParticlesRenderState();
   public final DebugRenderer debugRenderer = new DebugRenderer();
   public final GameTestBlockHighlightRenderer gameTestBlockHighlightRenderer = new GameTestBlockHighlightRenderer();
   @Nullable
   private ClientLevel level;
   private final SectionOcclusionGraph sectionOcclusionGraph = new SectionOcclusionGraph();
   private final ObjectArrayList<SectionRenderDispatcher.RenderSection> visibleSections = new ObjectArrayList<>(10000);
   private final ObjectArrayList<SectionRenderDispatcher.RenderSection> nearbyVisibleSections = new ObjectArrayList<>(50);
   @Nullable
   private ViewArea viewArea;
   private int ticks;
   private final Int2ObjectMap<BlockDestructionProgress> destroyingBlocks = new Int2ObjectOpenHashMap<>();
   private final Long2ObjectMap<SortedSet<BlockDestructionProgress>> destructionProgress = new Long2ObjectOpenHashMap();
   @Nullable
   private RenderTarget entityOutlineTarget;
   private final LevelTargetBundle targets = new LevelTargetBundle();
   private int lastCameraSectionX = Integer.MIN_VALUE;
   private int lastCameraSectionY = Integer.MIN_VALUE;
   private int lastCameraSectionZ = Integer.MIN_VALUE;
   private double prevCamX = Double.MIN_VALUE;
   private double prevCamY = Double.MIN_VALUE;
   private double prevCamZ = Double.MIN_VALUE;
   private double prevCamRotX = Double.MIN_VALUE;
   private double prevCamRotY = Double.MIN_VALUE;
   @Nullable
   private SectionRenderDispatcher sectionRenderDispatcher;
   private int lastViewDistance = -1;
   private boolean captureFrustum;
   @Nullable
   private Frustum capturedFrustum;
   @Nullable
   private BlockPos lastTranslucentSortBlockPos;
   private int translucencyResortIterationIndex;
   private final LevelRenderState levelRenderState;
   private final SubmitNodeStorage submitNodeStorage;
   private final FeatureRenderDispatcher featureRenderDispatcher;

   public LevelRenderer(
      Minecraft $$0, EntityRenderDispatcher $$1, BlockEntityRenderDispatcher $$2, RenderBuffers $$3, LevelRenderState $$4, FeatureRenderDispatcher $$5
   ) {
      this.minecraft = $$0;
      this.entityRenderDispatcher = $$1;
      this.blockEntityRenderDispatcher = $$2;
      this.renderBuffers = $$3;
      this.submitNodeStorage = $$5.getSubmitNodeStorage();
      this.levelRenderState = $$4;
      this.featureRenderDispatcher = $$5;
   }

   public void close() {
      if (this.entityOutlineTarget != null) {
         this.entityOutlineTarget.destroyBuffers();
      }

      this.skyRenderer.close();
      this.cloudRenderer.close();
   }

   @Override
   public void onResourceManagerReload(ResourceManager $$0) {
      this.initOutline();
      this.skyRenderer.initTextures();
   }

   public void initOutline() {
      if (this.entityOutlineTarget != null) {
         this.entityOutlineTarget.destroyBuffers();
      }

      this.entityOutlineTarget = new TextureTarget("Entity Outline", this.minecraft.getWindow().getWidth(), this.minecraft.getWindow().getHeight(), true);
   }

   @Nullable
   private PostChain getTransparencyChain() {
      if (!Minecraft.useShaderTransparency()) {
         return null;
      } else {
         PostChain $$0 = this.minecraft.getShaderManager().getPostChain(TRANSPARENCY_POST_CHAIN_ID, LevelTargetBundle.SORTING_TARGETS);
         if ($$0 == null) {
            this.minecraft.options.graphicsMode().set(GraphicsStatus.FANCY);
            this.minecraft.options.save();
         }

         return $$0;
      }
   }

   public void doEntityOutline() {
      if (this.shouldShowEntityOutlines()) {
         this.entityOutlineTarget.blitAndBlendToTexture(this.minecraft.getMainRenderTarget().getColorTextureView());
      }
   }

   protected boolean shouldShowEntityOutlines() {
      return !this.minecraft.gameRenderer.isPanoramicMode() && this.entityOutlineTarget != null && this.minecraft.player != null;
   }

   public void setLevel(@Nullable ClientLevel $$0) {
      this.lastCameraSectionX = Integer.MIN_VALUE;
      this.lastCameraSectionY = Integer.MIN_VALUE;
      this.lastCameraSectionZ = Integer.MIN_VALUE;
      this.level = $$0;
      if ($$0 != null) {
         this.allChanged();
      } else {
         this.entityRenderDispatcher.resetCamera();
         if (this.viewArea != null) {
            this.viewArea.releaseAllBuffers();
            this.viewArea = null;
         }

         if (this.sectionRenderDispatcher != null) {
            this.sectionRenderDispatcher.dispose();
         }

         this.sectionRenderDispatcher = null;
         this.sectionOcclusionGraph.waitAndReset(null);
         this.clearVisibleSections();
      }

      this.gameTestBlockHighlightRenderer.clear();
   }

   private void clearVisibleSections() {
      this.visibleSections.clear();
      this.nearbyVisibleSections.clear();
   }

   public void allChanged() {
      if (this.level != null) {
         this.level.clearTintCaches();
         if (this.sectionRenderDispatcher == null) {
            this.sectionRenderDispatcher = new SectionRenderDispatcher(
               this.level,
               this,
               Util.backgroundExecutor(),
               this.renderBuffers,
               this.minecraft.getBlockRenderer(),
               this.minecraft.getBlockEntityRenderDispatcher()
            );
         } else {
            this.sectionRenderDispatcher.setLevel(this.level);
         }

         this.cloudRenderer.markForRebuild();
         ItemBlockRenderTypes.setFancy(Minecraft.useFancyGraphics());
         this.lastViewDistance = this.minecraft.options.getEffectiveRenderDistance();
         if (this.viewArea != null) {
            this.viewArea.releaseAllBuffers();
         }

         this.sectionRenderDispatcher.clearCompileQueue();
         this.viewArea = new ViewArea(this.sectionRenderDispatcher, this.level, this.minecraft.options.getEffectiveRenderDistance(), this);
         this.sectionOcclusionGraph.waitAndReset(this.viewArea);
         this.clearVisibleSections();
         Camera $$0 = this.minecraft.gameRenderer.getMainCamera();
         this.viewArea.repositionCamera(SectionPos.of($$0.getPosition()));
      }
   }

   public void resize(int $$0, int $$1) {
      this.needsUpdate();
      if (this.entityOutlineTarget != null) {
         this.entityOutlineTarget.resize($$0, $$1);
      }
   }

   @Nullable
   public String getSectionStatistics() {
      if (this.viewArea == null) {
         return null;
      } else {
         int $$0 = this.viewArea.sections.length;
         int $$1 = this.countRenderedSections();
         return String.format(
            Locale.ROOT,
            "C: %d/%d %sD: %d, %s",
            $$1,
            $$0,
            this.minecraft.smartCull ? "(s) " : "",
            this.lastViewDistance,
            this.sectionRenderDispatcher == null ? "null" : this.sectionRenderDispatcher.getStats()
         );
      }
   }

   @Nullable
   public SectionRenderDispatcher getSectionRenderDispatcher() {
      return this.sectionRenderDispatcher;
   }

   public double getTotalSections() {
      return this.viewArea == null ? 0.0 : (double)this.viewArea.sections.length;
   }

   public double getLastViewDistance() {
      return (double)this.lastViewDistance;
   }

   public int countRenderedSections() {
      int $$0 = 0;

      for(SectionRenderDispatcher.RenderSection $$1 : this.visibleSections) {
         if ($$1.getSectionMesh().hasRenderableLayers()) {
            ++$$0;
         }
      }

      return $$0;
   }

   @Nullable
   public String getEntityStatistics() {
      return this.level == null
         ? null
         : "E: " + this.levelRenderState.entityRenderStates.size() + "/" + this.level.getEntityCount() + ", SD: " + this.level.getServerSimulationDistance();
   }

   private void cullTerrain(Camera $$0, Frustum $$1, boolean $$2) {
      Vec3 $$3 = $$0.getPosition();
      if (this.minecraft.options.getEffectiveRenderDistance() != this.lastViewDistance) {
         this.allChanged();
      }

      ProfilerFiller $$4 = Profiler.get();
      $$4.push("repositionCamera");
      int $$5 = SectionPos.posToSectionCoord($$3.x());
      int $$6 = SectionPos.posToSectionCoord($$3.y());
      int $$7 = SectionPos.posToSectionCoord($$3.z());
      if (this.lastCameraSectionX != $$5 || this.lastCameraSectionY != $$6 || this.lastCameraSectionZ != $$7) {
         this.lastCameraSectionX = $$5;
         this.lastCameraSectionY = $$6;
         this.lastCameraSectionZ = $$7;
         this.viewArea.repositionCamera(SectionPos.of($$3));
         this.worldBorderRenderer.invalidate();
      }

      this.sectionRenderDispatcher.setCameraPosition($$3);
      double $$8 = Math.floor($$3.x / 8.0);
      double $$9 = Math.floor($$3.y / 8.0);
      double $$10 = Math.floor($$3.z / 8.0);
      if ($$8 != this.prevCamX || $$9 != this.prevCamY || $$10 != this.prevCamZ) {
         this.sectionOcclusionGraph.invalidate();
      }

      this.prevCamX = $$8;
      this.prevCamY = $$9;
      this.prevCamZ = $$10;
      $$4.pop();
      if (this.capturedFrustum == null) {
         boolean $$11 = this.minecraft.smartCull;
         if ($$2 && this.level.getBlockState($$0.getBlockPosition()).isSolidRender()) {
            $$11 = false;
         }

         $$4.push("updateSOG");
         this.sectionOcclusionGraph.update($$11, $$0, $$1, this.visibleSections, this.level.getChunkSource().getLoadedEmptySections());
         $$4.pop();
         double $$12 = Math.floor((double)($$0.getXRot() / 2.0F));
         double $$13 = Math.floor((double)($$0.getYRot() / 2.0F));
         if (this.sectionOcclusionGraph.consumeFrustumUpdate() || $$12 != this.prevCamRotX || $$13 != this.prevCamRotY) {
            $$4.push("applyFrustum");
            this.applyFrustum(offsetFrustum($$1));
            $$4.pop();
            this.prevCamRotX = $$12;
            this.prevCamRotY = $$13;
         }
      }
   }

   public static Frustum offsetFrustum(Frustum $$0) {
      return new Frustum($$0).offsetToFullyIncludeCameraCube(8);
   }

   private void applyFrustum(Frustum $$0) {
      if (!Minecraft.getInstance().isSameThread()) {
         throw new IllegalStateException("applyFrustum called from wrong thread: " + Thread.currentThread().getName());
      } else {
         this.clearVisibleSections();
         this.sectionOcclusionGraph.addSectionsInFrustum($$0, this.visibleSections, this.nearbyVisibleSections);
      }
   }

   public void addRecentlyCompiledSection(SectionRenderDispatcher.RenderSection $$0) {
      this.sectionOcclusionGraph.schedulePropagationFrom($$0);
   }

   private Frustum prepareCullFrustum(Matrix4f $$0, Matrix4f $$1, Vec3 $$2) {
      Frustum $$3;
      if (this.capturedFrustum != null && !this.captureFrustum) {
         $$3 = this.capturedFrustum;
      } else {
         $$3 = new Frustum($$0, $$1);
         $$3.prepare($$2.x(), $$2.y(), $$2.z());
      }

      if (this.captureFrustum) {
         this.capturedFrustum = $$3;
         this.captureFrustum = false;
      }

      return $$3;
   }

   public void renderLevel(
      GraphicsResourceAllocator $$0,
      DeltaTracker $$1,
      boolean $$2,
      Camera $$3,
      Matrix4f $$4,
      Matrix4f $$5,
      Matrix4f $$6,
      GpuBufferSlice $$7,
      Vector4f $$8,
      boolean $$9
   ) {
      float $$10 = $$1.getGameTimeDeltaPartialTick(false);
      this.levelRenderState.reset();
      this.blockEntityRenderDispatcher.prepare($$3);
      this.entityRenderDispatcher.prepare($$3, this.minecraft.crosshairPickEntity);
      final ProfilerFiller $$11 = Profiler.get();
      $$11.push("populateLightUpdates");
      this.level.pollLightUpdates();
      $$11.popPush("runLightUpdates");
      this.level.getChunkSource().getLightEngine().runLightUpdates();
      $$11.popPush("prepareCullFrustum");
      Vec3 $$12 = $$3.getPosition();
      Frustum $$13 = this.prepareCullFrustum($$4, $$6, $$12);
      $$11.popPush("cullTerrain");
      this.cullTerrain($$3, $$13, this.minecraft.player.isSpectator());
      $$11.popPush("compileSections");
      this.compileSections($$3);
      $$11.popPush("extract");
      $$11.push("entities");
      this.extractVisibleEntities($$3, $$13, $$1, this.levelRenderState);
      $$11.popPush("blockEntities");
      this.extractVisibleBlockEntities($$3, $$10, this.levelRenderState);
      $$11.popPush("blockOutline");
      this.extractBlockOutline($$3, this.levelRenderState);
      $$11.popPush("blockBreaking");
      this.extractBlockDestroyAnimation($$3, this.levelRenderState);
      $$11.popPush("weather");
      this.weatherEffectRenderer.extractRenderState(this.level, this.ticks, $$10, $$12, this.levelRenderState.weatherRenderState);
      $$11.popPush("sky");
      this.skyRenderer.extractRenderState(this.level, $$10, $$12, this.levelRenderState.skyRenderState);
      $$11.popPush("border");
      this.worldBorderRenderer
         .extract(
            this.level.getWorldBorder(),
            $$12,
            (double)(this.minecraft.options.getEffectiveRenderDistance() * 16),
            this.levelRenderState.worldBorderRenderState
         );
      $$11.pop();
      $$11.popPush("setupFrameGraph");
      Matrix4fStack $$14 = RenderSystem.getModelViewStack();
      $$14.pushMatrix();
      $$14.mul($$4);
      FrameGraphBuilder $$15 = new FrameGraphBuilder();
      this.targets.main = $$15.importExternal("main", this.minecraft.getMainRenderTarget());
      int $$16 = this.minecraft.getMainRenderTarget().width;
      int $$17 = this.minecraft.getMainRenderTarget().height;
      RenderTargetDescriptor $$18 = new RenderTargetDescriptor($$16, $$17, true, 0);
      PostChain $$19 = this.getTransparencyChain();
      if ($$19 != null) {
         this.targets.translucent = $$15.createInternal("translucent", $$18);
         this.targets.itemEntity = $$15.createInternal("item_entity", $$18);
         this.targets.particles = $$15.createInternal("particles", $$18);
         this.targets.weather = $$15.createInternal("weather", $$18);
         this.targets.clouds = $$15.createInternal("clouds", $$18);
      }

      if (this.entityOutlineTarget != null) {
         this.targets.entityOutline = $$15.importExternal("entity_outline", this.entityOutlineTarget);
      }

      FramePass $$20 = $$15.addPass("clear");
      this.targets.main = $$20.readsAndWrites(this.targets.main);
      $$20.executes(
         () -> {
            RenderTarget $$1xx = this.minecraft.getMainRenderTarget();
            RenderSystem.getDevice()
               .createCommandEncoder()
               .clearColorAndDepthTextures($$1xx.getColorTexture(), ARGB.colorFromFloat(0.0F, $$8.x, $$8.y, $$8.z), $$1xx.getDepthTexture(), 1.0);
         }
      );
      if ($$9) {
         this.addSkyPass($$15, $$3, $$7);
      }

      this.addMainPass($$15, $$13, $$4, $$7, $$2, this.levelRenderState, $$1, $$11);
      PostChain $$21 = this.minecraft.getShaderManager().getPostChain(ENTITY_OUTLINE_POST_CHAIN_ID, LevelTargetBundle.OUTLINE_TARGETS);
      if (this.levelRenderState.haveGlowingEntities && $$21 != null) {
         $$21.addToFrame($$15, $$16, $$17, this.targets);
      }

      this.minecraft.particleEngine.extract(this.particlesRenderState, new Frustum($$13).offset(-3.0F), $$3, $$10);
      this.addParticlesPass($$15, $$7);
      CloudStatus $$22 = this.minecraft.options.getCloudsType();
      if ($$22 != CloudStatus.OFF) {
         Optional<Integer> $$23 = this.level.dimensionType().cloudHeight();
         if ($$23.isPresent()) {
            float $$24 = (float)this.ticks + $$10;
            int $$25 = this.level.getCloudColor($$10);
            this.addCloudsPass($$15, $$22, this.levelRenderState.cameraRenderState.pos, $$24, $$25, (float)((Integer)$$23.get()).intValue() + 0.33F);
         }
      }

      this.addWeatherPass($$15, this.levelRenderState.cameraRenderState.pos, $$7);
      if ($$19 != null) {
         $$19.addToFrame($$15, $$16, $$17, this.targets);
      }

      this.addLateDebugPass($$15, this.levelRenderState.cameraRenderState.pos, $$7, $$13);
      $$11.popPush("executeFrameGraph");
      $$15.execute($$0, new FrameGraphBuilder.Inspector(this) {
         @Override
         public void beforeExecutePass(String $$0) {
            $$11.push($$0);
         }

         @Override
         public void afterExecutePass(String $$0) {
            $$11.pop();
         }
      });
      this.targets.clear();
      $$14.popMatrix();
      $$11.pop();
   }

   private void addMainPass(
      FrameGraphBuilder $$0, Frustum $$1, Matrix4f $$2, GpuBufferSlice $$3, boolean $$4, LevelRenderState $$5, DeltaTracker $$6, ProfilerFiller $$7
   ) {
      FramePass $$8 = $$0.addPass("main");
      this.targets.main = $$8.readsAndWrites(this.targets.main);
      if (this.targets.translucent != null) {
         this.targets.translucent = $$8.readsAndWrites(this.targets.translucent);
      }

      if (this.targets.itemEntity != null) {
         this.targets.itemEntity = $$8.readsAndWrites(this.targets.itemEntity);
      }

      if (this.targets.weather != null) {
         this.targets.weather = $$8.readsAndWrites(this.targets.weather);
      }

      if ($$5.haveGlowingEntities && this.targets.entityOutline != null) {
         this.targets.entityOutline = $$8.readsAndWrites(this.targets.entityOutline);
      }

      ResourceHandle<RenderTarget> $$9 = this.targets.main;
      ResourceHandle<RenderTarget> $$10 = this.targets.translucent;
      ResourceHandle<RenderTarget> $$11 = this.targets.itemEntity;
      ResourceHandle<RenderTarget> $$12 = this.targets.entityOutline;
      $$8.executes(() -> {
         RenderSystem.setShaderFog($$3);
         Vec3 $$10xx = $$5.cameraRenderState.pos;
         double $$11xx = $$10xx.x();
         double $$12xx = $$10xx.y();
         double $$13 = $$10xx.z();
         $$7.push("terrain");
         ChunkSectionsToRender $$14 = this.prepareChunkRenders($$2, $$11xx, $$12xx, $$13);
         $$14.renderGroup(ChunkSectionLayerGroup.OPAQUE);
         this.minecraft.gameRenderer.getLighting().setupFor(Lighting.Entry.LEVEL);
         if ($$11 != null) {
            $$11.get().copyDepthFrom(this.minecraft.getMainRenderTarget());
         }

         if (this.shouldShowEntityOutlines() && $$12 != null) {
            RenderTarget $$15 = $$12.get();
            RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures($$15.getColorTexture(), 0, $$15.getDepthTexture(), 1.0);
         }

         PoseStack $$16 = new PoseStack();
         MultiBufferSource.BufferSource $$17 = this.renderBuffers.bufferSource();
         MultiBufferSource.BufferSource $$18 = this.renderBuffers.crumblingBufferSource();
         $$7.popPush("submitEntities");
         this.submitEntities($$16, $$5, this.submitNodeStorage);
         $$7.popPush("submitBlockEntities");
         this.submitBlockEntities($$16, $$5, this.submitNodeStorage);
         $$7.popPush("renderFeatures");
         this.featureRenderDispatcher.renderAllFeatures();
         $$17.endLastBatch();
         this.checkPoseStack($$16);
         $$17.endBatch(RenderType.solid());
         $$17.endBatch(RenderType.endPortal());
         $$17.endBatch(RenderType.endGateway());
         $$17.endBatch(Sheets.solidBlockSheet());
         $$17.endBatch(Sheets.cutoutBlockSheet());
         $$17.endBatch(Sheets.bedSheet());
         $$17.endBatch(Sheets.shulkerBoxSheet());
         $$17.endBatch(Sheets.signSheet());
         $$17.endBatch(Sheets.hangingSignSheet());
         $$17.endBatch(Sheets.chestSheet());
         this.renderBuffers.outlineBufferSource().endOutlineBatch();
         if ($$4) {
            this.renderBlockOutline($$17, $$16, false, $$5);
         }

         $$7.popPush("debug");
         this.debugRenderer.render($$16, $$1, $$17, $$11xx, $$12xx, $$13, false);
         $$17.endLastBatch();
         $$7.pop();
         this.gameTestBlockHighlightRenderer.render($$16, $$17);
         $$17.endLastBatch();
         this.checkPoseStack($$16);
         $$17.endBatch(Sheets.translucentItemSheet());
         $$17.endBatch(Sheets.bannerSheet());
         $$17.endBatch(Sheets.shieldSheet());
         $$17.endBatch(RenderType.armorEntityGlint());
         $$17.endBatch(RenderType.glint());
         $$17.endBatch(RenderType.glintTranslucent());
         $$17.endBatch(RenderType.entityGlint());
         $$7.push("destroyProgress");
         this.renderBlockDestroyAnimation($$16, $$18, $$5);
         $$18.endBatch();
         $$7.pop();
         this.checkPoseStack($$16);
         $$17.endBatch(RenderType.waterMask());
         $$17.endBatch();
         if ($$10 != null) {
            $$10.get().copyDepthFrom($$9.get());
         }

         $$7.push("translucent");
         $$14.renderGroup(ChunkSectionLayerGroup.TRANSLUCENT);
         $$7.popPush("string");
         $$14.renderGroup(ChunkSectionLayerGroup.TRIPWIRE);
         if ($$4) {
            this.renderBlockOutline($$17, $$16, true, $$5);
         }

         $$17.endBatch();
         $$7.pop();
      });
   }

   private void addParticlesPass(FrameGraphBuilder $$0, GpuBufferSlice $$1) {
      FramePass $$2 = $$0.addPass("particles");
      if (this.targets.particles != null) {
         this.targets.particles = $$2.readsAndWrites(this.targets.particles);
         $$2.reads(this.targets.main);
      } else {
         this.targets.main = $$2.readsAndWrites(this.targets.main);
      }

      ResourceHandle<RenderTarget> $$3 = this.targets.main;
      ResourceHandle<RenderTarget> $$4 = this.targets.particles;
      $$2.executes(() -> {
         RenderSystem.setShaderFog($$1);
         if ($$4 != null) {
            $$4.get().copyDepthFrom($$3.get());
         }

         this.particlesRenderState.submit(this.submitNodeStorage, this.levelRenderState.cameraRenderState);
         this.featureRenderDispatcher.renderAllFeatures();
         this.particlesRenderState.reset();
      });
   }

   private void addCloudsPass(FrameGraphBuilder $$0, CloudStatus $$1, Vec3 $$2, float $$3, int $$4, float $$5) {
      FramePass $$6 = $$0.addPass("clouds");
      if (this.targets.clouds != null) {
         this.targets.clouds = $$6.readsAndWrites(this.targets.clouds);
      } else {
         this.targets.main = $$6.readsAndWrites(this.targets.main);
      }

      $$6.executes(() -> this.cloudRenderer.render($$4, $$1, $$5, $$2, $$3));
   }

   private void addWeatherPass(FrameGraphBuilder $$0, Vec3 $$1, GpuBufferSlice $$2) {
      int $$3 = this.minecraft.options.getEffectiveRenderDistance() * 16;
      float $$4 = this.minecraft.gameRenderer.getDepthFar();
      FramePass $$5 = $$0.addPass("weather");
      if (this.targets.weather != null) {
         this.targets.weather = $$5.readsAndWrites(this.targets.weather);
      } else {
         this.targets.main = $$5.readsAndWrites(this.targets.main);
      }

      $$5.executes(() -> {
         RenderSystem.setShaderFog($$2);
         MultiBufferSource.BufferSource $$4xx = this.renderBuffers.bufferSource();
         this.weatherEffectRenderer.render($$4xx, $$1, this.levelRenderState.weatherRenderState);
         this.worldBorderRenderer.render(this.levelRenderState.worldBorderRenderState, $$1, (double)$$3, (double)$$4);
         $$4xx.endBatch();
      });
   }

   private void addLateDebugPass(FrameGraphBuilder $$0, Vec3 $$1, GpuBufferSlice $$2, Frustum $$3) {
      FramePass $$4 = $$0.addPass("late_debug");
      this.targets.main = $$4.readsAndWrites(this.targets.main);
      if (this.targets.itemEntity != null) {
         this.targets.itemEntity = $$4.readsAndWrites(this.targets.itemEntity);
      }

      ResourceHandle<RenderTarget> $$5 = this.targets.main;
      $$4.executes(() -> {
         RenderSystem.setShaderFog($$2);
         PoseStack $$4xx = new PoseStack();
         MultiBufferSource.BufferSource $$5xx = this.renderBuffers.bufferSource();
         RenderSystem.outputColorTextureOverride = $$5.get().getColorTextureView();
         RenderSystem.outputDepthTextureOverride = $$5.get().getDepthTextureView();
         this.debugRenderer.render($$4xx, $$3, $$5xx, $$1.x, $$1.y, $$1.z, true);
         $$5xx.endLastBatch();
         RenderSystem.outputColorTextureOverride = null;
         RenderSystem.outputDepthTextureOverride = null;
         this.checkPoseStack($$4xx);
      });
   }

   private void extractVisibleEntities(Camera $$0, Frustum $$1, DeltaTracker $$2, LevelRenderState $$3) {
      Vec3 $$4 = $$0.getPosition();
      double $$5 = $$4.x();
      double $$6 = $$4.y();
      double $$7 = $$4.z();
      TickRateManager $$8 = this.minecraft.level.tickRateManager();
      boolean $$9 = this.shouldShowEntityOutlines();
      Entity.setViewScale(
         Mth.clamp((double)this.minecraft.options.getEffectiveRenderDistance() / 8.0, 1.0, 2.5) * this.minecraft.options.entityDistanceScaling().get()
      );

      for(Entity $$10 : this.level.entitiesForRendering()) {
         if (this.entityRenderDispatcher.shouldRender($$10, $$1, $$5, $$6, $$7) || $$10.hasIndirectPassenger(this.minecraft.player)) {
            BlockPos $$11 = $$10.blockPosition();
            if ((this.level.isOutsideBuildHeight($$11.getY()) || this.isSectionCompiled($$11))
               && ($$10 != $$0.getEntity() || $$0.isDetached() || $$0.getEntity() instanceof LivingEntity && ((LivingEntity)$$0.getEntity()).isSleeping())
               && (!($$10 instanceof LocalPlayer) || $$0.getEntity() == $$10)) {
               if ($$10.tickCount == 0) {
                  $$10.xOld = $$10.getX();
                  $$10.yOld = $$10.getY();
                  $$10.zOld = $$10.getZ();
               }

               float $$12 = $$2.getGameTimeDeltaPartialTick(!$$8.isEntityFrozen($$10));
               EntityRenderState $$13 = this.extractEntity($$10, $$12);
               $$3.entityRenderStates.add($$13);
               if ($$13.appearsGlowing() && $$9) {
                  $$3.haveGlowingEntities = true;
               }
            }
         }
      }
   }

   private void submitEntities(PoseStack $$0, LevelRenderState $$1, SubmitNodeCollector $$2) {
      Vec3 $$3 = $$1.cameraRenderState.pos;
      double $$4 = $$3.x();
      double $$5 = $$3.y();
      double $$6 = $$3.z();

      for(EntityRenderState $$7 : $$1.entityRenderStates) {
         if (!$$1.haveGlowingEntities) {
            $$7.outlineColor = 0;
         }

         this.entityRenderDispatcher.submit($$7, $$1.cameraRenderState, $$7.x - $$4, $$7.y - $$5, $$7.z - $$6, $$0, $$2);
      }
   }

   private void extractVisibleBlockEntities(Camera $$0, float $$1, LevelRenderState $$2) {
      Vec3 $$3 = $$0.getPosition();
      double $$4 = $$3.x();
      double $$5 = $$3.y();
      double $$6 = $$3.z();
      PoseStack $$7 = new PoseStack();

      for(SectionRenderDispatcher.RenderSection $$8 : this.visibleSections) {
         List<BlockEntity> $$9 = $$8.getSectionMesh().getRenderableBlockEntities();
         if (!$$9.isEmpty()) {
            for(BlockEntity $$10 : $$9) {
               BlockPos $$11 = $$10.getBlockPos();
               SortedSet<BlockDestructionProgress> $$12 = (SortedSet)this.destructionProgress.get($$11.asLong());
               ModelFeatureRenderer.CrumblingOverlay $$14;
               if ($$12 != null && !$$12.isEmpty()) {
                  $$7.pushPose();
                  $$7.translate((double)$$11.getX() - $$4, (double)$$11.getY() - $$5, (double)$$11.getZ() - $$6);
                  $$14 = new ModelFeatureRenderer.CrumblingOverlay(((BlockDestructionProgress)$$12.last()).getProgress(), $$7.last());
                  $$7.popPose();
               } else {
                  $$14 = null;
               }

               BlockEntityRenderState $$15 = this.blockEntityRenderDispatcher.tryExtractRenderState($$10, $$1, $$14);
               if ($$15 != null) {
                  $$2.blockEntityRenderStates.add($$15);
               }
            }
         }
      }

      Iterator<BlockEntity> $$16 = this.level.getGloballyRenderedBlockEntities().iterator();

      while($$16.hasNext()) {
         BlockEntity $$17 = (BlockEntity)$$16.next();
         if ($$17.isRemoved()) {
            $$16.remove();
         } else {
            BlockEntityRenderState $$18 = this.blockEntityRenderDispatcher.tryExtractRenderState($$17, $$1, null);
            if ($$18 != null) {
               $$2.blockEntityRenderStates.add($$18);
            }
         }
      }
   }

   private void submitBlockEntities(PoseStack $$0, LevelRenderState $$1, SubmitNodeStorage $$2) {
      Vec3 $$3 = $$1.cameraRenderState.pos;
      double $$4 = $$3.x();
      double $$5 = $$3.y();
      double $$6 = $$3.z();

      for(BlockEntityRenderState $$7 : $$1.blockEntityRenderStates) {
         BlockPos $$8 = $$7.blockPos;
         $$0.pushPose();
         $$0.translate((double)$$8.getX() - $$4, (double)$$8.getY() - $$5, (double)$$8.getZ() - $$6);
         this.blockEntityRenderDispatcher.submit($$7, $$0, $$2, $$1.cameraRenderState);
         $$0.popPose();
      }
   }

   private void extractBlockDestroyAnimation(Camera $$0, LevelRenderState $$1) {
      Vec3 $$2 = $$0.getPosition();
      double $$3 = $$2.x();
      double $$4 = $$2.y();
      double $$5 = $$2.z();
      $$1.blockBreakingRenderStates.clear();

      for(Entry<SortedSet<BlockDestructionProgress>> $$6 : this.destructionProgress.long2ObjectEntrySet()) {
         BlockPos $$7 = BlockPos.of($$6.getLongKey());
         if (!($$7.distToCenterSqr($$3, $$4, $$5) > 1024.0)) {
            SortedSet<BlockDestructionProgress> $$8 = (SortedSet)$$6.getValue();
            if ($$8 != null && !$$8.isEmpty()) {
               int $$9 = ((BlockDestructionProgress)$$8.last()).getProgress();
               $$1.blockBreakingRenderStates.add(new BlockBreakingRenderState(this.level, $$7, $$9));
            }
         }
      }
   }

   private void renderBlockDestroyAnimation(PoseStack $$0, MultiBufferSource.BufferSource $$1, LevelRenderState $$2) {
      Vec3 $$3 = $$2.cameraRenderState.pos;
      double $$4 = $$3.x();
      double $$5 = $$3.y();
      double $$6 = $$3.z();

      for(BlockBreakingRenderState $$7 : $$2.blockBreakingRenderStates) {
         $$0.pushPose();
         BlockPos $$8 = $$7.blockPos;
         $$0.translate((double)$$8.getX() - $$4, (double)$$8.getY() - $$5, (double)$$8.getZ() - $$6);
         PoseStack.Pose $$9 = $$0.last();
         VertexConsumer $$10 = new SheetedDecalTextureGenerator($$1.getBuffer((RenderType)ModelBakery.DESTROY_TYPES.get($$7.progress)), $$9, 1.0F);
         this.minecraft.getBlockRenderer().renderBreakingTexture($$7.blockState, $$8, $$7, $$0, $$10);
         $$0.popPose();
      }
   }

   private void extractBlockOutline(Camera $$0, LevelRenderState $$1) {
      $$1.blockOutlineRenderState = null;
      HitResult $$4 = this.minecraft.hitResult;
      if ($$4 instanceof BlockHitResult $$2) {
         if ($$2.getType() != HitResult.Type.MISS) {
            BlockPos $$4x = $$2.getBlockPos();
            BlockState $$5 = this.level.getBlockState($$4x);
            if (!$$5.isAir() && this.level.getWorldBorder().isWithinBounds($$4x)) {
               boolean $$6 = ItemBlockRenderTypes.getChunkRenderType($$5).sortOnUpload();
               boolean $$7 = this.minecraft.options.highContrastBlockOutline().get();
               CollisionContext $$8 = CollisionContext.of($$0.getEntity());
               VoxelShape $$9 = $$5.getShape(this.level, $$4x, $$8);
               if (SharedConstants.DEBUG_SHAPES) {
                  VoxelShape $$10 = $$5.getCollisionShape(this.level, $$4x, $$8);
                  VoxelShape $$11 = $$5.getOcclusionShape();
                  VoxelShape $$12 = $$5.getInteractionShape(this.level, $$4x);
                  $$1.blockOutlineRenderState = new BlockOutlineRenderState($$4x, $$6, $$7, $$9, $$10, $$11, $$12);
               } else {
                  $$1.blockOutlineRenderState = new BlockOutlineRenderState($$4x, $$6, $$7, $$9);
               }
            }
         }
      }
   }

   private void renderBlockOutline(MultiBufferSource.BufferSource $$0, PoseStack $$1, boolean $$2, LevelRenderState $$3) {
      BlockOutlineRenderState $$4 = $$3.blockOutlineRenderState;
      if ($$4 != null) {
         if ($$4.isTranslucent() == $$2) {
            Vec3 $$5 = $$3.cameraRenderState.pos;
            if ($$4.highContrast()) {
               VertexConsumer $$6 = $$0.getBuffer(RenderType.secondaryBlockOutline());
               this.renderHitOutline($$1, $$6, $$5.x, $$5.y, $$5.z, $$4, -16777216);
            }

            VertexConsumer $$7 = $$0.getBuffer(RenderType.lines());
            int $$8 = $$4.highContrast() ? -11010079 : ARGB.color(102, -16777216);
            this.renderHitOutline($$1, $$7, $$5.x, $$5.y, $$5.z, $$4, $$8);
            $$0.endLastBatch();
         }
      }
   }

   private void checkPoseStack(PoseStack $$0) {
      if (!$$0.isEmpty()) {
         throw new IllegalStateException("Pose stack not empty");
      }
   }

   private EntityRenderState extractEntity(Entity $$0, float $$1) {
      return this.entityRenderDispatcher.extractEntity($$0, $$1);
   }

   private void scheduleTranslucentSectionResort(Vec3 $$0) {
      if (!this.visibleSections.isEmpty()) {
         BlockPos $$1 = BlockPos.containing($$0);
         boolean $$2 = !$$1.equals(this.lastTranslucentSortBlockPos);
         TranslucencyPointOfView $$3 = new TranslucencyPointOfView();

         for(SectionRenderDispatcher.RenderSection $$4 : this.nearbyVisibleSections) {
            this.scheduleResort($$4, $$3, $$0, $$2, true);
         }

         this.translucencyResortIterationIndex %= this.visibleSections.size();
         int $$5 = Math.max(this.visibleSections.size() / 8, 15);

         while($$5-- > 0) {
            int $$6 = this.translucencyResortIterationIndex++ % this.visibleSections.size();
            this.scheduleResort(this.visibleSections.get($$6), $$3, $$0, $$2, false);
         }

         this.lastTranslucentSortBlockPos = $$1;
      }
   }

   private void scheduleResort(SectionRenderDispatcher.RenderSection $$0, TranslucencyPointOfView $$1, Vec3 $$2, boolean $$3, boolean $$4) {
      $$1.set($$2, $$0.getSectionNode());
      boolean $$5 = $$0.getSectionMesh().isDifferentPointOfView($$1);
      boolean $$6 = $$3 && ($$1.isAxisAligned() || $$4);
      if (($$6 || $$5) && !$$0.transparencyResortingScheduled() && $$0.hasTranslucentGeometry()) {
         $$0.resortTransparency(this.sectionRenderDispatcher);
      }
   }

   private ChunkSectionsToRender prepareChunkRenders(Matrix4fc $$0, double $$1, double $$2, double $$3) {
      ObjectListIterator<SectionRenderDispatcher.RenderSection> $$4 = this.visibleSections.listIterator(0);
      EnumMap<ChunkSectionLayer, List<RenderPass.Draw<GpuBufferSlice[]>>> $$5 = new EnumMap(ChunkSectionLayer.class);
      int $$6 = 0;

      for(ChunkSectionLayer $$7 : ChunkSectionLayer.values()) {
         $$5.put($$7, new ArrayList());
      }

      List<DynamicUniforms.Transform> $$8 = new ArrayList();
      Vector4f $$9 = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
      Matrix4f $$10 = new Matrix4f();

      while($$4.hasNext()) {
         SectionRenderDispatcher.RenderSection $$11 = (SectionRenderDispatcher.RenderSection)$$4.next();
         SectionMesh $$12 = $$11.getSectionMesh();

         for(ChunkSectionLayer $$13 : ChunkSectionLayer.values()) {
            SectionBuffers $$14 = $$12.getBuffers($$13);
            if ($$14 != null) {
               GpuBuffer $$15;
               VertexFormat.IndexType $$16;
               if ($$14.getIndexBuffer() == null) {
                  if ($$14.getIndexCount() > $$6) {
                     $$6 = $$14.getIndexCount();
                  }

                  $$15 = null;
                  $$16 = null;
               } else {
                  $$15 = $$14.getIndexBuffer();
                  $$16 = $$14.getIndexType();
               }

               BlockPos $$19 = $$11.getRenderOrigin();
               int $$20 = $$8.size();
               $$8.add(
                  new DynamicUniforms.Transform(
                     $$0,
                     $$9,
                     new Vector3f((float)((double)$$19.getX() - $$1), (float)((double)$$19.getY() - $$2), (float)((double)$$19.getZ() - $$3)),
                     $$10,
                     1.0F
                  )
               );
               ((List)$$5.get($$13))
                  .add(
                     new RenderPass.Draw(
                        0, $$14.getVertexBuffer(), $$15, $$16, 0, $$14.getIndexCount(), ($$1x, $$2x) -> $$2x.upload("DynamicTransforms", $$1x[$$20])
                     )
                  );
            }
         }
      }

      GpuBufferSlice[] $$21 = RenderSystem.getDynamicUniforms().writeTransforms((DynamicUniforms.Transform[])$$8.toArray(new DynamicUniforms.Transform[0]));
      return new ChunkSectionsToRender($$5, $$6, $$21);
   }

   public void endFrame() {
      this.cloudRenderer.endFrame();
   }

   public void captureFrustum() {
      this.captureFrustum = true;
   }

   public void killFrustum() {
      this.capturedFrustum = null;
   }

   public void tick(Camera $$0) {
      if (this.level.tickRateManager().runsNormally()) {
         ++this.ticks;
      }

      this.weatherEffectRenderer.tickRainParticles(this.level, $$0, this.ticks, this.minecraft.options.particles().get());
      this.removeBlockBreakingProgress();
   }

   private void removeBlockBreakingProgress() {
      if (this.ticks % 20 == 0) {
         Iterator<BlockDestructionProgress> $$0 = this.destroyingBlocks.values().iterator();

         while($$0.hasNext()) {
            BlockDestructionProgress $$1 = (BlockDestructionProgress)$$0.next();
            int $$2 = $$1.getUpdatedRenderTick();
            if (this.ticks - $$2 > 400) {
               $$0.remove();
               this.removeProgress($$1);
            }
         }
      }
   }

   private void removeProgress(BlockDestructionProgress $$0) {
      long $$1 = $$0.getPos().asLong();
      Set<BlockDestructionProgress> $$2 = (Set)this.destructionProgress.get($$1);
      $$2.remove($$0);
      if ($$2.isEmpty()) {
         this.destructionProgress.remove($$1);
      }
   }

   private void addSkyPass(FrameGraphBuilder $$0, Camera $$1, GpuBufferSlice $$2) {
      FogType $$3 = $$1.getFluidInCamera();
      if ($$3 != FogType.POWDER_SNOW && $$3 != FogType.LAVA && !this.doesMobEffectBlockSky($$1)) {
         SkyRenderState $$4 = this.levelRenderState.skyRenderState;
         if ($$4.skyType != DimensionSpecialEffects.SkyType.NONE) {
            FramePass $$5 = $$0.addPass("sky");
            this.targets.main = $$5.readsAndWrites(this.targets.main);
            $$5.executes(() -> {
               RenderSystem.setShaderFog($$2);
               if ($$4.skyType == DimensionSpecialEffects.SkyType.END) {
                  this.skyRenderer.renderEndSky();
                  if ($$4.endFlashIntensity > 1.0E-5F) {
                     PoseStack $$2xx = new PoseStack();
                     this.skyRenderer.renderEndFlash($$2xx, $$4.endFlashIntensity, $$4.endFlashXAngle, $$4.endFlashYAngle);
                  }
               } else {
                  PoseStack $$3xx = new PoseStack();
                  float $$4xx = ARGB.redFloat($$4.skyColor);
                  float $$5xx = ARGB.greenFloat($$4.skyColor);
                  float $$6 = ARGB.blueFloat($$4.skyColor);
                  this.skyRenderer.renderSkyDisc($$4xx, $$5xx, $$6);
                  if ($$4.isSunriseOrSunset) {
                     this.skyRenderer.renderSunriseAndSunset($$3xx, $$4.sunAngle, $$4.sunriseAndSunsetColor);
                  }

                  this.skyRenderer.renderSunMoonAndStars($$3xx, $$4.timeOfDay, $$4.moonPhase, $$4.rainBrightness, $$4.starBrightness);
                  if ($$4.shouldRenderDarkDisc) {
                     this.skyRenderer.renderDarkDisc();
                  }
               }
            });
         }
      }
   }

   private boolean doesMobEffectBlockSky(Camera $$0) {
      Entity var3 = $$0.getEntity();
      if (!(var3 instanceof LivingEntity)) {
         return false;
      } else {
         LivingEntity $$1 = (LivingEntity)var3;
         return $$1.hasEffect(MobEffects.BLINDNESS) || $$1.hasEffect(MobEffects.DARKNESS);
      }
   }

   private void compileSections(Camera $$0) {
      ProfilerFiller $$1 = Profiler.get();
      $$1.push("populateSectionsToCompile");
      RenderRegionCache $$2 = new RenderRegionCache();
      BlockPos $$3 = $$0.getBlockPosition();
      List<SectionRenderDispatcher.RenderSection> $$4 = Lists.<SectionRenderDispatcher.RenderSection>newArrayList();

      for(SectionRenderDispatcher.RenderSection $$5 : this.visibleSections) {
         if ($$5.isDirty() && ($$5.getSectionMesh() != CompiledSectionMesh.UNCOMPILED || $$5.hasAllNeighbors())) {
            boolean $$6 = false;
            if (this.minecraft.options.prioritizeChunkUpdates().get() == PrioritizeChunkUpdates.NEARBY) {
               BlockPos $$7 = SectionPos.of($$5.getSectionNode()).center();
               $$6 = $$7.distSqr($$3) < 768.0 || $$5.isDirtyFromPlayer();
            } else if (this.minecraft.options.prioritizeChunkUpdates().get() == PrioritizeChunkUpdates.PLAYER_AFFECTED) {
               $$6 = $$5.isDirtyFromPlayer();
            }

            if ($$6) {
               $$1.push("compileSectionSynchronously");
               this.sectionRenderDispatcher.rebuildSectionSync($$5, $$2);
               $$5.setNotDirty();
               $$1.pop();
            } else {
               $$4.add($$5);
            }
         }
      }

      $$1.popPush("uploadSectionMeshes");
      this.sectionRenderDispatcher.uploadAllPendingUploads();
      $$1.popPush("scheduleAsyncCompile");

      for(SectionRenderDispatcher.RenderSection $$8 : $$4) {
         $$8.rebuildSectionAsync($$2);
         $$8.setNotDirty();
      }

      $$1.popPush("scheduleTranslucentResort");
      this.scheduleTranslucentSectionResort($$0.getPosition());
      $$1.pop();
   }

   private void renderHitOutline(PoseStack $$0, VertexConsumer $$1, double $$2, double $$3, double $$4, BlockOutlineRenderState $$5, int $$6) {
      BlockPos $$7 = $$5.pos();
      if (SharedConstants.DEBUG_SHAPES) {
         ShapeRenderer.renderShape(
            $$0, $$1, $$5.shape(), (double)$$7.getX() - $$2, (double)$$7.getY() - $$3, (double)$$7.getZ() - $$4, ARGB.colorFromFloat(1.0F, 1.0F, 1.0F, 1.0F)
         );
         if ($$5.collisionShape() != null) {
            ShapeRenderer.renderShape(
               $$0,
               $$1,
               $$5.collisionShape(),
               (double)$$7.getX() - $$2,
               (double)$$7.getY() - $$3,
               (double)$$7.getZ() - $$4,
               ARGB.colorFromFloat(0.4F, 0.0F, 0.0F, 0.0F)
            );
         }

         if ($$5.occlusionShape() != null) {
            ShapeRenderer.renderShape(
               $$0,
               $$1,
               $$5.occlusionShape(),
               (double)$$7.getX() - $$2,
               (double)$$7.getY() - $$3,
               (double)$$7.getZ() - $$4,
               ARGB.colorFromFloat(0.4F, 0.0F, 1.0F, 0.0F)
            );
         }

         if ($$5.interactionShape() != null) {
            ShapeRenderer.renderShape(
               $$0,
               $$1,
               $$5.interactionShape(),
               (double)$$7.getX() - $$2,
               (double)$$7.getY() - $$3,
               (double)$$7.getZ() - $$4,
               ARGB.colorFromFloat(0.4F, 0.0F, 0.0F, 1.0F)
            );
         }
      } else {
         ShapeRenderer.renderShape($$0, $$1, $$5.shape(), (double)$$7.getX() - $$2, (double)$$7.getY() - $$3, (double)$$7.getZ() - $$4, $$6);
      }
   }

   public void blockChanged(BlockGetter $$0, BlockPos $$1, BlockState $$2, BlockState $$3, int $$4) {
      this.setBlockDirty($$1, ($$4 & 8) != 0);
   }

   private void setBlockDirty(BlockPos $$0, boolean $$1) {
      for(int $$2 = $$0.getZ() - 1; $$2 <= $$0.getZ() + 1; ++$$2) {
         for(int $$3 = $$0.getX() - 1; $$3 <= $$0.getX() + 1; ++$$3) {
            for(int $$4 = $$0.getY() - 1; $$4 <= $$0.getY() + 1; ++$$4) {
               this.setSectionDirty(SectionPos.blockToSectionCoord($$3), SectionPos.blockToSectionCoord($$4), SectionPos.blockToSectionCoord($$2), $$1);
            }
         }
      }
   }

   public void setBlocksDirty(int $$0, int $$1, int $$2, int $$3, int $$4, int $$5) {
      for(int $$6 = $$2 - 1; $$6 <= $$5 + 1; ++$$6) {
         for(int $$7 = $$0 - 1; $$7 <= $$3 + 1; ++$$7) {
            for(int $$8 = $$1 - 1; $$8 <= $$4 + 1; ++$$8) {
               this.setSectionDirty(SectionPos.blockToSectionCoord($$7), SectionPos.blockToSectionCoord($$8), SectionPos.blockToSectionCoord($$6));
            }
         }
      }
   }

   public void setBlockDirty(BlockPos $$0, BlockState $$1, BlockState $$2) {
      if (this.minecraft.getModelManager().requiresRender($$1, $$2)) {
         this.setBlocksDirty($$0.getX(), $$0.getY(), $$0.getZ(), $$0.getX(), $$0.getY(), $$0.getZ());
      }
   }

   public void setSectionDirtyWithNeighbors(int $$0, int $$1, int $$2) {
      this.setSectionRangeDirty($$0 - 1, $$1 - 1, $$2 - 1, $$0 + 1, $$1 + 1, $$2 + 1);
   }

   public void setSectionRangeDirty(int $$0, int $$1, int $$2, int $$3, int $$4, int $$5) {
      for(int $$6 = $$2; $$6 <= $$5; ++$$6) {
         for(int $$7 = $$0; $$7 <= $$3; ++$$7) {
            for(int $$8 = $$1; $$8 <= $$4; ++$$8) {
               this.setSectionDirty($$7, $$8, $$6);
            }
         }
      }
   }

   public void setSectionDirty(int $$0, int $$1, int $$2) {
      this.setSectionDirty($$0, $$1, $$2, false);
   }

   private void setSectionDirty(int $$0, int $$1, int $$2, boolean $$3) {
      this.viewArea.setDirty($$0, $$1, $$2, $$3);
   }

   public void onSectionBecomingNonEmpty(long $$0) {
      SectionRenderDispatcher.RenderSection $$1 = this.viewArea.getRenderSection($$0);
      if ($$1 != null) {
         this.sectionOcclusionGraph.schedulePropagationFrom($$1);
      }
   }

   public void destroyBlockProgress(int $$0, BlockPos $$1, int $$2) {
      if ($$2 >= 0 && $$2 < 10) {
         BlockDestructionProgress $$4 = this.destroyingBlocks.get($$0);
         if ($$4 != null) {
            this.removeProgress($$4);
         }

         if ($$4 == null || $$4.getPos().getX() != $$1.getX() || $$4.getPos().getY() != $$1.getY() || $$4.getPos().getZ() != $$1.getZ()) {
            $$4 = new BlockDestructionProgress($$0, $$1);
            this.destroyingBlocks.put($$0, $$4);
         }

         $$4.setProgress($$2);
         $$4.updateTick(this.ticks);
         ((SortedSet)this.destructionProgress.computeIfAbsent($$4.getPos().asLong(), (Long2ObjectFunction)($$0x -> Sets.newTreeSet()))).add($$4);
      } else {
         BlockDestructionProgress $$3 = this.destroyingBlocks.remove($$0);
         if ($$3 != null) {
            this.removeProgress($$3);
         }
      }
   }

   public boolean hasRenderedAllSections() {
      return this.sectionRenderDispatcher.isQueueEmpty();
   }

   public void onChunkReadyToRender(ChunkPos $$0) {
      this.sectionOcclusionGraph.onChunkReadyToRender($$0);
   }

   public void needsUpdate() {
      this.sectionOcclusionGraph.invalidate();
      this.cloudRenderer.markForRebuild();
   }

   public static int getLightColor(BlockAndTintGetter $$0, BlockPos $$1) {
      return getLightColor(LevelRenderer.BrightnessGetter.DEFAULT, $$0, $$0.getBlockState($$1), $$1);
   }

   public static int getLightColor(LevelRenderer.BrightnessGetter $$0, BlockAndTintGetter $$1, BlockState $$2, BlockPos $$3) {
      if ($$2.emissiveRendering($$1, $$3)) {
         return 15728880;
      } else {
         int $$4 = $$0.packedBrightness($$1, $$3);
         int $$5 = LightTexture.block($$4);
         int $$6 = $$2.getLightEmission();
         if ($$5 < $$6) {
            int $$7 = LightTexture.sky($$4);
            return LightTexture.pack($$6, $$7);
         } else {
            return $$4;
         }
      }
   }

   public boolean isSectionCompiled(BlockPos $$0) {
      SectionRenderDispatcher.RenderSection $$1 = this.viewArea.getRenderSectionAt($$0);
      return $$1 != null && $$1.sectionMesh.get() != CompiledSectionMesh.UNCOMPILED;
   }

   @Nullable
   public RenderTarget entityOutlineTarget() {
      return this.targets.entityOutline != null ? this.targets.entityOutline.get() : null;
   }

   @Nullable
   public RenderTarget getTranslucentTarget() {
      return this.targets.translucent != null ? this.targets.translucent.get() : null;
   }

   @Nullable
   public RenderTarget getItemEntityTarget() {
      return this.targets.itemEntity != null ? this.targets.itemEntity.get() : null;
   }

   @Nullable
   public RenderTarget getParticlesTarget() {
      return this.targets.particles != null ? this.targets.particles.get() : null;
   }

   @Nullable
   public RenderTarget getWeatherTarget() {
      return this.targets.weather != null ? this.targets.weather.get() : null;
   }

   @Nullable
   public RenderTarget getCloudsTarget() {
      return this.targets.clouds != null ? this.targets.clouds.get() : null;
   }

   @VisibleForDebug
   public ObjectArrayList<SectionRenderDispatcher.RenderSection> getVisibleSections() {
      return this.visibleSections;
   }

   @VisibleForDebug
   public SectionOcclusionGraph getSectionOcclusionGraph() {
      return this.sectionOcclusionGraph;
   }

   @Nullable
   public Frustum getCapturedFrustum() {
      return this.capturedFrustum;
   }

   public CloudRenderer getCloudRenderer() {
      return this.cloudRenderer;
   }

   @FunctionalInterface
   public interface BrightnessGetter {
      LevelRenderer.BrightnessGetter DEFAULT = ($$0, $$1) -> {
         int $$2 = $$0.getBrightness(LightLayer.SKY, $$1);
         int $$3 = $$0.getBrightness(LightLayer.BLOCK, $$1);
         return Brightness.pack($$3, $$2);
      };

      int packedBrightness(BlockAndTintGetter var1, BlockPos var2);
   }
}
