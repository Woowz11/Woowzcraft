package net.minecraft.client.gui.components.debug;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.chunk.LevelChunk;

public class DebugEntrySpawnCounts implements DebugScreenEntry {
   @Override
   public void display(DebugScreenDisplayer $$0, @Nullable Level $$1, @Nullable LevelChunk $$2, @Nullable LevelChunk $$3) {
      Minecraft $$4 = Minecraft.getInstance();
      Entity $$5 = $$4.getCameraEntity();
      ServerLevel $$6 = $$1 instanceof ServerLevel ? (ServerLevel)$$1 : null;
      if ($$5 != null && $$6 != null) {
         ServerChunkCache $$7 = $$6.getChunkSource();
         NaturalSpawner.SpawnState $$8 = $$7.getLastSpawnState();
         if ($$8 != null) {
            Object2IntMap<MobCategory> $$9 = $$8.getMobCategoryCounts();
            int $$10 = $$8.getSpawnableChunkCount();
            $$0.addLine(
               "SC: "
                  + $$10
                  + ", "
                  + (String)Stream.of(MobCategory.values())
                     .map($$1x -> Character.toUpperCase($$1x.getName().charAt(0)) + ": " + $$9.getInt($$1x))
                     .collect(Collectors.joining(", "))
            );
         }
      }
   }
}
