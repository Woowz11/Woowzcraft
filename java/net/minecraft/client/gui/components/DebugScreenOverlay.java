package net.minecraft.client.gui.components;

import com.google.common.base.Strings;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.datafixers.DataFixUtils;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.client.gui.components.debug.DebugScreenEntryList;
import net.minecraft.client.gui.components.debugchart.BandwidthDebugChart;
import net.minecraft.client.gui.components.debugchart.FpsDebugChart;
import net.minecraft.client.gui.components.debugchart.PingDebugChart;
import net.minecraft.client.gui.components.debugchart.ProfilerPieChart;
import net.minecraft.client.gui.components.debugchart.TpsDebugChart;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.renderer.DynamicUniforms;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ChunkLevel;
import net.minecraft.server.level.ChunkResult;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.progress.ChunkLoadStatusView;
import net.minecraft.util.debugchart.LocalSampleLogger;
import net.minecraft.util.debugchart.RemoteDebugSampleType;
import net.minecraft.util.debugchart.TpsDebugDimensions;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.profiling.Zone;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Vector3f;
import org.joml.Vector4f;

public class DebugScreenOverlay {
   private static final float CROSSHAIR_SCALE = 0.01F;
   private static final int CROSHAIR_INDEX_COUNT = 18;
   private static final int COLOR_GREY = -2039584;
   private static final int MARGIN_RIGHT = 2;
   private static final int MARGIN_LEFT = 2;
   private static final int MARGIN_TOP = 2;
   private final Minecraft minecraft;
   private final Font font;
   private final GpuBuffer crosshairBuffer;
   private final RenderSystem.AutoStorageIndexBuffer crosshairIndicies = RenderSystem.getSequentialBuffer(VertexFormat.Mode.LINES);
   @Nullable
   private ChunkPos lastPos;
   @Nullable
   private LevelChunk clientChunk;
   @Nullable
   private CompletableFuture<LevelChunk> serverChunk;
   private boolean renderProfilerChart;
   private boolean renderFpsCharts;
   private boolean renderNetworkCharts;
   private final LocalSampleLogger frameTimeLogger = new LocalSampleLogger(1);
   private final LocalSampleLogger tickTimeLogger = new LocalSampleLogger(TpsDebugDimensions.values().length);
   private final LocalSampleLogger pingLogger = new LocalSampleLogger(1);
   private final LocalSampleLogger bandwidthLogger = new LocalSampleLogger(1);
   private final Map<RemoteDebugSampleType, LocalSampleLogger> remoteSupportingLoggers = Map.of(RemoteDebugSampleType.TICK_TIME, this.tickTimeLogger);
   private final FpsDebugChart fpsChart;
   private final TpsDebugChart tpsChart;
   private final PingDebugChart pingChart;
   private final BandwidthDebugChart bandwidthChart;
   private final ProfilerPieChart profilerPieChart;

   public DebugScreenOverlay(Minecraft $$0) {
      this.minecraft = $$0;
      this.font = $$0.font;
      this.fpsChart = new FpsDebugChart(this.font, this.frameTimeLogger);
      this.tpsChart = new TpsDebugChart(this.font, this.tickTimeLogger, () -> $$0.level == null ? 0.0F : $$0.level.tickRateManager().millisecondsPerTick());
      this.pingChart = new PingDebugChart(this.font, this.pingLogger);
      this.bandwidthChart = new BandwidthDebugChart(this.font, this.bandwidthLogger);
      this.profilerPieChart = new ProfilerPieChart(this.font);

      try (ByteBufferBuilder $$1 = ByteBufferBuilder.exactlySized(DefaultVertexFormat.POSITION_COLOR_NORMAL.getVertexSize() * 12)) {
         BufferBuilder $$2 = new BufferBuilder($$1, VertexFormat.Mode.LINES, DefaultVertexFormat.POSITION_COLOR_NORMAL);
         $$2.addVertex(0.0F, 0.0F, 0.0F).setColor(-65536).setNormal(1.0F, 0.0F, 0.0F);
         $$2.addVertex(1.0F, 0.0F, 0.0F).setColor(-65536).setNormal(1.0F, 0.0F, 0.0F);
         $$2.addVertex(0.0F, 0.0F, 0.0F).setColor(-16711936).setNormal(0.0F, 1.0F, 0.0F);
         $$2.addVertex(0.0F, 1.0F, 0.0F).setColor(-16711936).setNormal(0.0F, 1.0F, 0.0F);
         $$2.addVertex(0.0F, 0.0F, 0.0F).setColor(-8421377).setNormal(0.0F, 0.0F, 1.0F);
         $$2.addVertex(0.0F, 0.0F, 1.0F).setColor(-8421377).setNormal(0.0F, 0.0F, 1.0F);

         try (MeshData $$3 = $$2.buildOrThrow()) {
            this.crosshairBuffer = RenderSystem.getDevice().createBuffer(() -> "Crosshair vertex buffer", 32, $$3.vertexBuffer());
         }
      }
   }

