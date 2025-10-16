package net.minecraft.client.gui.components.events;

import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.ListIterator;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.navigation.ScreenAxis;
import net.minecraft.client.gui.navigation.ScreenDirection;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import org.joml.Vector2i;

public interface ContainerEventHandler extends GuiEventListener {
   List<? extends GuiEventListener> children();

   default Optional<GuiEventListener> getChildAt(double $$0, double $$1) {
      for(GuiEventListener $$2 : this.children()) {
         if ($$2.isMouseOver($$0, $$1)) {
            return Optional.of($$2);
         }
      }

      return Optional.empty();
   }

   @Override
   default boolean mouseClicked(MouseButtonEvent $$0, boolean $$1) {
      Optional<GuiEventListener> $$2 = this.getChildAt($$0.x(), $$0.y());
      if ($$2.isEmpty()) {
         return false;
      } else {
         GuiEventListener $$3 = (GuiEventListener)$$2.get();
         if ($$3.mouseClicked($$0, $$1) && $$3.shouldTakeFocusAfterInteraction()) {
            this.setFocused($$3);
            if ($$0.button() == 0) {
               this.setDragging(true);
            }
         }

         return true;
      }
   }

   @Override
   default boolean mouseReleased(MouseButtonEvent $$0) {
      if ($$0.button() == 0 && this.isDragging()) {
         this.setDragging(false);
         if (this.getFocused() != null) {
            return this.getFocused().mouseReleased($$0);
         }
      }

      return false;
   }

   @Override
   default boolean mouseDragged(MouseButtonEvent $$0, double $$1, double $$2) {
      return this.getFocused() != null && this.isDragging() && $$0.button() == 0 ? this.getFocused().mouseDragged($$0, $$1, $$2) : false;
   }

   boolean isDragging();

   void setDragging(boolean var1);

   @Override
   default boolean mouseScrolled(double $$0, double $$1, double $$2, double $$3) {
      return this.getChildAt($$0, $$1).filter($$4 -> $$4.mouseScrolled($$0, $$1, $$2, $$3)).isPresent();
   }

   @Override
   default boolean keyPressed(KeyEvent $$0) {
      return this.getFocused() != null && this.getFocused().keyPressed($$0);
   }

   @Override
   default boolean keyReleased(KeyEvent $$0) {
      return this.getFocused() != null && this.getFocused().keyReleased($$0);
   }

   @Override
   default boolean charTyped(CharacterEvent $$0) {
      return this.getFocused() != null && this.getFocused().charTyped($$0);
   }

   @Nullable
   GuiEventListener getFocused();

   void setFocused(@Nullable GuiEventListener var1);

   @Override
   default void setFocused(boolean $$0) {
   }

   @Override
   default boolean isFocused() {
      return this.getFocused() != null;
   }

   @Nullable
   @Override
   default ComponentPath getCurrentFocusPath() {
      GuiEventListener $$0 = this.getFocused();
      return $$0 != null ? ComponentPath.path(this, $$0.getCurrentFocusPath()) : null;
   }

   @Nullable
   @Override
   default ComponentPath nextFocusPath(FocusNavigationEvent $$0) {
      GuiEventListener $$1 = this.getFocused();
      if ($$1 != null) {
         ComponentPath $$2 = $$1.nextFocusPath($$0);
         if ($$2 != null) {
            return ComponentPath.path(this, $$2);
         }
      }

      if ($$0 instanceof FocusNavigationEvent.TabNavigation $$3) {
         return this.handleTabNavigation($$3);
      } else {
         return $$0 instanceof FocusNavigationEvent.ArrowNavigation $$4 ? this.handleArrowNavigation($$4) : null;
      }
   }

   @Nullable
   private ComponentPath handleTabNavigation(FocusNavigationEvent.TabNavigation $$0) {
      boolean $$1 = $$0.forward();
      GuiEventListener $$2 = this.getFocused();
      List<? extends GuiEventListener> $$3 = new ArrayList(this.children());
      Collections.sort($$3, Comparator.comparingInt($$0x -> $$0x.getTabOrderGroup()));
      int $$4 = $$3.indexOf($$2);
      int $$5;
      if ($$2 != null && $$4 >= 0) {
         $$5 = $$4 + ($$1 ? 1 : 0);
      } else if ($$1) {
         $$5 = 0;
      } else {
         $$5 = $$3.size();
      }

      ListIterator<? extends GuiEventListener> $$8 = $$3.listIterator($$5);
      BooleanSupplier $$9 = $$1 ? $$8::hasNext : $$8::hasPrevious;
      Supplier<? extends GuiEventListener> $$10 = $$1 ? $$8::next : $$8::previous;

      while($$9.getAsBoolean()) {
         GuiEventListener $$11 = (GuiEventListener)$$10.get();
         ComponentPath $$12 = $$11.nextFocusPath($$0);
         if ($$12 != null) {
            return ComponentPath.path(this, $$12);
         }
      }

      return null;
   }

