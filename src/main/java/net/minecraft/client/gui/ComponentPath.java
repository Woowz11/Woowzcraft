package net.minecraft.client.gui;

import javax.annotation.Nullable;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;

public interface ComponentPath {
   static ComponentPath leaf(GuiEventListener $$0) {
      return new ComponentPath.Leaf($$0);
   }

   @Nullable
   static ComponentPath path(ContainerEventHandler $$0, @Nullable ComponentPath $$1) {
      return $$1 == null ? null : new ComponentPath.Path($$0, $$1);
   }

   static ComponentPath path(GuiEventListener $$0, ContainerEventHandler... $$1) {
      ComponentPath $$2 = leaf($$0);

      for(ContainerEventHandler $$3 : $$1) {
         $$2 = path($$3, $$2);
      }

      return $$2;
   }

   GuiEventListener component();

   void applyFocus(boolean var1);

   public static record Leaf(GuiEventListener component) implements ComponentPath {
      @Override
      public void applyFocus(boolean $$0) {
         this.component.setFocused($$0);
      }
   }

   public static record Path(ContainerEventHandler component, ComponentPath childPath) implements ComponentPath {
      @Override
      public void applyFocus(boolean $$0) {
         if (!$$0) {
            this.component.setFocused(null);
         } else {
            this.component.setFocused(this.childPath.component());
         }

         this.childPath.applyFocus($$0);
      }
   }
}
