package net.minecraft.client.gui.components.debug;

import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.LongSets;
import java.util.List;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

public class DebugEntryPosition implements DebugScreenEntry {
   public static final ResourceLocation GROUP = ResourceLocation.withDefaultNamespace("position");

   @Override
   public void display(DebugScreenDisplayer $$0, @Nullable Level $$1, @Nullable LevelChunk $$2, @Nullable LevelChunk $$3) {
      Minecraft $$4 = Minecraft.getInstance();
      Entity $$5 = $$4.getCameraEntity();
      if ($$5 != null) {
         BlockPos $$6 = $$4.getCameraEntity().blockPosition();
         ChunkPos $$7 = new ChunkPos($$6);
         Direction $$8 = $$5.getDirection();

         String $$9 = switch($$8) {
            case NORTH -> "Towards negative Z";
            case SOUTH -> "Towards positive Z";
            case WEST -> "Towards negative X";
            case EAST -> "Towards positive X";
            default -> "Invalid";
         };
         LongSet $$10 = (LongSet)($$1 instanceof ServerLevel ? ((ServerLevel)$$1).getForceLoadedChunks() : LongSets.EMPTY_SET);
         $$0.addToGroup(
            GROUP,
            List.of(
               String.format(Locale.ROOT, "XYZ: %.3f / %.5f / %.3f", $$4.getCameraEntity().getX(), $$4.getCameraEntity().getY(), $$4.getCameraEntity().getZ()),
               String.format(Locale.ROOT, "Block: %d %d %d", $$6.getX(), $$6.getY(), $$6.getZ()),
               String.format(
                  Locale.ROOT,
                  "Chunk: %d %d %d [%d %d in r.%d.%d.mca]",
                  $$7.x,
                  SectionPos.blockToSectionCoord($$6.getY()),
                  $$7.z,
                  $$7.getRegionLocalX(),
                  $$7.getRegionLocalZ(),
                  $$7.getRegionX(),
                  $$7.getRegionZ()
               ),
               String.format(Locale.ROOT, "Facing: %s (%s) (%.1f / %.1f)", $$8, $$9, Mth.wrapDegrees($$5.getYRot()), Mth.wrapDegrees($$5.getXRot())),
               $$4.level.dimension().location() + " FC: " + $$10.size()
            )
         );
      }
   }
}
