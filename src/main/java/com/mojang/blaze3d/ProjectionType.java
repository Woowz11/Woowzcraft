package com.mojang.blaze3d;

import com.mojang.blaze3d.vertex.VertexSorting;
import org.joml.Matrix4f;

public enum ProjectionType {
   PERSPECTIVE(VertexSorting.DISTANCE_TO_ORIGIN, ($$0, $$1) -> $$0.scale(1.0F - $$1 / 4096.0F)),
   ORTHOGRAPHIC(VertexSorting.ORTHOGRAPHIC_Z, ($$0, $$1) -> $$0.translate(0.0F, 0.0F, $$1 / 512.0F));

   private final VertexSorting vertexSorting;
   private final ProjectionType.LayeringTransform layeringTransform;

   private ProjectionType(final VertexSorting param3, final ProjectionType.LayeringTransform param4) {
      this.vertexSorting = $$0;
      this.layeringTransform = $$1;
   }

   public VertexSorting vertexSorting() {
      return this.vertexSorting;
   }

   public void applyLayeringTransform(Matrix4f $$0, float $$1) {
      this.layeringTransform.apply($$0, $$1);
   }

   @FunctionalInterface
   interface LayeringTransform {
      void apply(Matrix4f var1, float var2);
   }
}
