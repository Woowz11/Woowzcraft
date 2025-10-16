package net.minecraft.client.renderer.entity;

import com.google.common.collect.ImmutableMap.Builder;
import java.util.function.Function;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.world.entity.EquipmentSlot;

public record ArmorModelSet<T>(T head, T chest, T legs, T feet) {
   public T get(EquipmentSlot $$0) {
      return (T)(switch($$0) {
         case HEAD -> (Object)this.head;
         case CHEST -> (Object)this.chest;
         case LEGS -> (Object)this.legs;
         case FEET -> (Object)this.feet;
         default -> throw new IllegalStateException("No model for slot: " + $$0);
      });
   }

   public <U> ArmorModelSet<U> map(Function<? super T, ? extends U> $$0) {
      return new ArmorModelSet<>((U)$$0.apply(this.head), (U)$$0.apply(this.chest), (U)$$0.apply(this.legs), (U)$$0.apply(this.feet));
   }

   public void putFrom(ArmorModelSet<LayerDefinition> $$0, Builder<T, LayerDefinition> $$1) {
      $$1.put(this.head, $$0.head);
      $$1.put(this.chest, $$0.chest);
      $$1.put(this.legs, $$0.legs);
      $$1.put(this.feet, $$0.feet);
   }

   public static <M extends HumanoidModel<?>> ArmorModelSet<M> bake(ArmorModelSet<ModelLayerLocation> $$0, EntityModelSet $$1, Function<ModelPart, M> $$2) {
      return $$0.map($$2x -> (HumanoidModel)$$2.apply($$1.bakeLayer($$2x)));
   }
}
