package net.minecraft.client.gui.layouts;

import com.mojang.math.Divisor;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.Util;

public class EqualSpacingLayout extends AbstractLayout {
   private final EqualSpacingLayout.Orientation orientation;
   private final List<EqualSpacingLayout.ChildContainer> children = new ArrayList();
   private final LayoutSettings defaultChildLayoutSettings = LayoutSettings.defaults();

   public EqualSpacingLayout(int $$0, int $$1, EqualSpacingLayout.Orientation $$2) {
      this(0, 0, $$0, $$1, $$2);
   }

   public EqualSpacingLayout(int $$0, int $$1, int $$2, int $$3, EqualSpacingLayout.Orientation $$4) {
      super($$0, $$1, $$2, $$3);
      this.orientation = $$4;
   }

   @Override
   public void arrangeElements() {
      super.arrangeElements();
      if (!this.children.isEmpty()) {
         int $$0 = 0;
         int $$1 = this.orientation.getSecondaryLength(this);

         for(EqualSpacingLayout.ChildContainer $$2 : this.children) {
            $$0 += this.orientation.getPrimaryLength($$2);
            $$1 = Math.max($$1, this.orientation.getSecondaryLength($$2));
         }

         int $$3 = this.orientation.getPrimaryLength(this) - $$0;
         int $$4 = this.orientation.getPrimaryPosition(this);
         Iterator<EqualSpacingLayout.ChildContainer> $$5 = this.children.iterator();
         EqualSpacingLayout.ChildContainer $$6 = (EqualSpacingLayout.ChildContainer)$$5.next();
         this.orientation.setPrimaryPosition($$6, $$4);
         $$4 += this.orientation.getPrimaryLength($$6);
         EqualSpacingLayout.ChildContainer $$8;
         if (this.children.size() >= 2) {
            for(Divisor $$7 = new Divisor($$3, this.children.size() - 1); $$7.hasNext(); $$4 += this.orientation.getPrimaryLength($$8)) {
               $$4 += $$7.nextInt();
               $$8 = (EqualSpacingLayout.ChildContainer)$$5.next();
               this.orientation.setPrimaryPosition($$8, $$4);
            }
         }

         int $$9 = this.orientation.getSecondaryPosition(this);

         for(EqualSpacingLayout.ChildContainer $$10 : this.children) {
            this.orientation.setSecondaryPosition($$10, $$9, $$1);
         }

         switch(this.orientation.ordinal()) {
            case 0:
               this.height = $$1;
               break;
            case 1:
               this.width = $$1;
         }
      }
   }

   @Override
   public void visitChildren(Consumer<LayoutElement> $$0) {
      this.children.forEach($$1 -> $$0.accept($$1.child));
   }

   public LayoutSettings newChildLayoutSettings() {
      return this.defaultChildLayoutSettings.copy();
   }

   public LayoutSettings defaultChildLayoutSetting() {
      return this.defaultChildLayoutSettings;
   }

   public <T extends LayoutElement> T addChild(T $$0) {
      return this.addChild($$0, this.newChildLayoutSettings());
   }

   public <T extends LayoutElement> T addChild(T $$0, LayoutSettings $$1) {
      this.children.add(new EqualSpacingLayout.ChildContainer($$0, $$1));
      return $$0;
   }

   public <T extends LayoutElement> T addChild(T $$0, Consumer<LayoutSettings> $$1) {
      return this.addChild($$0, Util.make(this.newChildLayoutSettings(), $$1));
   }

   static class ChildContainer extends AbstractLayout.AbstractChildWrapper {
      protected ChildContainer(LayoutElement $$0, LayoutSettings $$1) {
         super($$0, $$1);
      }
   }

   public static enum Orientation {
      HORIZONTAL,
      VERTICAL;

      int getPrimaryLength(LayoutElement $$0) {
         return switch(this.ordinal()) {
            case 0 -> $$0.getWidth();
            case 1 -> $$0.getHeight();
            default -> throw new MatchException(null, null);
         };
      }

      int getPrimaryLength(EqualSpacingLayout.ChildContainer $$0) {
         return switch(this.ordinal()) {
            case 0 -> $$0.getWidth();
            case 1 -> $$0.getHeight();
            default -> throw new MatchException(null, null);
         };
      }

      int getSecondaryLength(LayoutElement $$0) {
         return switch(this.ordinal()) {
            case 0 -> $$0.getHeight();
            case 1 -> $$0.getWidth();
            default -> throw new MatchException(null, null);
         };
      }

      int getSecondaryLength(EqualSpacingLayout.ChildContainer $$0) {
         return switch(this.ordinal()) {
            case 0 -> $$0.getHeight();
            case 1 -> $$0.getWidth();
            default -> throw new MatchException(null, null);
         };
      }

      void setPrimaryPosition(EqualSpacingLayout.ChildContainer $$0, int $$1) {
         switch(this.ordinal()) {
            case 0:
               $$0.setX($$1, $$0.getWidth());
               break;
            case 1:
               $$0.setY($$1, $$0.getHeight());
         }
      }

      void setSecondaryPosition(EqualSpacingLayout.ChildContainer $$0, int $$1, int $$2) {
         switch(this.ordinal()) {
            case 0:
               $$0.setY($$1, $$2);
               break;
            case 1:
               $$0.setX($$1, $$2);
         }
      }

      int getPrimaryPosition(LayoutElement $$0) {
         return switch(this.ordinal()) {
            case 0 -> $$0.getX();
            case 1 -> $$0.getY();
            default -> throw new MatchException(null, null);
         };
      }

      int getSecondaryPosition(LayoutElement $$0) {
         return switch(this.ordinal()) {
            case 0 -> $$0.getY();
            case 1 -> $$0.getX();
            default -> throw new MatchException(null, null);
         };
      }
   }
}
