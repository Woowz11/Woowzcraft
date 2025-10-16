package net.minecraft.client.gui.components.debug;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.lighting.LevelLightEngine;

public class DebugEntryLight implements DebugScreenEntry {
   public static final ResourceLocation GROUP = ResourceLocation.withDefaultNamespace("light");

   @Override
   public void display(DebugScreenDisplayer $$0, @Nullable Level $$1, @Nullable LevelChunk $$2, @Nullable LevelChunk $$3) {
      Minecraft $$4 = Minecraft.getInstance();
      Entity $$5 = $$4.getCameraEntity();
      if ($$5 != null && $$4.level != null) {
         BlockPos $$6 = $$5.blockPosition();
         int $$7 = $$4.level.getChunkSource().getLightEngine().getRawBrightness($$6, 0);
         int $$8 = $$4.level.getBrightness(LightLayer.SKY, $$6);
         int $$9 = $$4.level.getBrightness(LightLayer.BLOCK, $$6);
         String $$10 = "Client Light: " + $$7 + " (" + $$8 + " sky, " + $$9 + " block)";
         if (SharedConstants.DEBUG_SHOW_SERVER_DEBUG_VALUES) {
            String $$12;
            if ($$3 != null) {
               LevelLightEngine $$11 = $$3.getLevel().getLightEngine();
               $$12 = "Server Light: ("
                  + $$11.getLayerListener(LightLayer.SKY).getLightValue($$6)
                  + " sky, "
                  + $$11.getLayerListener(LightLayer.BLOCK).getLightValue($$6)
                  + " block)";
            } else {
               $$12 = "Server Light: (?? sky, ?? block)";
            }

            $$0.addToGroup(GROUP, List.of($$10, $$12));
         } else {
            $$0.addToGroup(GROUP, $$10);
         }
      }
   }
}
