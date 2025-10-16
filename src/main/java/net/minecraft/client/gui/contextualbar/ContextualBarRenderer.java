package net.minecraft.client.gui.contextualbar;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public interface ContextualBarRenderer {
   int WIDTH = 182;
   int HEIGHT = 5;
   int MARGIN_BOTTOM = 24;
   ContextualBarRenderer EMPTY = new ContextualBarRenderer() {
      @Override
      public void renderBackground(GuiGraphics $$0, DeltaTracker $$1) {
      }

      @Override
      public void render(GuiGraphics $$0, DeltaTracker $$1) {
      }
   };

   default int left(Window $$0) {
      return ($$0.getGuiScaledWidth() - 182) / 2;
   }

   default int top(Window $$0) {
      return $$0.getGuiScaledHeight() - 24 - 5;
   }

   void renderBackground(GuiGraphics var1, DeltaTracker var2);

   void render(GuiGraphics var1, DeltaTracker var2);

   static void renderExperienceLevel(GuiGraphics $$0, Font $$1, int $$2) {
      Component $$3 = Component.translatable("gui.experience.level", $$2);
      int $$4 = ($$0.guiWidth() - $$1.width($$3)) / 2;
      int $$5 = $$0.guiHeight() - 24 - 9 - 2;
      $$0.drawString($$1, $$3, $$4 + 1, $$5, -16777216, false);
      $$0.drawString($$1, $$3, $$4 - 1, $$5, -16777216, false);
      $$0.drawString($$1, $$3, $$4, $$5 + 1, -16777216, false);
      $$0.drawString($$1, $$3, $$4, $$5 - 1, -16777216, false);
      $$0.drawString($$1, $$3, $$4, $$5, -8323296, false);
   }
}
