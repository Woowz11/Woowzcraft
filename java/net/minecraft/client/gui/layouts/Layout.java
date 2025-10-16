package net.minecraft.client.gui.layouts;

import java.util.function.Consumer;
import net.minecraft.client.gui.components.AbstractWidget;

public interface Layout extends LayoutElement {
   void visitChildren(Consumer<LayoutElement> var1);

   @Override
   default void visitWidgets(Consumer<AbstractWidget> $$0) {
      this.visitChildren($$1 -> $$1.visitWidgets($$0));
   }

   default void arrangeElements() {
      this.visitChildren($$0 -> {
         if ($$0 instanceof Layout $$1) {
            $$1.arrangeElements();
         }
      });
   }
}
