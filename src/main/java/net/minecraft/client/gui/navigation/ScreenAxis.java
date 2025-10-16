package net.minecraft.client.gui.navigation;

public enum ScreenAxis {
   HORIZONTAL,
   VERTICAL;

   public ScreenAxis orthogonal() {
      return switch(this.ordinal()) {
         case 0 -> VERTICAL;
         case 1 -> HORIZONTAL;
         default -> throw new MatchException(null, null);
      };
   }

   public ScreenDirection getPositive() {
      return switch(this.ordinal()) {
         case 0 -> ScreenDirection.RIGHT;
         case 1 -> ScreenDirection.DOWN;
         default -> throw new MatchException(null, null);
      };
   }

   public ScreenDirection getNegative() {
      return switch(this.ordinal()) {
         case 0 -> ScreenDirection.LEFT;
         case 1 -> ScreenDirection.UP;
         default -> throw new MatchException(null, null);
      };
   }

   public ScreenDirection getDirection(boolean $$0) {
      return $$0 ? this.getPositive() : this.getNegative();
   }
}
