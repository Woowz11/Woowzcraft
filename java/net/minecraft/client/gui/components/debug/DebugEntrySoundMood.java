package net.minecraft.client.gui.components.debug;

import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

public class DebugEntrySoundMood implements DebugScreenEntry {
   @Override
   public void display(DebugScreenDisplayer $$0, @Nullable Level $$1, @Nullable LevelChunk $$2, @Nullable LevelChunk $$3) {
      Minecraft $$4 = Minecraft.getInstance();
      if ($$4.player != null) {
         $$0.addLine($$4.getSoundManager().getDebugString() + String.format(Locale.ROOT, " (Mood %d%%)", Math.round($$4.player.getCurrentMood() * 100.0F)));
      }
   }
}
