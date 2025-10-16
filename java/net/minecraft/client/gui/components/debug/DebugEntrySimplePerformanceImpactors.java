package net.minecraft.client.gui.components.debug;

import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

public class DebugEntrySimplePerformanceImpactors implements DebugScreenEntry {
   @Override
   public void display(DebugScreenDisplayer $$0, @Nullable Level $$1, @Nullable LevelChunk $$2, @Nullable LevelChunk $$3) {
      Minecraft $$4 = Minecraft.getInstance();
      Options $$5 = $$4.options;
      $$0.addLine(
         String.format(
            Locale.ROOT,
            "%s%s B: %d",
            $$5.graphicsMode().get(),
            $$5.cloudStatus().get() == CloudStatus.OFF ? "" : ($$5.cloudStatus().get() == CloudStatus.FAST ? " fast-clouds" : " fancy-clouds"),
            $$5.biomeBlendRadius().get()
         )
      );
   }

   @Override
   public boolean isAllowed(boolean $$0) {
      return true;
   }
}
