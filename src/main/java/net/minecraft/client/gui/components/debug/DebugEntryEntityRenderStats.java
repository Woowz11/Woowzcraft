package net.minecraft.client.gui.components.debug;

import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

public class DebugEntryEntityRenderStats implements DebugScreenEntry {
   @Override
   public void display(DebugScreenDisplayer $$0, @Nullable Level $$1, @Nullable LevelChunk $$2, @Nullable LevelChunk $$3) {
      String $$4 = Minecraft.getInstance().levelRenderer.getEntityStatistics();
      if ($$4 != null) {
         $$0.addLine($$4);
      }
   }

   @Override
   public boolean isAllowed(boolean $$0) {
      return true;
   }
}
