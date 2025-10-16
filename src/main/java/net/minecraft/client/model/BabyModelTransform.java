package net.minecraft.client.model;

import java.util.Set;
import java.util.Map.Entry;
import java.util.function.UnaryOperator;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;

public record BabyModelTransform(
   boolean scaleHead, float babyYHeadOffset, float babyZHeadOffset, float babyHeadScale, float babyBodyScale, float bodyYOffset, Set<String> headParts
) implements MeshTransformer {
   public BabyModelTransform(Set<String> $$0) {
      this(false, 5.0F, 2.0F, $$0);
   }

   public BabyModelTransform(boolean $$0, float $$1, float $$2, Set<String> $$3) {
      this($$0, $$1, $$2, 2.0F, 2.0F, 24.0F, $$3);
   }

   @Override
   public MeshDefinition apply(MeshDefinition $$0) {
      float $$1 = this.scaleHead ? 1.5F / this.babyHeadScale : 1.0F;
      float $$2 = 1.0F / this.babyBodyScale;
      UnaryOperator<PartPose> $$3 = $$1x -> $$1x.translated(0.0F, this.babyYHeadOffset, this.babyZHeadOffset).scaled($$1);
      UnaryOperator<PartPose> $$4 = $$1x -> $$1x.translated(0.0F, this.bodyYOffset, 0.0F).scaled($$2);
      MeshDefinition $$5 = new MeshDefinition();

      for(Entry<String, PartDefinition> $$6 : $$0.getRoot().getChildren()) {
         String $$7 = (String)$$6.getKey();
         PartDefinition $$8 = (PartDefinition)$$6.getValue();
         $$5.getRoot().addOrReplaceChild($$7, $$8.transformed(this.headParts.contains($$7) ? $$3 : $$4));
      }

      return $$5;
   }
}
