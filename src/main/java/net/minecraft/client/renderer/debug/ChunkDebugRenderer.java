package net.minecraft.client.renderer.debug;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientChunkCache;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

public class ChunkDebugRenderer implements DebugRenderer.SimpleDebugRenderer {
   final Minecraft minecraft;
   private double lastUpdateTime = Double.MIN_VALUE;
   private final int radius = 12;
   @Nullable
   private ChunkDebugRenderer.ChunkData data;

   public ChunkDebugRenderer(Minecraft $$0) {
      this.minecraft = $$0;
   }

   @Override
   public void render(PoseStack $$0, MultiBufferSource $$1, double $$2, double $$3, double $$4, DebugValueAccess $$5, Frustum $$6) {
      double $$7 = (double)Util.getNanos();
      if ($$7 - this.lastUpdateTime > 3.0E9) {
         this.lastUpdateTime = $$7;
         IntegratedServer $$8 = this.minecraft.getSingleplayerServer();
         if ($$8 != null) {
            this.data = new ChunkDebugRenderer.ChunkData(this, $$8, $$2, $$4);
         } else {
            this.data = null;
         }
      }

      if (this.data != null) {
         Map<ChunkPos, String> $$9 = (Map)this.data.serverData.getNow(null);
         double $$10 = this.minecraft.gameRenderer.getMainCamera().getPosition().y * 0.85;

         for(Entry<ChunkPos, String> $$11 : this.data.clientData.entrySet()) {
            ChunkPos $$12 = (ChunkPos)$$11.getKey();
            String $$13 = (String)$$11.getValue();
            if ($$9 != null) {
               $$13 = $$13 + (String)$$9.get($$12);
            }

            String[] $$14 = $$13.split("\n");
            int $$15 = 0;

            for(String $$16 : $$14) {
               DebugRenderer.renderFloatingText(
                  $$0,
                  $$1,
                  $$16,
                  (double)SectionPos.sectionToBlockCoord($$12.x, 8),
                  $$10 + (double)$$15,
                  (double)SectionPos.sectionToBlockCoord($$12.z, 8),
                  -1,
                  0.15F,
                  true,
                  0.0F,
                  true
               );
               $$15 -= 2;
            }
         }
      }
   }

   final class ChunkData {
      final Map<ChunkPos, String> clientData;
      final CompletableFuture<Map<ChunkPos, String>> serverData;

      ChunkData(final ChunkDebugRenderer param1, final IntegratedServer param2, final double param3, final double param5) {
         ClientLevel $$3 = var1.minecraft.level;
         ResourceKey<Level> $$4 = $$3.dimension();
         int $$5 = SectionPos.posToSectionCoord($$1);
         int $$6 = SectionPos.posToSectionCoord($$2);
         Builder<ChunkPos, String> $$7 = ImmutableMap.builder();
         ClientChunkCache $$8 = $$3.getChunkSource();

         for(int $$9 = $$5 - 12; $$9 <= $$5 + 12; ++$$9) {
            for(int $$10 = $$6 - 12; $$10 <= $$6 + 12; ++$$10) {
               ChunkPos $$11 = new ChunkPos($$9, $$10);
               String $$12 = "";
               LevelChunk $$13 = $$8.getChunk($$9, $$10, false);
               $$12 = $$12 + "Client: ";
               if ($$13 == null) {
                  $$12 = $$12 + "0n/a\n";
               } else {
                  $$12 = $$12 + ($$13.isEmpty() ? " E" : "");
                  $$12 = $$12 + "\n";
               }

               $$7.put($$11, $$12);
            }
         }

         this.clientData = $$7.build();
         this.serverData = $$0.submit(() -> {
            ServerLevel $$4xx = $$0.getLevel($$4);
            if ($$4xx == null) {
               return ImmutableMap.of();
            } else {
               Builder<ChunkPos, String> $$5xx = ImmutableMap.builder();
               ServerChunkCache $$6xx = $$4xx.getChunkSource();

               for(int $$7xx = $$5 - 12; $$7xx <= $$5 + 12; ++$$7xx) {
                  for(int $$8xx = $$6 - 12; $$8xx <= $$6 + 12; ++$$8xx) {
                     ChunkPos $$9xx = new ChunkPos($$7xx, $$8xx);
                     $$5xx.put($$9xx, "Server: " + $$6xx.getChunkDebugData($$9xx));
                  }
               }

               return $$5xx.build();
            }
         });
      }
   }
}
