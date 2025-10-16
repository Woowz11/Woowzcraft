package net.minecraft.client.gui.components.debug;

import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

public class DebugEntryChunkSourceStats implements DebugScreenEntry {
   @Override
   public void display(DebugScreenDisplayer $$0, @Nullable Level $$1, @Nullable LevelChunk $$2, @Nullable LevelChunk $$3) {
      Minecraft $$4 = Minecraft.getInstance();
      if ($$4.level != null) {
         $$0.addLine($$4.level.gatherChunkSourceStats());
      }

      if ($$1 != null && $$1 != $$4.level) {
         $$0.addLine($$1.gatherChunkSourceStats());
      }
   }

   @Override
   public boolean isAllowed(boolean $$0) {
      return true;
   }
}
