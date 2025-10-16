package net.minecraft.client.model.geom.builders;

import net.minecraft.client.model.geom.PartPose;

@FunctionalInterface
public interface MeshTransformer {
   MeshTransformer IDENTITY = $$0 -> $$0;

   static MeshTransformer scaling(float $$0) {
      float $$1 = 24.016F * (1.0F - $$0);
      return $$2 -> $$2.transformed($$2x -> $$2x.scaled($$0).translated(0.0F, $$1, 0.0F));
   }

   MeshDefinition apply(MeshDefinition var1);
}
