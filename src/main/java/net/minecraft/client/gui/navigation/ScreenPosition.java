package net.minecraft.client.gui.navigation;

public record ScreenPosition(int x, int y) {
   public static ScreenPosition of(ScreenAxis $$0, int $$1, int $$2) {
      return switch($$0) {
         case HORIZONTAL -> new ScreenPosition($$1, $$2);
         case VERTICAL -> new ScreenPosition($$2, $$1);
         default -> throw new MatchException(null, null);
      };
   }

   public ScreenPosition step(ScreenDirection $$0) {
      return switch($$0) {
         case DOWN -> new ScreenPosition(this.x, this.y + 1);
         case UP -> new ScreenPosition(this.x, this.y - 1);
         case LEFT -> new ScreenPosition(this.x - 1, this.y);
         case RIGHT -> new ScreenPosition(this.x + 1, this.y);
         default -> throw new MatchException(null, null);
      };
   }

   public int getCoordinate(ScreenAxis $$0) {
      return switch($$0) {
         case HORIZONTAL -> this.x;
         case VERTICAL -> this.y;
         default -> throw new MatchException(null, null);
      };
   }
}
