package net.minecraft.client.gui.components.debug;

import javax.annotation.Nullable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

public class DebugEntryNoop implements DebugScreenEntry {
   private final boolean isAllowedWithReducedDebugInfo;

   public DebugEntryNoop() {
      this(false);
   }

   public DebugEntryNoop(boolean $$0) {
      this.isAllowedWithReducedDebugInfo = $$0;
   }

   @Override
   public void display(DebugScreenDisplayer $$0, @Nullable Level $$1, @Nullable LevelChunk $$2, @Nullable LevelChunk $$3) {
   }

   @Override
   public boolean isAllowed(boolean $$0) {
      return this.isAllowedWithReducedDebugInfo || !$$0;
   }

   @Override
   public DebugEntryCategory category() {
      return DebugEntryCategory.RENDERER;
   }
}
