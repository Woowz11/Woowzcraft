package net.minecraft.client.gui.components.events;

import javax.annotation.Nullable;

public abstract class AbstractContainerEventHandler implements ContainerEventHandler {
   @Nullable
   private GuiEventListener focused;
   private boolean isDragging;

   @Override
   public final boolean isDragging() {
      return this.isDragging;
   }

   @Override
   public final void setDragging(boolean $$0) {
      this.isDragging = $$0;
   }

   @Nullable
   @Override
   public GuiEventListener getFocused() {
      return this.focused;
   }

   @Override
   public void setFocused(@Nullable GuiEventListener $$0) {
      if (this.focused != $$0) {
         if (this.focused != null) {
            this.focused.setFocused(false);
         }

         if ($$0 != null) {
            $$0.setFocused(true);
         }

         this.focused = $$0;
      }
   }
}
