package net.minecraft.client.gui.components;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.navigation.ScreenAxis;
import net.minecraft.client.gui.navigation.ScreenDirection;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public abstract class ContainerObjectSelectionList<E extends ContainerObjectSelectionList.Entry<E>> extends AbstractSelectionList<E> {
   public ContainerObjectSelectionList(Minecraft $$0, int $$1, int $$2, int $$3, int $$4) {
      super($$0, $$1, $$2, $$3, $$4);
   }

   @Nullable
   @Override
   public ComponentPath nextFocusPath(FocusNavigationEvent $$0) {
      if (this.getItemCount() == 0) {
         return null;
      } else if (!($$0 instanceof FocusNavigationEvent.ArrowNavigation)) {
         return super.nextFocusPath($$0);
      } else {
         FocusNavigationEvent.ArrowNavigation $$1 = (FocusNavigationEvent.ArrowNavigation)$$0;
         E $$2 = this.getFocused();
         if ($$1.direction().getAxis() == ScreenAxis.HORIZONTAL && $$2 != null) {
            return ComponentPath.path(this, $$2.nextFocusPath($$0));
         } else {
            int $$3 = -1;
            ScreenDirection $$4 = $$1.direction();
            if ($$2 != null) {
               $$3 = $$2.children().indexOf($$2.getFocused());
            }

            if ($$3 == -1) {
               switch($$4) {
                  case LEFT:
                     $$3 = Integer.MAX_VALUE;
                     $$4 = ScreenDirection.DOWN;
                     break;
                  case RIGHT:
                     $$3 = 0;
                     $$4 = ScreenDirection.DOWN;
                     break;
                  default:
                     $$3 = 0;
               }
            }

            E $$5 = $$2;

            ComponentPath $$6;
            do {
               $$5 = this.nextEntry($$4, $$0x -> !$$0x.children().isEmpty(), $$5);
               if ($$5 == null) {
                  return null;
               }

               $$6 = $$5.focusPathAtIndex($$1, $$3);
            } while($$6 == null);

            return ComponentPath.path(this, $$6);
         }
      }
   }

   @Override
   public void setFocused(@Nullable GuiEventListener $$0) {
      if (this.getFocused() != $$0) {
         super.setFocused($$0);
         if ($$0 == null) {
            this.setSelected((E)null);
         }
      }
   }

   @Override
   public NarratableEntry.NarrationPriority narrationPriority() {
      return this.isFocused() ? NarratableEntry.NarrationPriority.FOCUSED : super.narrationPriority();
   }

   @Override
   protected boolean entriesCanBeSelected() {
      return false;
   }

   @Override
   public void updateWidgetNarration(NarrationElementOutput $$0) {
      AbstractSelectionList.Entry var4 = this.getHovered();
      if (var4 instanceof ContainerObjectSelectionList.Entry $$1) {
         $$1.updateNarration($$0.nest());
         this.narrateListElementPosition($$0, $$1);
      } else {
         var4 = this.getFocused();
         if (var4 instanceof ContainerObjectSelectionList.Entry $$2) {
            $$2.updateNarration($$0.nest());
            this.narrateListElementPosition($$0, $$2);
         }
      }
   }

   public abstract static class Entry<E extends ContainerObjectSelectionList.Entry<E>> extends AbstractSelectionList.Entry<E> implements ContainerEventHandler {
      @Nullable
      private GuiEventListener focused;
      @Nullable
      private NarratableEntry lastNarratable;
      private boolean dragging;

      @Override
      public boolean isDragging() {
         return this.dragging;
      }

      @Override
      public void setDragging(boolean $$0) {
         this.dragging = $$0;
      }

      @Override
      public boolean mouseClicked(MouseButtonEvent $$0, boolean $$1) {
         return ContainerEventHandler.super.mouseClicked($$0, $$1);
      }

      @Override
      public void setFocused(@Nullable GuiEventListener $$0) {
         if (this.focused != null) {
            this.focused.setFocused(false);
         }

         if ($$0 != null) {
            $$0.setFocused(true);
         }

         this.focused = $$0;
      }

      @Nullable
      @Override
      public GuiEventListener getFocused() {
         return this.focused;
      }

      @Nullable
      public ComponentPath focusPathAtIndex(FocusNavigationEvent $$0, int $$1) {
         if (this.children().isEmpty()) {
            return null;
         } else {
            ComponentPath $$2 = ((GuiEventListener)this.children().get(Math.min($$1, this.children().size() - 1))).nextFocusPath($$0);
            return ComponentPath.path(this, $$2);
         }
      }

      @Nullable
      @Override
      public ComponentPath nextFocusPath(FocusNavigationEvent $$0) {
         if ($$0 instanceof FocusNavigationEvent.ArrowNavigation $$1) {
            int $$2 = switch($$1.direction()) {
               case LEFT -> -1;
               case RIGHT -> 1;
               case UP, DOWN -> 0;
               default -> throw new MatchException(null, null);
            };
            if ($$2 == 0) {
               return null;
            }

            int $$3 = Mth.clamp($$2 + this.children().indexOf(this.getFocused()), 0, this.children().size() - 1);

            for(int $$4 = $$3; $$4 >= 0 && $$4 < this.children().size(); $$4 += $$2) {
               GuiEventListener $$5 = (GuiEventListener)this.children().get($$4);
               ComponentPath $$6 = $$5.nextFocusPath($$0);
               if ($$6 != null) {
                  return ComponentPath.path(this, $$6);
               }
            }
         }

         return ContainerEventHandler.super.nextFocusPath($$0);
      }

      public abstract List<? extends NarratableEntry> narratables();

      void updateNarration(NarrationElementOutput $$0) {
         List<? extends NarratableEntry> $$1 = this.narratables();
         Screen.NarratableSearchResult $$2 = Screen.findNarratableWidget($$1, this.lastNarratable);
         if ($$2 != null) {
            if ($$2.priority().isTerminal()) {
               this.lastNarratable = $$2.entry();
            }

            if ($$1.size() > 1) {
               $$0.add(NarratedElementType.POSITION, Component.translatable("narrator.position.object_list", $$2.index() + 1, $$1.size()));
            }

            $$2.entry().updateNarration($$0.nest());
         }
      }
   }
}
