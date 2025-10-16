package net.minecraft.client.gui.components.debug;

import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

public class DebugEntrySectionPosition implements DebugScreenEntry {
   @Override
   public void display(DebugScreenDisplayer $$0, @Nullable Level $$1, @Nullable LevelChunk $$2, @Nullable LevelChunk $$3) {
      Minecraft $$4 = Minecraft.getInstance();
      Entity $$5 = $$4.getCameraEntity();
      if ($$5 != null) {
         BlockPos $$6 = $$4.getCameraEntity().blockPosition();
         $$0.addToGroup(
            DebugEntryPosition.GROUP, String.format(Locale.ROOT, "Section-relative: %02d %02d %02d", $$6.getX() & 15, $$6.getY() & 15, $$6.getZ() & 15)
         );
      }
   }

   @Override
   public boolean isAllowed(boolean $$0) {
      return true;
   }
}
