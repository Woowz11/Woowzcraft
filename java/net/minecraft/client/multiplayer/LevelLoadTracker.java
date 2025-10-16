package net.minecraft.client.multiplayer;

import com.mojang.logging.LogUtils;
import java.util.concurrent.TimeUnit;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.progress.ChunkLoadStatusView;
import net.minecraft.server.level.progress.LevelLoadListener;
import net.minecraft.server.level.progress.LevelLoadProgressTracker;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import org.slf4j.Logger;

public class LevelLoadTracker implements LevelLoadListener {
   static final Logger LOGGER = LogUtils.getLogger();
   private static final long CLIENT_WAIT_TIMEOUT_MS = TimeUnit.SECONDS.toMillis(30L);
   public static final long LEVEL_LOAD_CLOSE_DELAY_MS = 500L;
   private final LevelLoadProgressTracker serverProgressTracker = new LevelLoadProgressTracker(true);
   @Nullable
   private ChunkLoadStatusView serverChunkStatusView;
   @Nullable
   private volatile LevelLoadListener.Stage serverStage;
   @Nullable
   private LevelLoadTracker.ClientState clientState;
   private final long closeDelayMs;

   public LevelLoadTracker() {
      this(0L);
   }

   public LevelLoadTracker(long $$0) {
      this.closeDelayMs = $$0;
   }

   public void setServerChunkStatusView(ChunkLoadStatusView $$0) {
      this.serverChunkStatusView = $$0;
   }

   public void startClientLoad(LocalPlayer $$0, ClientLevel $$1, LevelRenderer $$2) {
      this.clientState = new LevelLoadTracker.WaitingForServer($$0, $$1, $$2, Util.getMillis() + CLIENT_WAIT_TIMEOUT_MS);
   }

   public void tickClientLoad() {
      if (this.clientState != null) {
         this.clientState = this.clientState.tick();
      }
   }

   // $VF: Could not properly define all variable types!
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public boolean isLevelReady() {
      LevelLoadTracker.ClientState var4 = this.clientState;
      if (var4 instanceof LevelLoadTracker.ClientLevelReady var3) {
         long var10000 = var3;

         try {
            var10000 = var10000.readyAt();
         } catch (Throwable var7) {
            throw new MatchException(var7.toString(), var7);
         }

         long var5 = var10000;
         if (Util.getMillis() >= var5 + this.closeDelayMs) {
            return true;
         }
      }

      return false;
   }

   public void loadingPacketsReceived() {
      if (this.clientState != null) {
         this.clientState = this.clientState.loadingPacketsReceived();
      }
   }

   @Override
   public void start(LevelLoadListener.Stage $$0, int $$1) {
      this.serverProgressTracker.start($$0, $$1);
      this.serverStage = $$0;
   }

   @Override
   public void update(LevelLoadListener.Stage $$0, int $$1, int $$2) {
      this.serverProgressTracker.update($$0, $$1, $$2);
   }

   @Override
   public void finish(LevelLoadListener.Stage $$0) {
      this.serverProgressTracker.finish($$0);
   }

   @Override
   public void updateFocus(ResourceKey<Level> $$0, ChunkPos $$1) {
      if (this.serverChunkStatusView != null) {
         this.serverChunkStatusView.moveTo($$0, $$1);
      }
   }

   @Nullable
   public ChunkLoadStatusView statusView() {
      return this.serverChunkStatusView;
   }

   public float serverProgress() {
      return this.serverProgressTracker.get();
   }

   public boolean hasProgress() {
      return this.serverStage != null;
   }

   static record ClientLevelReady(long readyAt) implements LevelLoadTracker.ClientState {
   }

   sealed interface ClientState permits LevelLoadTracker.WaitingForServer, LevelLoadTracker.WaitingForPlayerChunk, LevelLoadTracker.ClientLevelReady {
      default LevelLoadTracker.ClientState tick() {
         return this;
      }

      default LevelLoadTracker.ClientState loadingPacketsReceived() {
         return this;
      }
   }

   static record WaitingForPlayerChunk(LocalPlayer player, ClientLevel level, LevelRenderer levelRenderer, long timeoutAfter)
      implements LevelLoadTracker.ClientState {
      @Override
      public LevelLoadTracker.ClientState tick() {
         return (LevelLoadTracker.ClientState)(this.isReady() ? new LevelLoadTracker.ClientLevelReady(Util.getMillis()) : this);
      }

      private boolean isReady() {
         if (Util.getMillis() > this.timeoutAfter) {
            LevelLoadTracker.LOGGER.warn("Timed out while waiting for the client to load chunks, letting the player into the world anyway");
            return true;
         } else {
            BlockPos $$0 = this.player.blockPosition();
            return !this.level.isOutsideBuildHeight($$0.getY()) && !this.player.isSpectator() && this.player.isAlive()
               ? this.levelRenderer.isSectionCompiled($$0)
               : true;
         }
      }
   }

   static record WaitingForServer(LocalPlayer player, ClientLevel level, LevelRenderer levelRenderer, long timeoutAfter)
      implements LevelLoadTracker.ClientState {
      @Override
      public LevelLoadTracker.ClientState loadingPacketsReceived() {
         return new LevelLoadTracker.WaitingForPlayerChunk(this.player, this.level, this.levelRenderer, this.timeoutAfter);
      }
   }
}
