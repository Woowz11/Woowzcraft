package net.minecraft.client.gui.components.debug;

import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

public class DebugEntryFps implements DebugScreenEntry {
   @Override
   public void display(DebugScreenDisplayer $$0, @Nullable Level $$1, @Nullable LevelChunk $$2, @Nullable LevelChunk $$3) {
      Minecraft $$4 = Minecraft.getInstance();
      int $$5 = $$4.getFramerateLimitTracker().getFramerateLimit();
      Options $$6 = $$4.options;
      $$0.addPriorityLine(String.format(Locale.ROOT, "%d fps T: %s%s", $$4.getFps(), $$5 == 260 ? "inf" : $$5, $$6.enableVsync().get() ? " vsync" : ""));
   }

   @Override
   public boolean isAllowed(boolean $$0) {
      return true;
   }
}
