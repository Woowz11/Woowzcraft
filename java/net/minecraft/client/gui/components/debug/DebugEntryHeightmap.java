package net.minecraft.client.gui.components.debug;

import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;

public class DebugEntryHeightmap implements DebugScreenEntry {
   private static final Map<Heightmap.Types, String> HEIGHTMAP_NAMES = Maps.newEnumMap(
      Map.of(
         Heightmap.Types.WORLD_SURFACE_WG,
         "SW",
         Heightmap.Types.WORLD_SURFACE,
         "S",
         Heightmap.Types.OCEAN_FLOOR_WG,
         "OW",
         Heightmap.Types.OCEAN_FLOOR,
         "O",
         Heightmap.Types.MOTION_BLOCKING,
         "M",
         Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
         "ML"
      )
   );
   private static final ResourceLocation GROUP = ResourceLocation.withDefaultNamespace("heightmaps");

   @Override
   public void display(DebugScreenDisplayer $$0, @Nullable Level $$1, @Nullable LevelChunk $$2, @Nullable LevelChunk $$3) {
      Minecraft $$4 = Minecraft.getInstance();
      Entity $$5 = $$4.getCameraEntity();
      if ($$5 != null && $$4.level != null && $$2 != null) {
         BlockPos $$6 = $$5.blockPosition();
         List<String> $$7 = new ArrayList();
         StringBuilder $$8 = new StringBuilder("CH");

         for(Heightmap.Types $$9 : Heightmap.Types.values()) {
            if ($$9.sendToClient()) {
               $$8.append(" ").append((String)HEIGHTMAP_NAMES.get($$9)).append(": ").append($$2.getHeight($$9, $$6.getX(), $$6.getZ()));
            }
         }

         $$7.add($$8.toString());
         $$8.setLength(0);
         $$8.append("SH");

         for(Heightmap.Types $$10 : Heightmap.Types.values()) {
            if ($$10.keepAfterWorldgen()) {
               $$8.append(" ").append((String)HEIGHTMAP_NAMES.get($$10)).append(": ");
               if ($$3 != null) {
                  $$8.append($$3.getHeight($$10, $$6.getX(), $$6.getZ()));
               } else {
                  $$8.append("??");
               }
            }
         }

         $$7.add($$8.toString());
         $$0.addToGroup(GROUP, $$7);
      }
   }
}
