package net.minecraft.client.gui.screens;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.multiplayer.LevelLoadTracker;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.blockentity.AbstractEndPortalRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.progress.ChunkLoadStatusView;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.status.ChunkStatus;

public class LevelLoadingScreen extends Screen {
   private static final Component DOWNLOADING_TERRAIN_TEXT = Component.translatable("multiplayer.downloadingTerrain");
   private static final Component READY_TO_PLAY_TEXT = Component.translatable("narrator.ready_to_play");
   private static final long NARRATION_DELAY_MS = 2000L;
   private static final int PROGRESS_BAR_WIDTH = 200;
   private LevelLoadTracker loadTracker;
   private float smoothedProgress;
   private long lastNarration = -1L;
   private LevelLoadingScreen.Reason reason;
   @Nullable
   private TextureAtlasSprite cachedNetherPortalSprite;
   private static final Object2IntMap<ChunkStatus> COLORS = Util.make(new Object2IntOpenHashMap<>(), $$0 -> {
      $$0.defaultReturnValue(0);
      $$0.put(ChunkStatus.EMPTY, 5526612);
      $$0.put(ChunkStatus.STRUCTURE_STARTS, 10066329);
      $$0.put(ChunkStatus.STRUCTURE_REFERENCES, 6250897);
      $$0.put(ChunkStatus.BIOMES, 8434258);
      $$0.put(ChunkStatus.NOISE, 13750737);
      $$0.put(ChunkStatus.SURFACE, 7497737);
      $$0.put(ChunkStatus.CARVERS, 3159410);
      $$0.put(ChunkStatus.FEATURES, 2213376);
      $$0.put(ChunkStatus.INITIALIZE_LIGHT, 13421772);
      $$0.put(ChunkStatus.LIGHT, 16769184);
      $$0.put(ChunkStatus.SPAWN, 15884384);
      $$0.put(ChunkStatus.FULL, 16777215);
   });

   public LevelLoadingScreen(LevelLoadTracker $$0, LevelLoadingScreen.Reason $$1) {
      super(GameNarrator.NO_TITLE);
      this.loadTracker = $$0;
      this.reason = $$1;
   }

   public void update(LevelLoadTracker $$0, LevelLoadingScreen.Reason $$1) {
      this.loadTracker = $$0;
      this.reason = $$1;
   }

   @Override
   public boolean shouldCloseOnEsc() {
      return false;
   }

   @Override
   protected boolean shouldNarrateNavigation() {
      return false;
   }

   @Override
   protected void updateNarratedWidget(NarrationElementOutput $$0) {
      if (this.loadTracker.hasProgress()) {
         $$0.add(NarratedElementType.TITLE, Component.translatable("loading.progress", Mth.floor(this.loadTracker.serverProgress() * 100.0F)));
      }
   }

   @Override
   public void tick() {
      super.tick();
      this.smoothedProgress += (this.loadTracker.serverProgress() - this.smoothedProgress) * 0.2F;
      if (this.loadTracker.isLevelReady()) {
         this.onClose();
      }
   }

   @Override
   public void render(GuiGraphics $$0, int $$1, int $$2, float $$3) {
      super.render($$0, $$1, $$2, $$3);
      long $$4 = Util.getMillis();
      if ($$4 - this.lastNarration > 2000L) {
         this.lastNarration = $$4;
         this.triggerImmediateNarration(true);
      }

      int $$5 = this.width / 2;
      int $$6 = this.height / 2;
      ChunkLoadStatusView $$7 = this.loadTracker.statusView();
      int $$9;
      if ($$7 != null) {
         int $$8 = 2;
         renderChunks($$0, $$5, $$6, 2, 0, $$7);
         $$9 = $$6 - $$7.radius() * 2 - 9 * 3;
      } else {
         $$9 = $$6 - 50;
      }

      $$0.drawCenteredString(this.font, DOWNLOADING_TERRAIN_TEXT, $$5, $$9, -1);
      if (this.loadTracker.hasProgress()) {
         this.drawProgressBar($$0, $$5 - 100, $$9 + 9 + 3, 200, 2, this.smoothedProgress);
      }
   }

   private void drawProgressBar(GuiGraphics $$0, int $$1, int $$2, int $$3, int $$4, float $$5) {
      $$0.fill($$1, $$2, $$1 + $$3, $$2 + $$4, -16777216);
      $$0.fill($$1, $$2, $$1 + Math.round($$5 * (float)$$3), $$2 + $$4, -16711936);
   }

   public static void renderChunks(GuiGraphics $$0, int $$1, int $$2, int $$3, int $$4, ChunkLoadStatusView $$5) {
      int $$6 = $$3 + $$4;
      int $$7 = $$5.radius() * 2 + 1;
      int $$8 = $$7 * $$6 - $$4;
      int $$9 = $$1 - $$8 / 2;
      int $$10 = $$2 - $$8 / 2;
      if (SharedConstants.DEBUG_CHUNKS) {
         int $$11 = $$6 / 2 + 1;
         $$0.fill($$1 - $$11, $$2 - $$11, $$1 + $$11, $$2 + $$11, -65536);
      }

      for(int $$12 = 0; $$12 < $$7; ++$$12) {
         for(int $$13 = 0; $$13 < $$7; ++$$13) {
            ChunkStatus $$14 = $$5.get($$12, $$13);
            int $$15 = $$9 + $$12 * $$6;
            int $$16 = $$10 + $$13 * $$6;
            $$0.fill($$15, $$16, $$15 + $$3, $$16 + $$3, ARGB.opaque(COLORS.getInt($$14)));
         }
      }
   }

   @Override
   public void renderBackground(GuiGraphics $$0, int $$1, int $$2, float $$3) {
      switch(this.reason.ordinal()) {
         case 0:
            $$0.blitSprite(RenderPipelines.GUI_OPAQUE_TEXTURED_BACKGROUND, this.getNetherPortalSprite(), 0, 0, $$0.guiWidth(), $$0.guiHeight());
            break;
         case 1:
            TextureManager $$4 = Minecraft.getInstance().getTextureManager();
            TextureSetup $$5 = TextureSetup.doubleTexture(
               $$4.getTexture(AbstractEndPortalRenderer.END_SKY_LOCATION).getTextureView(),
               $$4.getTexture(AbstractEndPortalRenderer.END_PORTAL_LOCATION).getTextureView()
            );
            $$0.fill(RenderPipelines.END_PORTAL, $$5, 0, 0, this.width, this.height);
            break;
         case 2:
            this.renderPanorama($$0, $$3);
            this.renderBlurredBackground($$0);
            this.renderMenuBackground($$0);
      }
   }

   private TextureAtlasSprite getNetherPortalSprite() {
      if (this.cachedNetherPortalSprite != null) {
         return this.cachedNetherPortalSprite;
      } else {
         this.cachedNetherPortalSprite = this.minecraft.getBlockRenderer().getBlockModelShaper().getParticleIcon(Blocks.NETHER_PORTAL.defaultBlockState());
         return this.cachedNetherPortalSprite;
      }
   }

   @Override
   public void onClose() {
      this.minecraft.getNarrator().saySystemNow(READY_TO_PLAY_TEXT);
      super.onClose();
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   public static enum Reason {
      NETHER_PORTAL,
      END_PORTAL,
      OTHER;
   }
}
