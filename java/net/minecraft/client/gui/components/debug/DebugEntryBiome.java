package net.minecraft.client.gui.components.debug;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.LevelChunk;

public class DebugEntryBiome implements DebugScreenEntry {
   private static final ResourceLocation GROUP = ResourceLocation.withDefaultNamespace("biome");

   @Override
   public void display(DebugScreenDisplayer $$0, @Nullable Level $$1, @Nullable LevelChunk $$2, @Nullable LevelChunk $$3) {
      Minecraft $$4 = Minecraft.getInstance();
      Entity $$5 = $$4.getCameraEntity();
      if ($$5 != null && $$4.level != null) {
         BlockPos $$6 = $$5.blockPosition();
         if ($$4.level.isInsideBuildHeight($$6.getY())) {
            if (SharedConstants.DEBUG_SHOW_SERVER_DEBUG_VALUES && $$1 instanceof ServerLevel) {
               $$0.addToGroup(GROUP, List.of("Biome: " + printBiome($$4.level.getBiome($$6)), "Server Biome: " + printBiome($$1.getBiome($$6))));
            } else {
               $$0.addLine("Biome: " + printBiome($$4.level.getBiome($$6)));
            }
         }
      }
   }

   private static String printBiome(Holder<Biome> $$0) {
      return $$0.unwrap().map($$0x -> $$0x.location().toString(), $$0x -> "[unregistered " + $$0x + "]");
   }
}
