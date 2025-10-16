package net.minecraft.client.gui.screens.inventory.tooltip;

import java.lang.runtime.SwitchBootstraps;
import java.util.Objects;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.inventory.tooltip.BundleTooltip;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

public interface ClientTooltipComponent {
   static ClientTooltipComponent create(FormattedCharSequence $$0) {
      return new ClientTextTooltip($$0);
   }

   static ClientTooltipComponent create(TooltipComponent $$0) {
      Objects.requireNonNull($$0);
      byte var2 = 0;
      Object var10000;
      switch(SwitchBootstraps.typeSwitch<"typeSwitch",BundleTooltip,ClientActivePlayersTooltip.ActivePlayersTooltip>($$0, var2)) {
         case 0:
            BundleTooltip $$1 = (BundleTooltip)$$0;
            var10000 = new ClientBundleTooltip($$1.contents());
            break;
         case 1:
            ClientActivePlayersTooltip.ActivePlayersTooltip $$2 = (ClientActivePlayersTooltip.ActivePlayersTooltip)$$0;
            var10000 = new ClientActivePlayersTooltip($$2);
            break;
         default:
            throw new IllegalArgumentException("Unknown TooltipComponent");
      }

      return (ClientTooltipComponent)var10000;
   }

   int getHeight(Font var1);

   int getWidth(Font var1);

   default boolean showTooltipWithItemInHand() {
      return false;
   }

   default void renderText(GuiGraphics $$0, Font $$1, int $$2, int $$3) {
   }

   default void renderImage(Font $$0, int $$1, int $$2, int $$3, int $$4, GuiGraphics $$5) {
   }
}