   public void clearChunkCache() {
      this.serverChunk = null;
      this.clientChunk = null;
   }

   public void render(GuiGraphics $$0) {
      if (this.minecraft.isGameLoadFinished() && (!this.minecraft.options.hideGui || this.minecraft.screen != null)) {
         Collection<ResourceLocation> $$1 = this.minecraft.debugEntries.getCurrentlyEnabled();
         if (!$$1.isEmpty()) {
            $$0.nextStratum();
            ProfilerFiller $$2 = Profiler.get();
            $$2.push("debug");
            ChunkPos $$4;
            if (this.minecraft.getCameraEntity() != null && this.minecraft.level != null) {
               BlockPos $$3 = this.minecraft.getCameraEntity().blockPosition();
               $$4 = new ChunkPos($$3);
            } else {
               $$4 = null;
            }

            if (!Objects.equals(this.lastPos, $$4)) {
               this.lastPos = $$4;
               this.clearChunkCache();
            }

            final List<String> $$6 = new ArrayList();
            final List<String> $$7 = new ArrayList();
            final Map<ResourceLocation, Collection<String>> $$8 = new LinkedHashMap();
            final List<String> $$9 = new ArrayList();
            DebugScreenDisplayer $$10 = new DebugScreenDisplayer(this) {
               @Override
               public void addPriorityLine(String $$0) {
                  if ($$6.size() > $$7.size()) {
                     $$7.add($$0);
                  } else {
                     $$6.add($$0);
                  }
               }

               @Override
               public void addLine(String $$0) {
                  $$9.add($$0);
               }

               @Override
               public void addToGroup(ResourceLocation $$0, Collection<String> $$1) {
                  ((Collection)$$8.computeIfAbsent($$0, $$0x -> new ArrayList())).addAll($$1);
               }

               @Override
               public void addToGroup(ResourceLocation $$0, String $$1) {
                  ((Collection)$$8.computeIfAbsent($$0, $$0x -> new ArrayList())).add($$1);
               }
            };
            Level $$11 = this.getLevel();

            for(ResourceLocation $$12 : $$1) {
               DebugScreenEntry $$13 = DebugScreenEntries.getEntry($$12);
               if ($$13 != null) {
                  $$13.display($$10, $$11, this.getClientChunk(), this.getServerChunk());
               }
            }

            if (!$$6.isEmpty()) {
               $$6.add("");
            }

            if (!$$7.isEmpty()) {
               $$7.add("");
            }

            if (!$$9.isEmpty()) {
               int $$14 = ($$9.size() + 1) / 2;
               $$6.addAll($$9.subList(0, $$14));
               $$7.addAll($$9.subList($$14, $$9.size()));
               $$6.add("");
               if ($$14 < $$9.size()) {
                  $$7.add("");
               }
            }

            List<Collection<String>> $$15 = new ArrayList($$8.values());
            if (!$$15.isEmpty()) {
               int $$16 = ($$15.size() + 1) / 2;

               for(int $$17 = 0; $$17 < $$15.size(); ++$$17) {
                  Collection<String> $$18 = (Collection)$$15.get($$17);
                  if (!$$18.isEmpty()) {
                     if ($$17 < $$16) {
                        $$6.addAll($$18);
                        $$6.add("");
                     } else {
                        $$7.addAll($$18);
                        $$7.add("");
                     }
                  }
               }
            }

            if (this.minecraft.debugEntries.isF3Visible()) {
               $$6.add("");
               boolean $$19 = this.minecraft.getSingleplayerServer() != null;
               $$6.add(
                  "Debug charts: [F3+1] Profiler "
                     + (this.renderProfilerChart ? "visible" : "hidden")
                     + "; [F3+2] "
                     + ($$19 ? "FPS + TPS " : "FPS ")
                     + (this.renderFpsCharts ? "visible" : "hidden")
                     + "; [F3+3] "
                     + (!this.minecraft.isLocalServer() ? "Bandwidth + Ping" : "Ping")
                     + (this.renderNetworkCharts ? " visible" : " hidden")
               );
               boolean $$20 = this.minecraft.screen == null || this.minecraft.gui.getChat().isChatFocused();
               if (this.minecraft.level != null && $$20 && this.minecraft.getChatStatus().isChatAllowed(this.minecraft.isLocalServer())) {
                  $$6.add("To edit: press F3 + F6. For help: press F3 + Q");
               } else {
                  $$6.add("To edit: press F3 + F6");
               }
            }

            this.renderLines($$0, $$6, true);
            this.renderLines($$0, $$7, false);
            $$0.nextStratum();
            this.profilerPieChart.setBottomOffset(10);
            if (this.showFpsCharts()) {
               int $$21 = $$0.guiWidth();
               int $$22 = $$21 / 2;
               this.fpsChart.drawChart($$0, 0, this.fpsChart.getWidth($$22));
               if (this.tickTimeLogger.size() > 0) {
                  int $$23 = this.tpsChart.getWidth($$22);
                  this.tpsChart.drawChart($$0, $$21 - $$23, $$23);
               }

               this.profilerPieChart.setBottomOffset(this.tpsChart.getFullHeight());
            }

            if (this.showNetworkCharts() && this.minecraft.getConnection() != null) {
               int $$24 = $$0.guiWidth();
               int $$25 = $$24 / 2;
               if (!this.minecraft.isLocalServer()) {
                  this.bandwidthChart.drawChart($$0, 0, this.bandwidthChart.getWidth($$25));
               }

               int $$26 = this.pingChart.getWidth($$25);
               this.pingChart.drawChart($$0, $$24 - $$26, $$26);
               this.profilerPieChart.setBottomOffset(this.pingChart.getFullHeight());
            }

            if (SharedConstants.DEBUG_CHUNKS) {
               IntegratedServer $$27 = this.minecraft.getSingleplayerServer();
               if ($$27 != null) {
                  ChunkLoadStatusView $$28 = $$27.createChunkLoadStatusView(16 + ChunkLevel.RADIUS_AROUND_FULL_CHUNK);
                  $$28.moveTo(this.minecraft.player.level().dimension(), this.minecraft.player.chunkPosition());
                  LevelLoadingScreen.renderChunks($$0, $$0.guiWidth() / 2, $$0.guiHeight() / 2, 4, 1, $$28);
               }
            }

            try (Zone $$29 = $$2.zone("profilerPie")) {
               this.profilerPieChart.render($$0);
            }

            $$2.pop();
         }
      }
   }

