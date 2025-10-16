package net.minecraft.client.gui.components.debug;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.RandomState;

public class DebugEntryChunkGeneration implements DebugScreenEntry {
   private static final ResourceLocation GROUP = ResourceLocation.withDefaultNamespace("chunk_generation");

   @Override
   public void display(DebugScreenDisplayer $$0, @Nullable Level $$1, @Nullable LevelChunk $$2, @Nullable LevelChunk $$3) {
      Minecraft $$4 = Minecraft.getInstance();
      Entity $$5 = $$4.getCameraEntity();
      ServerLevel $$6 = $$1 instanceof ServerLevel ? (ServerLevel)$$1 : null;
      if ($$5 != null && $$6 != null) {
         BlockPos $$7 = $$5.blockPosition();
         ServerChunkCache $$8 = $$6.getChunkSource();
         List<String> $$9 = new ArrayList();
         ChunkGenerator $$10 = $$8.getGenerator();
         RandomState $$11 = $$8.randomState();
         $$10.addDebugScreenInfo($$9, $$11, $$7);
         Climate.Sampler $$12 = $$11.sampler();
         BiomeSource $$13 = $$10.getBiomeSource();
         $$13.addDebugInfo($$9, $$7, $$12);
         if ($$3 != null && $$3.isOldNoiseGeneration()) {
            $$9.add("Blending: Old");
         }

         $$0.addToGroup(GROUP, $$9);
      }
   }
}
