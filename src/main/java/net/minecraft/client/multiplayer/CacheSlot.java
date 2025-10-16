package net.minecraft.client.multiplayer;

import java.util.function.Function;
import javax.annotation.Nullable;

public class CacheSlot<C extends CacheSlot.Cleaner<C>, D> {
   private final Function<C, D> operation;
   @Nullable
   private C context;
   @Nullable
   private D value;

   public CacheSlot(Function<C, D> $$0) {
      this.operation = $$0;
   }

   public D compute(C $$0) {
      if ($$0 == this.context && this.value != null) {
         return this.value;
      } else {
         D $$1 = (D)this.operation.apply($$0);
         this.value = $$1;
         this.context = $$0;
         $$0.registerForCleaning(this);
         return $$1;
      }
   }

   public void clear() {
      this.value = null;
      this.context = null;
   }

   @FunctionalInterface
   public interface Cleaner<C extends CacheSlot.Cleaner<C>> {
      void registerForCleaning(CacheSlot<C, ?> var1);
   }
}