   private void renderLines(GuiGraphics $$0, List<String> $$1, boolean $$2) {
      int $$3 = 9;

      for(int $$4 = 0; $$4 < $$1.size(); ++$$4) {
         String $$5 = (String)$$1.get($$4);
         if (!Strings.isNullOrEmpty($$5)) {
            int $$6 = this.font.width($$5);
            int $$7 = $$2 ? 2 : $$0.guiWidth() - 2 - $$6;
            int $$8 = 2 + $$3 * $$4;
            $$0.fill($$7 - 1, $$8 - 1, $$7 + $$6 + 1, $$8 + $$3 - 1, -1873784752);
         }
      }

      for(int $$9 = 0; $$9 < $$1.size(); ++$$9) {
         String $$10 = (String)$$1.get($$9);
         if (!Strings.isNullOrEmpty($$10)) {
            int $$11 = this.font.width($$10);
            int $$12 = $$2 ? 2 : $$0.guiWidth() - 2 - $$11;
            int $$13 = 2 + $$3 * $$9;
            $$0.drawString(this.font, $$10, $$12, $$13, -2039584, false);
         }
      }
   }

   @Nullable
   private ServerLevel getServerLevel() {
      if (this.minecraft.level == null) {
         return null;
      } else {
         IntegratedServer $$0 = this.minecraft.getSingleplayerServer();
         return $$0 != null ? $$0.getLevel(this.minecraft.level.dimension()) : null;
      }
   }

   @Nullable
   private Level getLevel() {
      return this.minecraft.level == null
         ? null
         : DataFixUtils.orElse(
            Optional.ofNullable(this.minecraft.getSingleplayerServer()).flatMap($$0 -> Optional.ofNullable($$0.getLevel(this.minecraft.level.dimension()))),
            this.minecraft.level
         );
   }

   @Nullable
   private LevelChunk getServerChunk() {
      if (this.minecraft.level != null && this.lastPos != null) {
         if (this.serverChunk == null) {
            ServerLevel $$0 = this.getServerLevel();
            if ($$0 == null) {
               return null;
            }

            this.serverChunk = $$0.getChunkSource()
               .getChunkFuture(this.lastPos.x, this.lastPos.z, ChunkStatus.FULL, false)
               .thenApply($$0x -> (LevelChunk)$$0x.orElse(null));
         }

         return (LevelChunk)this.serverChunk.getNow(null);
      } else {
         return null;
      }
   }

   @Nullable
   private LevelChunk getClientChunk() {
      if (this.minecraft.level != null && this.lastPos != null) {
         if (this.clientChunk == null) {
            this.clientChunk = this.minecraft.level.getChunk(this.lastPos.x, this.lastPos.z);
         }

         return this.clientChunk;
      } else {
         return null;
      }
   }

