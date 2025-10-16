package net.minecraft.client.gui.components.debug;

import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

public class DebugEntryGpuUtilization implements DebugScreenEntry {
   @Override
   public void display(DebugScreenDisplayer $$0, @Nullable Level $$1, @Nullable LevelChunk $$2, @Nullable LevelChunk $$3) {
      Minecraft $$4 = Minecraft.getInstance();
      String $$5 = "GPU: " + ($$4.getGpuUtilization() > 100.0 ? ChatFormatting.RED + "100%" : Math.round($$4.getGpuUtilization()) + "%");
      $$0.addLine($$5);
   }

   @Override
   public boolean isAllowed(boolean $$0) {
      return true;
   }
}
