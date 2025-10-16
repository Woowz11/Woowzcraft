package net.minecraft.client.gui.components.debug;

import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

public class DebugEntryLocalDifficulty implements DebugScreenEntry {
   @Override
   public void display(DebugScreenDisplayer $$0, @Nullable Level $$1, @Nullable LevelChunk $$2, @Nullable LevelChunk $$3) {
      Minecraft $$4 = Minecraft.getInstance();
      Entity $$5 = $$4.getCameraEntity();
      if ($$5 != null && $$4.level != null && $$3 != null && $$1 != null) {
         BlockPos $$6 = $$5.blockPosition();
         if ($$4.level.isInsideBuildHeight($$6.getY())) {
            float $$7 = $$1.getMoonBrightness();
            long $$8 = $$3.getInhabitedTime();
            DifficultyInstance $$9 = new DifficultyInstance($$1.getDifficulty(), $$1.getDayTime(), $$8, $$7);
            $$0.addLine(
               String.format(
                  Locale.ROOT,
                  "Local Difficulty: %.2f // %.2f (Day %d)",
                  $$9.getEffectiveDifficulty(),
                  $$9.getSpecialMultiplier(),
                  $$4.level.getDayTime() / 24000L
               )
            );
         }
      }
   }
}
