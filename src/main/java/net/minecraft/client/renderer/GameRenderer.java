package net.minecraft.client.renderer;

import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.resource.CrossFrameResourcePool;
import com.mojang.blaze3d.shaders.ShaderType;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.jtracy.TracyClient;
import com.mojang.logging.LogUtils;
import com.mojang.math.Axis;
import java.io.IOException;
import java.io.Reader;
import java.lang.runtime.SwitchBootstraps;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.List;
import java.util.function.BiFunction;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.CrashReportDetail;
import net.minecraft.ReportedException;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.Screenshot;
import net.minecraft.client.entity.ClientAvatarState;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.gui.render.pip.GuiBannerResultRenderer;
import net.minecraft.client.gui.render.pip.GuiBookModelRenderer;
import net.minecraft.client.gui.render.pip.GuiEntityRenderer;
import net.minecraft.client.gui.render.pip.GuiProfilerChartRenderer;
import net.minecraft.client.gui.render.pip.GuiSignRenderer;
import net.minecraft.client.gui.render.pip.GuiSkinRenderer;
import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.gui.screens.debug.DebugOptionsScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.state.LevelRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.AtlasManager;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.profiling.Zone;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.waypoints.TrackedWaypoint;
import org.apache.commons.io.IOUtils;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.slf4j.Logger;

public class GameRenderer implements TrackedWaypoint.Projector, AutoCloseable {
   private static final ResourceLocation BLUR_POST_CHAIN_ID = ResourceLocation.withDefaultNamespace("blur");
   public static final int MAX_BLUR_RADIUS = 10;
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final float PROJECTION_Z_NEAR = 0.05F;
   public static final float PROJECTION_3D_HUD_Z_FAR = 100.0F;
   private static final float PORTAL_SPINNING_SPEED = 20.0F;
   private static final float NAUSEA_SPINNING_SPEED = 7.0F;
   private final Minecraft minecraft;
   private final RandomSource random = RandomSource.create();
   private float renderDistance;
   public final ItemInHandRenderer itemInHandRenderer;
   private final ScreenEffectRenderer screenEffectRenderer;
   private final RenderBuffers renderBuffers;
   private float spinningEffectTime;
   private float spinningEffectSpeed;
   private float fovModifier;
   private float oldFovModifier;
   private float darkenWorldAmount;
   private float darkenWorldAmountO;
   private boolean renderBlockOutline = true;
   private long lastScreenshotAttempt;
   private boolean hasWorldScreenshot;
   private long lastActiveTime = Util.getMillis();
   private final LightTexture lightTexture;
   private final OverlayTexture overlayTexture = new OverlayTexture();
   private boolean panoramicMode;
   protected final CubeMap cubeMap = new CubeMap(ResourceLocation.withDefaultNamespace("textures/gui/title/background/panorama"));
   protected final PanoramaRenderer panorama = new PanoramaRenderer(this.cubeMap);
   private final CrossFrameResourcePool resourcePool = new CrossFrameResourcePool(3);
   private final FogRenderer fogRenderer = new FogRenderer();
   private final GuiRenderer guiRenderer;
   private final GuiRenderState guiRenderState;
   private final LevelRenderState levelRenderState = new LevelRenderState();
   private final SubmitNodeStorage submitNodeStorage;
   private final FeatureRenderDispatcher featureRenderDispatcher;
   @Nullable
   private ResourceLocation postEffectId;
   private boolean effectActive;
   private final Camera mainCamera = new Camera();
   private final Lighting lighting = new Lighting();
   private final GlobalSettingsUniform globalSettingsUniform = new GlobalSettingsUniform();
   private final PerspectiveProjectionMatrixBuffer levelProjectionMatrixBuffer = new PerspectiveProjectionMatrixBuffer("level");
   private final CachedPerspectiveProjectionMatrixBuffer hud3dProjectionMatrixBuffer = new CachedPerspectiveProjectionMatrixBuffer("3d hud", 0.05F, 100.0F);