   @Nullable
   private ComponentPath handleArrowNavigation(FocusNavigationEvent.ArrowNavigation $$0) {
      GuiEventListener $$1 = this.getFocused();
      if ($$1 == null) {
         ScreenDirection $$2 = $$0.direction();
         ScreenRectangle $$3 = this.getBorderForArrowNavigation($$2.getOpposite());
         return ComponentPath.path(this, this.nextFocusPathInDirection($$3, $$2, null, $$0));
      } else {
         ScreenRectangle $$4 = $$1.getRectangle();
         return ComponentPath.path(this, this.nextFocusPathInDirection($$4, $$0.direction(), $$1, $$0));
      }
   }

   @Nullable
   private ComponentPath nextFocusPathInDirection(ScreenRectangle $$0, ScreenDirection $$1, @Nullable GuiEventListener $$2, FocusNavigationEvent $$3) {
      ScreenAxis $$4 = $$1.getAxis();
      ScreenAxis $$5 = $$4.orthogonal();
      ScreenDirection $$6 = $$5.getPositive();
      int $$7 = $$0.getBoundInDirection($$1.getOpposite());
      List<GuiEventListener> $$8 = new ArrayList();

      for(GuiEventListener $$9 : this.children()) {
         if ($$9 != $$2) {
            ScreenRectangle $$10 = $$9.getRectangle();
            if ($$10.overlapsInAxis($$0, $$5)) {
               int $$11 = $$10.getBoundInDirection($$1.getOpposite());
               if ($$1.isAfter($$11, $$7)) {
                  $$8.add($$9);
               } else if ($$11 == $$7 && $$1.isAfter($$10.getBoundInDirection($$1), $$0.getBoundInDirection($$1))) {
                  $$8.add($$9);
               }
            }
         }
      }

      Comparator<GuiEventListener> $$12 = Comparator.comparing(
         $$1x -> $$1x.getRectangle().getBoundInDirection($$1.getOpposite()), $$1.coordinateValueComparator()
      );
      Comparator<GuiEventListener> $$13 = Comparator.comparing(
         $$1x -> $$1x.getRectangle().getBoundInDirection($$6.getOpposite()), $$6.coordinateValueComparator()
      );
      $$8.sort($$12.thenComparing($$13));

      for(GuiEventListener $$14 : $$8) {
         ComponentPath $$15 = $$14.nextFocusPath($$3);
         if ($$15 != null) {
            return $$15;
         }
      }

      return this.nextFocusPathVaguelyInDirection($$0, $$1, $$2, $$3);
   }

   @Nullable
   private ComponentPath nextFocusPathVaguelyInDirection(ScreenRectangle $$0, ScreenDirection $$1, @Nullable GuiEventListener $$2, FocusNavigationEvent $$3) {
      ScreenAxis $$4 = $$1.getAxis();
      ScreenAxis $$5 = $$4.orthogonal();
      List<Pair<GuiEventListener, Long>> $$6 = new ArrayList();
      ScreenPosition $$7 = ScreenPosition.of($$4, $$0.getBoundInDirection($$1), $$0.getCenterInAxis($$5));

      for(GuiEventListener $$8 : this.children()) {
         if ($$8 != $$2) {
            ScreenRectangle $$9 = $$8.getRectangle();
            ScreenPosition $$10 = ScreenPosition.of($$4, $$9.getBoundInDirection($$1.getOpposite()), $$9.getCenterInAxis($$5));
            if ($$1.isAfter($$10.getCoordinate($$4), $$7.getCoordinate($$4))) {
               long $$11 = Vector2i.distanceSquared($$7.x(), $$7.y(), $$10.x(), $$10.y());
               $$6.add(Pair.of($$8, $$11));
            }
         }
      }

      $$6.sort(Comparator.comparingDouble(Pair::getSecond));

      for(Pair<GuiEventListener, Long> $$12 : $$6) {
         ComponentPath $$13 = $$12.getFirst().nextFocusPath($$3);
         if ($$13 != null) {
            return $$13;
         }
      }

      return null;
   }
}
