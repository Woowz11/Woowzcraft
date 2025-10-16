package net.minecraft.client;

import java.util.function.IntFunction;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.OptionEnum;

public enum GraphicsStatus implements OptionEnum {
   FAST(0, "options.graphics.fast"),
   FANCY(1, "options.graphics.fancy"),
   FABULOUS(2, "options.graphics.fabulous");

   private static final IntFunction<GraphicsStatus> BY_ID = ByIdMap.continuous(GraphicsStatus::getId, values(), ByIdMap.OutOfBoundsStrategy.WRAP);
   private final int id;
   private final String key;

   private GraphicsStatus(final int param3, final String param4) {
      this.id = $$0;
      this.key = $$1;
   }

   @Override
   public int getId() {
      return this.id;
   }

   @Override
   public String getKey() {
      return this.key;
   }

   public String toString() {
      return switch(this.ordinal()) {
         case 0 -> "fast";
         case 1 -> "fancy";
         case 2 -> "fabulous";
         default -> throw new MatchException(null, null);
      };
   }

   public static GraphicsStatus byId(int $$0) {
      return (GraphicsStatus)BY_ID.apply($$0);
   }
}
