package net.minecraft.client.gui.components.debug;

import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

public class DebugEntryPostEffect implements DebugScreenEntry {
   @Override
   public void display(DebugScreenDisplayer $$0, @Nullable Level $$1, @Nullable LevelChunk $$2, @Nullable LevelChunk $$3) {
      Minecraft $$4 = Minecraft.getInstance();
      ResourceLocation $$5 = $$4.gameRenderer.currentPostEffect();
      if ($$5 != null) {
         $$0.addLine("Post: " + $$5);
      }
   }
}
