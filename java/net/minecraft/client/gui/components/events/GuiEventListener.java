package net.minecraft.client.gui.components.events;

import javax.annotation.Nullable;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.components.TabOrderedElement;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.navigation.ScreenDirection;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;

public interface GuiEventListener extends TabOrderedElement {
   default void mouseMoved(double $$0, double $$1) {
   }

   default boolean mouseClicked(MouseButtonEvent $$0, boolean $$1) {
      return false;
   }

   default boolean mouseReleased(MouseButtonEvent $$0) {
      return false;
   }

   default boolean mouseDragged(MouseButtonEvent $$0, double $$1, double $$2) {
      return false;
   }

   default boolean mouseScrolled(double $$0, double $$1, double $$2, double $$3) {
      return false;
   }

   default boolean keyPressed(KeyEvent $$0) {
      return false;
   }

   default boolean keyReleased(KeyEvent $$0) {
      return false;
   }

   default boolean charTyped(CharacterEvent $$0) {
      return false;
   }

   @Nullable
   default ComponentPath nextFocusPath(FocusNavigationEvent $$0) {
      return null;
   }

   default boolean isMouseOver(double $$0, double $$1) {
      return false;
   }

   void setFocused(boolean var1);

   boolean isFocused();

   default boolean shouldTakeFocusAfterInteraction() {
      return true;
   }

   @Nullable
   default ComponentPath getCurrentFocusPath() {
      return this.isFocused() ? ComponentPath.leaf(this) : null;
   }

   default ScreenRectangle getRectangle() {
      return ScreenRectangle.empty();
   }

   default ScreenRectangle getBorderForArrowNavigation(ScreenDirection $$0) {
      return this.getRectangle().getBorder($$0);
   }
}
