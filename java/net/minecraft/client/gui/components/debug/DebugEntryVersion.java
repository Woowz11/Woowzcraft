package net.minecraft.client.gui.components.debug;

import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.client.ClientBrandRetriever;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

class DebugEntryVersion implements DebugScreenEntry {
   @Override
   public void display(DebugScreenDisplayer $$0, @Nullable Level $$1, @Nullable LevelChunk $$2, @Nullable LevelChunk $$3) {
      $$0.addPriorityLine(
         "Minecraft "
            + SharedConstants.getCurrentVersion().name()
            + " ("
            + Minecraft.getInstance().getLaunchedVersion()
            + "/"
            + ClientBrandRetriever.getClientModName()
            + ")"
      );
   }

   @Override
   public boolean isAllowed(boolean $$0) {
      return true;
   }
}