   public GameRenderer(Minecraft $$0, ItemInHandRenderer $$1, RenderBuffers $$2, BlockRenderDispatcher $$3) {
      this.minecraft = $$0;
      this.itemInHandRenderer = $$1;
      this.lightTexture = new LightTexture(this, $$0);
      this.renderBuffers = $$2;
      this.guiRenderState = new GuiRenderState();
      MultiBufferSource.BufferSource $$4 = $$2.bufferSource();
      AtlasManager $$5 = $$0.getAtlasManager();
      this.submitNodeStorage = new SubmitNodeStorage();
      this.featureRenderDispatcher = new FeatureRenderDispatcher(
         this.submitNodeStorage, $$3, $$4, $$5, $$2.outlineBufferSource(), $$2.crumblingBufferSource(), $$0.font
      );
      this.guiRenderer = new GuiRenderer(
         this.guiRenderState,
         $$4,
         this.submitNodeStorage,
         this.featureRenderDispatcher,
         List.of(
            new GuiEntityRenderer($$4, $$0.getEntityRenderDispatcher()),
            new GuiSkinRenderer($$4),
            new GuiBookModelRenderer($$4),
            new GuiBannerResultRenderer($$4, $$5),
            new GuiSignRenderer($$4, $$5),
            new GuiProfilerChartRenderer($$4)
         )
      );
      this.screenEffectRenderer = new ScreenEffectRenderer($$0, $$5, $$4);
   }

   public void close() {
      this.globalSettingsUniform.close();
      this.lightTexture.close();
      this.overlayTexture.close();
      this.resourcePool.close();
      this.guiRenderer.close();
      this.levelProjectionMatrixBuffer.close();
      this.hud3dProjectionMatrixBuffer.close();
      this.lighting.close();
      this.cubeMap.close();
      this.fogRenderer.close();
      this.featureRenderDispatcher.close();
   }

   public SubmitNodeStorage getSubmitNodeStorage() {
      return this.submitNodeStorage;
   }

   public FeatureRenderDispatcher getFeatureRenderDispatcher() {
      return this.featureRenderDispatcher;
   }

   public LevelRenderState getLevelRenderState() {
      return this.levelRenderState;
   }

   public void setRenderBlockOutline(boolean $$0) {
      this.renderBlockOutline = $$0;
   }

   public void setPanoramicMode(boolean $$0) {
      this.panoramicMode = $$0;
   }

   public boolean isPanoramicMode() {
      return this.panoramicMode;
   }

   public void clearPostEffect() {
      this.postEffectId = null;
      this.effectActive = false;
   }

   public void togglePostEffect() {
      this.effectActive = !this.effectActive;
   }

   public void checkEntityPostEffect(@Nullable Entity $$0) {
      byte var3 = 0;
      switch(SwitchBootstraps.typeSwitch<"typeSwitch",Creeper,Spider,EnderMan>($$0, var3)) {
         case -1:
         default:
            this.clearPostEffect();
            break;
         case 0:
            Creeper $$1 = (Creeper)$$0;
            this.setPostEffect(ResourceLocation.withDefaultNamespace("creeper"));
            break;
         case 1:
            Spider $$2 = (Spider)$$0;
            this.setPostEffect(ResourceLocation.withDefaultNamespace("spider"));
            break;
         case 2:
            EnderMan $$3 = (EnderMan)$$0;
            this.setPostEffect(ResourceLocation.withDefaultNamespace("invert"));
      }
   }

   private void setPostEffect(ResourceLocation $$0) {
      this.postEffectId = $$0;
      this.effectActive = true;
   }

   public void processBlurEffect() {
      PostChain $$0 = this.minecraft.getShaderManager().getPostChain(BLUR_POST_CHAIN_ID, LevelTargetBundle.MAIN_TARGETS);
      if ($$0 != null) {
         $$0.process(this.minecraft.getMainRenderTarget(), this.resourcePool);
      }
   }

