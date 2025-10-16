package net.minecraft.client.gui.navigation;

import it.unimi.dsi.fastutil.ints.IntComparator;

public enum ScreenDirection {
   UP,
   DOWN,
   LEFT,
   RIGHT;

   private final IntComparator coordinateValueComparator = ($$0, $$1) -> $$0 == $$1 ? 0 : (this.isBefore($$0, $$1) ? -1 : 1);

   public ScreenAxis getAxis() {
      return switch(this.ordinal()) {
         case 0, 1 -> ScreenAxis.VERTICAL;
         case 2, 3 -> ScreenAxis.HORIZONTAL;
         default -> throw new MatchException(null, null);
      };
   }

   public ScreenDirection getOpposite() {
      return switch(this.ordinal()) {
         case 0 -> DOWN;
         case 1 -> UP;
         case 2 -> RIGHT;
         case 3 -> LEFT;
         default -> throw new MatchException(null, null);
      };
   }

   public boolean isPositive() {
      return switch(this.ordinal()) {
         case 0, 2 -> false;
         case 1, 3 -> true;
         default -> throw new MatchException(null, null);
      };
   }

   public boolean isAfter(int $$0, int $$1) {
      if (this.isPositive()) {
         return $$0 > $$1;
      } else {
         return $$1 > $$0;
      }
   }

   public boolean isBefore(int $$0, int $$1) {
      if (this.isPositive()) {
         return $$0 < $$1;
      } else {
         return $$1 < $$0;
      }
   }

   public IntComparator coordinateValueComparator() {
      return this.coordinateValueComparator;
   }
}