   public boolean showDebugScreen() {
      DebugScreenEntryList $$0 = this.minecraft.debugEntries;
      return ($$0.isF3Visible() || !$$0.getCurrentlyEnabled().isEmpty()) && (!this.minecraft.options.hideGui || this.minecraft.screen != null);
   }

   public boolean showProfilerChart() {
      return this.minecraft.debugEntries.isF3Visible() && this.renderProfilerChart;
   }

   public boolean showNetworkCharts() {
      return this.minecraft.debugEntries.isF3Visible() && this.renderNetworkCharts;
   }

   public boolean showFpsCharts() {
      return this.minecraft.debugEntries.isF3Visible() && this.renderFpsCharts;
   }

   public void toggleNetworkCharts() {
      this.renderNetworkCharts = !this.minecraft.debugEntries.isF3Visible() || !this.renderNetworkCharts;
      if (this.renderNetworkCharts) {
         this.minecraft.debugEntries.setF3Visible(true);
         this.renderFpsCharts = false;
      }
   }

   public void toggleFpsCharts() {
      this.renderFpsCharts = !this.minecraft.debugEntries.isF3Visible() || !this.renderFpsCharts;
      if (this.renderFpsCharts) {
         this.minecraft.debugEntries.setF3Visible(true);
         this.renderNetworkCharts = false;
      }
   }

   public void toggleProfilerChart() {
      this.renderProfilerChart = !this.minecraft.debugEntries.isF3Visible() || !this.renderProfilerChart;
      if (this.renderProfilerChart) {
         this.minecraft.debugEntries.setF3Visible(true);
      }
   }

   public void logFrameDuration(long $$0) {
      this.frameTimeLogger.logSample($$0);
   }

   public LocalSampleLogger getTickTimeLogger() {
      return this.tickTimeLogger;
   }

   public LocalSampleLogger getPingLogger() {
      return this.pingLogger;
   }

   public LocalSampleLogger getBandwidthLogger() {
      return this.bandwidthLogger;
   }

   public ProfilerPieChart getProfilerPieChart() {
      return this.profilerPieChart;
   }

   public void logRemoteSample(long[] $$0, RemoteDebugSampleType $$1) {
      LocalSampleLogger $$2 = (LocalSampleLogger)this.remoteSupportingLoggers.get($$1);
      if ($$2 != null) {
         $$2.logFullSample($$0);
      }
   }

   public void reset() {
      this.tickTimeLogger.reset();
      this.pingLogger.reset();
      this.bandwidthLogger.reset();
   }

   public void render3dCrosshair(Camera $$0) {
      Matrix4fStack $$1 = RenderSystem.getModelViewStack();
      $$1.pushMatrix();
      $$1.translate(0.0F, 0.0F, -1.0F);
      $$1.rotateX($$0.getXRot() * (float) (Math.PI / 180.0));
      $$1.rotateY($$0.getYRot() * (float) (Math.PI / 180.0));
      float $$2 = 0.01F * (float)this.minecraft.getWindow().getGuiScale();
      $$1.scale(-$$2, $$2, -$$2);
      RenderPipeline $$3 = RenderPipelines.LINES;
      RenderTarget $$4 = Minecraft.getInstance().getMainRenderTarget();
      GpuTextureView $$5 = $$4.getColorTextureView();
      GpuTextureView $$6 = $$4.getDepthTextureView();
      GpuBuffer $$7 = this.crosshairIndicies.getBuffer(18);
      GpuBufferSlice[] $$8 = RenderSystem.getDynamicUniforms()
         .writeTransforms(
            new DynamicUniforms.Transform(new Matrix4f($$1), new Vector4f(0.0F, 0.0F, 0.0F, 1.0F), new Vector3f(), new Matrix4f(), 4.0F),
            new DynamicUniforms.Transform(new Matrix4f($$1), new Vector4f(1.0F, 1.0F, 1.0F, 1.0F), new Vector3f(), new Matrix4f(), 2.0F)
         );

      try (RenderPass $$9 = RenderSystem.getDevice()
            .createCommandEncoder()
            .createRenderPass(() -> "3d crosshair", $$5, OptionalInt.empty(), $$6, OptionalDouble.empty())) {
         $$9.setPipeline($$3);
         RenderSystem.bindDefaultUniforms($$9);
         $$9.setVertexBuffer(0, this.crosshairBuffer);
         $$9.setIndexBuffer($$7, this.crosshairIndicies.type());
         $$9.setUniform("DynamicTransforms", $$8[0]);
         $$9.drawIndexed(0, 0, 18, 1);
         $$9.setUniform("DynamicTransforms", $$8[1]);
         $$9.drawIndexed(0, 0, 18, 1);
      }

      $$1.popMatrix();
   }
}
