package com.mojang.blaze3d.vertex;

import com.google.common.primitives.Floats;
import it.unimi.dsi.fastutil.ints.IntArrays;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public interface VertexSorting {
   VertexSorting DISTANCE_TO_ORIGIN = byDistance(0.0F, 0.0F, 0.0F);
   VertexSorting ORTHOGRAPHIC_Z = byDistance($$0 -> -$$0.z());

   static VertexSorting byDistance(float $$0, float $$1, float $$2) {
      return byDistance(new Vector3f($$0, $$1, $$2));
   }

   static VertexSorting byDistance(Vector3fc $$0) {
      return byDistance($$0::distanceSquared);
   }

   static VertexSorting byDistance(VertexSorting.DistanceFunction $$0) {
      return $$1 -> {
         Vector3f $$2 = new Vector3f();
         float[] $$3 = new float[$$1.size()];
         int[] $$4 = new int[$$1.size()];

         for(int $$5 = 0; $$5 < $$1.size(); $$4[$$5] = $$5++) {
            $$3[$$5] = $$0.apply($$1.get($$5, $$2));
         }

         IntArrays.mergeSort($$4, ($$1x, $$2x) -> Floats.compare($$3[$$2x], $$3[$$1x]));
         return $$4;
      };
   }

   int[] sort(CompactVectorArray var1);

   @FunctionalInterface
   public interface DistanceFunction {
      float apply(Vector3f var1);
   }
}