   public void preloadUiShader(ResourceProvider $$0) {
      GpuDevice $$1 = RenderSystem.getDevice();
      BiFunction<ResourceLocation, ShaderType, String> $$2 = ($$1x, $$2x) -> {
         ResourceLocation $$3 = $$2x.idConverter().idToFile($$1x);

         try {
            Reader $$4 = $$0.getResourceOrThrow($$3).openAsReader();

            String var5;
            try {
               var5 = IOUtils.toString($$4);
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

            return var5;
         } catch (IOException var9) {
            LOGGER.error("Coudln't preload {} shader {}: {}", $$2x, $$1x, var9);
            return null;
         }
      };
      $$1.precompilePipeline(RenderPipelines.GUI, $$2);
      $$1.precompilePipeline(RenderPipelines.GUI_TEXTURED, $$2);
      if (TracyClient.isAvailable()) {
         $$1.precompilePipeline(RenderPipelines.TRACY_BLIT, $$2);
      }
   }

   public void tick() {
      this.tickFov();
      this.lightTexture.tick();
      LocalPlayer $$0 = this.minecraft.player;
      if (this.minecraft.getCameraEntity() == null) {
         this.minecraft.setCameraEntity($$0);
      }

      this.mainCamera.tick();
      this.itemInHandRenderer.tick();
      float $$1 = $$0.portalEffectIntensity;
      float $$2 = $$0.getEffectBlendFactor(MobEffects.NAUSEA, 1.0F);
      if (!($$1 > 0.0F) && !($$2 > 0.0F)) {
         this.spinningEffectSpeed = 0.0F;
      } else {
         this.spinningEffectSpeed = ($$1 * 20.0F + $$2 * 7.0F) / ($$1 + $$2);
         this.spinningEffectTime += this.spinningEffectSpeed;
      }

      if (this.minecraft.level.tickRateManager().runsNormally()) {
         this.darkenWorldAmountO = this.darkenWorldAmount;
         if (this.minecraft.gui.getBossOverlay().shouldDarkenScreen()) {
            this.darkenWorldAmount += 0.05F;
            if (this.darkenWorldAmount > 1.0F) {
               this.darkenWorldAmount = 1.0F;
            }
         } else if (this.darkenWorldAmount > 0.0F) {
            this.darkenWorldAmount -= 0.0125F;
         }

         this.screenEffectRenderer.tick();
         ProfilerFiller $$3 = Profiler.get();
         $$3.push("levelRenderer");
         this.minecraft.levelRenderer.tick(this.mainCamera);
         $$3.pop();
      }
   }

   @Nullable
   public ResourceLocation currentPostEffect() {
      return this.postEffectId;
   }

   public void resize(int $$0, int $$1) {
      this.resourcePool.clear();
      this.minecraft.levelRenderer.resize($$0, $$1);
   }

   public void pick(float $$0) {
      Entity $$1 = this.minecraft.getCameraEntity();
      if ($$1 != null) {
         if (this.minecraft.level != null && this.minecraft.player != null) {
            Profiler.get().push("pick");
            double $$2 = this.minecraft.player.blockInteractionRange();
            double $$3 = this.minecraft.player.entityInteractionRange();
            HitResult $$4 = this.pick($$1, $$2, $$3, $$0);
            this.minecraft.hitResult = $$4;
            this.minecraft.crosshairPickEntity = $$4 instanceof EntityHitResult $$5 ? $$5.getEntity() : null;
            Profiler.get().pop();
         }
      }
   }

   private HitResult pick(Entity $$0, double $$1, double $$2, float $$3) {
      double $$4 = Math.max($$1, $$2);
      double $$5 = Mth.square($$4);
      Vec3 $$6 = $$0.getEyePosition($$3);
      HitResult $$7 = $$0.pick($$4, $$3, false);
      double $$8 = $$7.getLocation().distanceToSqr($$6);
      if ($$7.getType() != HitResult.Type.MISS) {
         $$5 = $$8;
         $$4 = Math.sqrt($$8);
      }

      Vec3 $$9 = $$0.getViewVector($$3);
      Vec3 $$10 = $$6.add($$9.x * $$4, $$9.y * $$4, $$9.z * $$4);
      float $$11 = 1.0F;
      AABB $$12 = $$0.getBoundingBox().expandTowards($$9.scale($$4)).inflate(1.0, 1.0, 1.0);
      EntityHitResult $$13 = ProjectileUtil.getEntityHitResult($$0, $$6, $$10, $$12, EntitySelector.CAN_BE_PICKED, $$5);
      return $$13 != null && $$13.getLocation().distanceToSqr($$6) < $$8 ? filterHitResult($$13, $$6, $$2) : filterHitResult($$7, $$6, $$1);
   }

   private static HitResult filterHitResult(HitResult $$0, Vec3 $$1, double $$2) {
      Vec3 $$3 = $$0.getLocation();
      if (!$$3.closerThan($$1, $$2)) {
         Vec3 $$4 = $$0.getLocation();
         Direction $$5 = Direction.getApproximateNearest($$4.x - $$1.x, $$4.y - $$1.y, $$4.z - $$1.z);
         return BlockHitResult.miss($$4, $$5, BlockPos.containing($$4));
      } else {
         return $$0;
      }
   }

   private void tickFov() {
      Entity $$1 = this.minecraft.getCameraEntity();
      float $$4;
      if ($$1 instanceof AbstractClientPlayer $$0) {
         Options $$1x = this.minecraft.options;
         boolean $$2 = $$1x.getCameraType().isFirstPerson();
         float $$3 = ((Double)$$1x.fovEffectScale().get()).floatValue();
         $$4 = $$0.getFieldOfViewModifier($$2, $$3);
      } else {
         $$4 = 1.0F;
      }

      this.oldFovModifier = this.fovModifier;
      this.fovModifier += ($$4 - this.fovModifier) * 0.5F;
      this.fovModifier = Mth.clamp(this.fovModifier, 0.1F, 1.5F);
   }

   private float getFov(Camera $$0, float $$1, boolean $$2) {
      if (this.panoramicMode) {
         return 90.0F;
      } else {
         float $$3 = 70.0F;
         if ($$2) {
            $$3 = (float)((Integer)this.minecraft.options.fov().get()).intValue();
            $$3 *= Mth.lerp($$1, this.oldFovModifier, this.fovModifier);
         }

         Entity $$7 = $$0.getEntity();
         if ($$7 instanceof LivingEntity $$4 && $$4.isDeadOrDying()) {
            float $$5 = Math.min((float)$$4.deathTime + $$1, 20.0F);
            $$3 /= (1.0F - 500.0F / ($$5 + 500.0F)) * 2.0F + 1.0F;
         }

         FogType $$6 = $$0.getFluidInCamera();
         if ($$6 == FogType.LAVA || $$6 == FogType.WATER) {
            float $$7 = ((Double)this.minecraft.options.fovEffectScale().get()).floatValue();
            $$3 *= Mth.lerp($$7, 1.0F, 0.85714287F);
         }

         return $$3;
      }
   }

   private void bobHurt(PoseStack $$0, float $$1) {
      Entity $$3 = this.minecraft.getCameraEntity();
      if ($$3 instanceof LivingEntity $$2) {
         float $$3x = (float)$$2.hurtTime - $$1;
         if ($$2.isDeadOrDying()) {
            float $$4 = Math.min((float)$$2.deathTime + $$1, 20.0F);
            $$0.mulPose(Axis.ZP.rotationDegrees(40.0F - 8000.0F / ($$4 + 200.0F)));
         }

         if ($$3x < 0.0F) {
            return;
         }

         float var8 = $$3x / (float)$$2.hurtDuration;
         float var9 = Mth.sin(var8 * var8 * var8 * var8 * (float) Math.PI);
         float $$5 = $$2.getHurtDir();
         $$0.mulPose(Axis.YP.rotationDegrees(-$$5));
         float $$6 = (float)((double)(-var9) * 14.0 * this.minecraft.options.damageTiltStrength().get());
         $$0.mulPose(Axis.ZP.rotationDegrees($$6));
         $$0.mulPose(Axis.YP.rotationDegrees($$5));
      }
   }

   private void bobView(PoseStack $$0, float $$1) {
      Entity $$4 = this.minecraft.getCameraEntity();
      if ($$4 instanceof AbstractClientPlayer $$2) {
         ClientAvatarState $$4x = $$2.avatarState();
         float $$5 = $$4x.getBackwardsInterpolatedWalkDistance($$1);
         float $$6 = $$4x.getInterpolatedBob($$1);
         $$0.translate(Mth.sin($$5 * (float) Math.PI) * $$6 * 0.5F, -Math.abs(Mth.cos($$5 * (float) Math.PI) * $$6), 0.0F);
         $$0.mulPose(Axis.ZP.rotationDegrees(Mth.sin($$5 * (float) Math.PI) * $$6 * 3.0F));
         $$0.mulPose(Axis.XP.rotationDegrees(Math.abs(Mth.cos($$5 * (float) Math.PI - 0.2F) * $$6) * 5.0F));
      }
   }

   private void renderItemInHand(float $$0, boolean $$1, Matrix4f $$2) {
      if (!this.panoramicMode) {
         this.featureRenderDispatcher.renderAllFeatures();
         this.renderBuffers.bufferSource().endBatch();
         PoseStack $$3 = new PoseStack();
         $$3.pushPose();
         $$3.mulPose($$2.invert(new Matrix4f()));
         Matrix4fStack $$4 = RenderSystem.getModelViewStack();
         $$4.pushMatrix().mul($$2);
         this.bobHurt($$3, $$0);
         if (this.minecraft.options.bobView().get()) {
            this.bobView($$3, $$0);
         }

         if (this.minecraft.options.getCameraType().isFirstPerson()
            && !$$1
            && !this.minecraft.options.hideGui
            && this.minecraft.gameMode.getPlayerMode() != GameType.SPECTATOR) {
            this.lightTexture.turnOnLightLayer();
            this.itemInHandRenderer
               .renderHandsWithItems(
                  $$0,
                  $$3,
                  this.minecraft.gameRenderer.getSubmitNodeStorage(),
                  this.minecraft.player,
                  this.minecraft.getEntityRenderDispatcher().getPackedLightCoords(this.minecraft.player, $$0)
               );
            this.lightTexture.turnOffLightLayer();
         }

         $$4.popMatrix();
         $$3.popPose();
      }
   }

   public Matrix4f getProjectionMatrix(float $$0) {
      Matrix4f $$1 = new Matrix4f();
      return $$1.perspective(
         $$0 * (float) (Math.PI / 180.0),
         (float)this.minecraft.getWindow().getWidth() / (float)this.minecraft.getWindow().getHeight(),
         0.05F,
         this.getDepthFar()
      );
   }

   public float getDepthFar() {
      return Math.max(this.renderDistance * 4.0F, (float)(this.minecraft.options.cloudRange().get() * 16));
   }

   public static float getNightVisionScale(LivingEntity $$0, float $$1) {
      MobEffectInstance $$2 = $$0.getEffect(MobEffects.NIGHT_VISION);
      return !$$2.endsWithin(200) ? 1.0F : 0.7F + Mth.sin(((float)$$2.getDuration() - $$1) * (float) Math.PI * 0.2F) * 0.3F;
   }

   public void render(DeltaTracker $$0, boolean $$1) {
      if (!this.minecraft.isWindowActive()
         && this.minecraft.options.pauseOnLostFocus
         && (!this.minecraft.options.touchscreen().get() || !this.minecraft.mouseHandler.isRightPressed())) {
         if (Util.getMillis() - this.lastActiveTime > 500L) {
            this.minecraft.pauseGame(false);
         }
      } else {
         this.lastActiveTime = Util.getMillis();
      }

      if (!this.minecraft.noRender) {
         this.globalSettingsUniform
            .update(
               this.minecraft.getWindow().getWidth(),
               this.minecraft.getWindow().getHeight(),
               this.minecraft.options.glintStrength().get(),
               this.minecraft.level == null ? 0L : this.minecraft.level.getGameTime(),
               $$0,
               this.minecraft.options.getMenuBackgroundBlurriness()
            );
         ProfilerFiller $$2 = Profiler.get();
         boolean $$3 = this.minecraft.isGameLoadFinished();
         int $$4 = (int)this.minecraft.mouseHandler.getScaledXPos(this.minecraft.getWindow());
         int $$5 = (int)this.minecraft.mouseHandler.getScaledYPos(this.minecraft.getWindow());
         if ($$3 && $$1 && this.minecraft.level != null) {
            $$2.push("world");
            this.renderLevel($$0);
            this.tryTakeScreenshotIfNeeded();
            this.minecraft.levelRenderer.doEntityOutline();
            if (this.postEffectId != null && this.effectActive) {
               RenderSystem.resetTextureMatrix();
               PostChain $$6 = this.minecraft.getShaderManager().getPostChain(this.postEffectId, LevelTargetBundle.MAIN_TARGETS);
               if ($$6 != null) {
                  $$6.process(this.minecraft.getMainRenderTarget(), this.resourcePool);
               }
            }

            $$2.pop();
         }

         this.fogRenderer.endFrame();
         RenderTarget $$7 = this.minecraft.getMainRenderTarget();
         RenderSystem.getDevice().createCommandEncoder().clearDepthTexture($$7.getDepthTexture(), 1.0);
         this.minecraft.gameRenderer.getLighting().setupFor(Lighting.Entry.ITEMS_3D);
         this.guiRenderState.reset();
         $$2.push("guiExtraction");
         GuiGraphics $$8 = new GuiGraphics(this.minecraft, this.guiRenderState);
         if ($$3 && $$1 && this.minecraft.level != null) {
            this.minecraft.gui.render($$8, $$0);
         }

         if (this.minecraft.getOverlay() != null) {
            try {
               this.minecraft.getOverlay().render($$8, $$4, $$5, $$0.getGameTimeDeltaTicks());
            } catch (Throwable var15) {
               CrashReport $$10 = CrashReport.forThrowable(var15, "Rendering overlay");
               CrashReportCategory $$11 = $$10.addCategory("Overlay render details");
               $$11.setDetail("Overlay name", (CrashReportDetail<String>)(() -> this.minecraft.getOverlay().getClass().getCanonicalName()));
               throw new ReportedException($$10);
            }
         } else if ($$3 && this.minecraft.screen != null) {
            try {
               this.minecraft.screen.renderWithTooltipAndSubtitles($$8, $$4, $$5, $$0.getGameTimeDeltaTicks());
            } catch (Throwable var14) {
               CrashReport $$13 = CrashReport.forThrowable(var14, "Rendering screen");
               CrashReportCategory $$14 = $$13.addCategory("Screen render details");
               $$14.setDetail("Screen name", (CrashReportDetail<String>)(() -> this.minecraft.screen.getClass().getCanonicalName()));
               this.minecraft.mouseHandler.fillMousePositionDetails($$14, this.minecraft.getWindow());
               throw new ReportedException($$13);
            }

            if (SharedConstants.DEBUG_CURSOR_POS) {
               this.minecraft.mouseHandler.drawDebugMouseInfo(this.minecraft.font, $$8);
            }

            try {
               if (this.minecraft.screen != null) {
                  this.minecraft.screen.handleDelayedNarration();
               }
            } catch (Throwable var13) {
               CrashReport $$16 = CrashReport.forThrowable(var13, "Narrating screen");
               CrashReportCategory $$17 = $$16.addCategory("Screen details");
               $$17.setDetail("Screen name", (CrashReportDetail<String>)(() -> this.minecraft.screen.getClass().getCanonicalName()));
               throw new ReportedException($$16);
            }
         }

         if ($$3 && $$1 && this.minecraft.level != null) {
            this.minecraft.gui.renderSavingIndicator($$8, $$0);
         }

         if ($$3) {
            try (Zone $$18 = $$2.zone("toasts")) {
               this.minecraft.getToastManager().render($$8);
            }
         }

         if (!(this.minecraft.screen instanceof DebugOptionsScreen)) {
            this.minecraft.gui.renderDebugOverlay($$8);
         }

         this.minecraft.gui.renderDeferredSubtitles();
         $$2.popPush("guiRendering");
         this.guiRenderer.render(this.fogRenderer.getBuffer(FogRenderer.FogMode.NONE));
         this.guiRenderer.incrementFrameNumber();
         $$2.pop();
         $$8.applyCursor(this.minecraft.getWindow());
         this.submitNodeStorage.endFrame();
         this.featureRenderDispatcher.endFrame();
         this.resourcePool.endFrame();
      }
   }

   private void tryTakeScreenshotIfNeeded() {
      if (!this.hasWorldScreenshot && this.minecraft.isLocalServer()) {
         long $$0 = Util.getMillis();
         if ($$0 - this.lastScreenshotAttempt >= 1000L) {
            this.lastScreenshotAttempt = $$0;
            IntegratedServer $$1 = this.minecraft.getSingleplayerServer();
            if ($$1 != null && !$$1.isStopped()) {
               $$1.getWorldScreenshotFile().ifPresent($$0x -> {
                  if (Files.isRegularFile($$0x, new LinkOption[0])) {
                     this.hasWorldScreenshot = true;
                  } else {
                     this.takeAutoScreenshot($$0x);
                  }
               });
            }
         }
      }
   }

   private void takeAutoScreenshot(Path $$0) {
      if (this.minecraft.levelRenderer.countRenderedSections() > 10 && this.minecraft.levelRenderer.hasRenderedAllSections()) {
         Screenshot.takeScreenshot(this.minecraft.getMainRenderTarget(), $$1 -> Util.ioPool().execute(() -> {
               int $$2 = $$1.getWidth();
               int $$3 = $$1.getHeight();
               int $$4 = 0;
               int $$5 = 0;
               if ($$2 > $$3) {
                  $$4 = ($$2 - $$3) / 2;
                  $$2 = $$3;
               } else {
                  $$5 = ($$3 - $$2) / 2;
                  $$3 = $$2;
               }

               try (NativeImage $$6 = new NativeImage(64, 64, false)) {
                  $$1.resizeSubRectTo($$4, $$5, $$2, $$3, $$6);
                  $$6.writeToFile($$0);
               } catch (IOException var16) {
                  LOGGER.warn("Couldn't save auto screenshot", var16);
               } finally {
                  $$1.close();
               }
            }));
      }
   }

   private boolean shouldRenderBlockOutline() {
      if (!this.renderBlockOutline) {
         return false;
      } else {
         Entity $$0 = this.minecraft.getCameraEntity();
         boolean $$1 = $$0 instanceof Player && !this.minecraft.options.hideGui;
         if ($$1 && !((Player)$$0).getAbilities().mayBuild) {
            ItemStack $$2 = ((LivingEntity)$$0).getMainHandItem();
            HitResult $$3 = this.minecraft.hitResult;
            if ($$3 != null && $$3.getType() == HitResult.Type.BLOCK) {
               BlockPos $$4 = ((BlockHitResult)$$3).getBlockPos();
               BlockState $$5 = this.minecraft.level.getBlockState($$4);
               if (this.minecraft.gameMode.getPlayerMode() == GameType.SPECTATOR) {
                  $$1 = $$5.getMenuProvider(this.minecraft.level, $$4) != null;
               } else {
                  BlockInWorld $$6 = new BlockInWorld(this.minecraft.level, $$4, false);
                  Registry<Block> $$7 = this.minecraft.level.registryAccess().lookupOrThrow(Registries.BLOCK);
                  $$1 = !$$2.isEmpty() && ($$2.canBreakBlockInAdventureMode($$6) || $$2.canPlaceOnBlockInAdventureMode($$6));
               }
            }
         }

         return $$1;
      }
   }

   public void renderLevel(DeltaTracker $$0) {
      float $$1 = $$0.getGameTimeDeltaPartialTick(true);
      LocalPlayer $$2 = this.minecraft.player;
      this.lightTexture.updateLightTexture($$1);
      if (this.minecraft.getCameraEntity() == null) {
         this.minecraft.setCameraEntity($$2);
      }

      this.pick($$1);
      ProfilerFiller $$3 = Profiler.get();
      $$3.push("center");
      boolean $$4 = this.shouldRenderBlockOutline();
      $$3.popPush("camera");
      Entity $$5 = (Entity)(this.minecraft.getCameraEntity() == null ? $$2 : this.minecraft.getCameraEntity());
      float $$6 = this.minecraft.level.tickRateManager().isEntityFrozen($$5) ? 1.0F : $$1;
      this.mainCamera
         .setup(this.minecraft.level, $$5, !this.minecraft.options.getCameraType().isFirstPerson(), this.minecraft.options.getCameraType().isMirrored(), $$6);
      this.extractCamera($$1);
      this.renderDistance = (float)(this.minecraft.options.getEffectiveRenderDistance() * 16);
      float $$7 = this.getFov(this.mainCamera, $$1, true);
      Matrix4f $$8 = this.getProjectionMatrix($$7);
      PoseStack $$9 = new PoseStack();
      this.bobHurt($$9, this.mainCamera.getPartialTickTime());
      if (this.minecraft.options.bobView().get()) {
         this.bobView($$9, this.mainCamera.getPartialTickTime());
      }

      $$8.mul($$9.last().pose());
      float $$10 = ((Double)this.minecraft.options.screenEffectScale().get()).floatValue();
      float $$11 = Mth.lerp($$1, $$2.oPortalEffectIntensity, $$2.portalEffectIntensity);
      float $$12 = $$2.getEffectBlendFactor(MobEffects.NAUSEA, $$1);
      float $$13 = Math.max($$11, $$12) * $$10 * $$10;
      if ($$13 > 0.0F) {
         float $$14 = 5.0F / ($$13 * $$13 + 5.0F) - $$13 * 0.04F;
         $$14 *= $$14;
         Vector3f $$15 = new Vector3f(0.0F, Mth.SQRT_OF_TWO / 2.0F, Mth.SQRT_OF_TWO / 2.0F);
         float $$16 = (this.spinningEffectTime + $$1 * this.spinningEffectSpeed) * (float) (Math.PI / 180.0);
         $$8.rotate($$16, $$15);
         $$8.scale(1.0F / $$14, 1.0F, 1.0F);
         $$8.rotate(-$$16, $$15);
      }

      RenderSystem.setProjectionMatrix(this.levelProjectionMatrixBuffer.getBuffer($$8), ProjectionType.PERSPECTIVE);
      Quaternionf $$17 = this.mainCamera.rotation().conjugate(new Quaternionf());
      Matrix4f $$18 = new Matrix4f().rotation($$17);
      $$3.popPush("fog");
      boolean $$19 = this.minecraft.level.effects().isFoggyAt(this.mainCamera.getBlockPosition().getX(), this.mainCamera.getBlockPosition().getZ())
         || this.minecraft.gui.getBossOverlay().shouldCreateWorldFog();
      Vector4f $$20 = this.fogRenderer
         .setupFog(this.mainCamera, this.minecraft.options.getEffectiveRenderDistance(), $$19, $$0, this.getDarkenWorldAmount($$1), this.minecraft.level);
      GpuBufferSlice $$21 = this.fogRenderer.getBuffer(FogRenderer.FogMode.WORLD);
      $$3.popPush("level");
      this.minecraft
         .levelRenderer
         .renderLevel(this.resourcePool, $$0, $$4, this.mainCamera, $$18, $$8, this.getProjectionMatrixForCulling($$7), $$21, $$20, !$$19);
      $$3.popPush("hand");
      boolean $$22 = this.minecraft.getCameraEntity() instanceof LivingEntity && ((LivingEntity)this.minecraft.getCameraEntity()).isSleeping();
      RenderSystem.setProjectionMatrix(
         this.hud3dProjectionMatrixBuffer
            .getBuffer(this.minecraft.getWindow().getWidth(), this.minecraft.getWindow().getHeight(), this.getFov(this.mainCamera, $$1, false)),
         ProjectionType.PERSPECTIVE
      );
      RenderSystem.getDevice().createCommandEncoder().clearDepthTexture(this.minecraft.getMainRenderTarget().getDepthTexture(), 1.0);
      this.renderItemInHand($$1, $$22, $$18);
      $$3.popPush("screenEffects");
      MultiBufferSource.BufferSource $$23 = this.renderBuffers.bufferSource();
      this.screenEffectRenderer.renderScreenEffect($$22, $$1, this.submitNodeStorage);
      this.featureRenderDispatcher.renderAllFeatures();
      $$23.endBatch();
      $$3.pop();
      RenderSystem.setShaderFog(this.fogRenderer.getBuffer(FogRenderer.FogMode.NONE));
      if (this.minecraft.debugEntries.isCurrentlyEnabled(DebugScreenEntries.THREE_DIMENSIONAL_CROSSHAIR)
         && this.minecraft.options.getCameraType().isFirstPerson()
         && !this.minecraft.options.hideGui) {
         this.minecraft.getDebugOverlay().render3dCrosshair(this.mainCamera);
      }
   }

   private void extractCamera(float $$0) {
      CameraRenderState $$1 = this.levelRenderState.cameraRenderState;
      $$1.initialized = this.mainCamera.isInitialized();
      $$1.pos = this.mainCamera.getPosition();
      $$1.blockPos = this.mainCamera.getBlockPosition();
      $$1.entityPos = this.mainCamera.getEntity().getPosition($$0);
      $$1.orientation = new Quaternionf(this.mainCamera.rotation());
   }

   private Matrix4f getProjectionMatrixForCulling(float $$0) {
      float $$1 = Math.max($$0, (float)((Integer)this.minecraft.options.fov().get()).intValue());
      return this.getProjectionMatrix($$1);
   }

   public void resetData() {
      this.screenEffectRenderer.resetItemActivation();
      this.minecraft.getMapTextureManager().resetData();
      this.mainCamera.reset();
      this.hasWorldScreenshot = false;
   }

   public void displayItemActivation(ItemStack $$0) {
      this.screenEffectRenderer.displayItemActivation($$0, this.random);
   }

   public Minecraft getMinecraft() {
      return this.minecraft;
   }

   public float getDarkenWorldAmount(float $$0) {
      return Mth.lerp($$0, this.darkenWorldAmountO, this.darkenWorldAmount);
   }

   public float getRenderDistance() {
      return this.renderDistance;
   }

   public Camera getMainCamera() {
      return this.mainCamera;
   }

   public LightTexture lightTexture() {
      return this.lightTexture;
   }

   public OverlayTexture overlayTexture() {
      return this.overlayTexture;
   }

   @Override
   public Vec3 projectPointToScreen(Vec3 $$0) {
      Matrix4f $$1 = this.getProjectionMatrix(this.getFov(this.mainCamera, 0.0F, true));
      Quaternionf $$2 = this.mainCamera.rotation().conjugate(new Quaternionf());
      Matrix4f $$3 = new Matrix4f().rotation($$2);
      Matrix4f $$4 = $$1.mul($$3);
      Vec3 $$5 = this.mainCamera.getPosition();
      Vec3 $$6 = $$0.subtract($$5);
      Vector3f $$7 = $$4.transformProject($$6.toVector3f());
      return new Vec3($$7);
   }

   @Override
   public double projectHorizonToScreen() {
      float $$0 = this.mainCamera.getXRot();
      if ($$0 <= -90.0F) {
         return Double.NEGATIVE_INFINITY;
      } else if ($$0 >= 90.0F) {
         return Double.POSITIVE_INFINITY;
      } else {
         float $$1 = this.getFov(this.mainCamera, 0.0F, true);
         return Math.tan((double)($$0 * (float) (Math.PI / 180.0))) / Math.tan((double)($$1 / 2.0F * (float) (Math.PI / 180.0)));
      }
   }

   public GlobalSettingsUniform getGlobalSettingsUniform() {
      return this.globalSettingsUniform;
   }

   public Lighting getLighting() {
      return this.lighting;
   }

   public void setLevel(@Nullable ClientLevel $$0) {
      if ($$0 != null) {
         this.lighting.updateLevel($$0.effects().constantAmbientLight());
      }
   }

   public PanoramaRenderer getPanorama() {
      return this.panorama;
   }
}
