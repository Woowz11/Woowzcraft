package com.mojang.blaze3d.vertex;

import org.joml.Vector3f;
import org.joml.Vector3fc;

public class CompactVectorArray {
   private final float[] contents;

   public CompactVectorArray(int $$0) {
      this.contents = new float[3 * $$0];
   }

   public int size() {
      return this.contents.length / 3;
   }

   public void set(int $$0, Vector3fc $$1) {
      this.set($$0, $$1.x(), $$1.y(), $$1.z());
   }

   public void set(int $$0, float $$1, float $$2, float $$3) {
      this.contents[3 * $$0 + 0] = $$1;
      this.contents[3 * $$0 + 1] = $$2;
      this.contents[3 * $$0 + 2] = $$3;
   }

   public Vector3f get(int $$0, Vector3f $$1) {
      return $$1.set(this.contents[3 * $$0 + 0], this.contents[3 * $$0 + 1], this.contents[3 * $$0 + 2]);
   }

   public float getX(int $$0) {
      return this.contents[3 * $$0 + 0];
   }

   public float getY(int $$0) {
      return this.contents[3 * $$0 + 1];
   }

   public float getZ(int $$0) {
      return this.contents[3 * $$0 + 1];
   }
}
