package net.minecraft.client.renderer.block.model;

import com.mojang.math.Quadrant;
import java.util.function.UnaryOperator;
import net.minecraft.resources.ResourceLocation;

@FunctionalInterface
public interface VariantMutator extends UnaryOperator<Variant> {
   VariantMutator.VariantProperty<Quadrant> X_ROT = Variant::withXRot;
   VariantMutator.VariantProperty<Quadrant> Y_ROT = Variant::withYRot;
   VariantMutator.VariantProperty<ResourceLocation> MODEL = Variant::withModel;
   VariantMutator.VariantProperty<Boolean> UV_LOCK = Variant::withUvLock;

   default VariantMutator then(VariantMutator $$0) {
      return $$1 -> (Variant)$$0.apply((Variant)this.apply($$1));
   }

   @FunctionalInterface
   public interface VariantProperty<T> {
      Variant apply(Variant var1, T var2);

      default VariantMutator withValue(T $$0) {
         return $$1 -> this.apply($$1, $$0);
      }
   }
}
