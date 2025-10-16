package net.minecraft.client.gui.components;

import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarrationSupplier;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public abstract class ObjectSelectionList<E extends ObjectSelectionList.Entry<E>> extends AbstractSelectionList<E> {
   private static final Component USAGE_NARRATION = Component.translatable("narration.selection.usage");

   public ObjectSelectionList(Minecraft $$0, int $$1, int $$2, int $$3, int $$4) {
      super($$0, $$1, $$2, $$3, $$4);
   }

   @Nullable
   @Override
   public ComponentPath nextFocusPath(FocusNavigationEvent $$0) {
      if (this.getItemCount() == 0) {
         return null;
      } else if (this.isFocused() && $$0 instanceof FocusNavigationEvent.ArrowNavigation $$1) {
         E $$2 = this.nextEntry($$1.direction());
         if ($$2 != null) {
            return ComponentPath.path(this, ComponentPath.leaf($$2));
         } else {
            this.setFocused(null);
            this.setSelected((E)null);
            return null;
         }
      } else if (!this.isFocused()) {
         E $$3 = this.getSelected();
         if ($$3 == null) {
            $$3 = this.nextEntry($$0.getVerticalDirectionForInitialFocus());
         }

         return $$3 == null ? null : ComponentPath.path(this, ComponentPath.leaf($$3));
      } else {
         return null;
      }
   }

   @Override
   public void updateWidgetNarration(NarrationElementOutput $$0) {
      E $$1 = this.getHovered();
      if ($$1 != null) {
         this.narrateListElementPosition($$0.nest(), $$1);
         $$1.updateNarration($$0);
      } else {
         E $$2 = this.getSelected();
         if ($$2 != null) {
            this.narrateListElementPosition($$0.nest(), $$2);
            $$2.updateNarration($$0);
         }
      }

      if (this.isFocused()) {
         $$0.add(NarratedElementType.USAGE, USAGE_NARRATION);
      }
   }

   public abstract static class Entry<E extends ObjectSelectionList.Entry<E>> extends AbstractSelectionList.Entry<E> implements NarrationSupplier {
      public abstract Component getNarration();

      @Override
      public boolean mouseClicked(MouseButtonEvent $$0, boolean $$1) {
         return true;
      }

      @Override
      public void updateNarration(NarrationElementOutput $$0) {
         $$0.add(NarratedElementType.TITLE, this.getNarration());
      }
   }
}
