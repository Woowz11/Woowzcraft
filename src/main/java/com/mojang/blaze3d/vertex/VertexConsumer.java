package com.mojang.blaze3d.vertex;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.util.ARGB;
import org.joml.Matrix3x2f;
import org.joml.Matrix4f;
import org.joml.Vector2f;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.lwjgl.system.MemoryStack;

public interface VertexConsumer {
   VertexConsumer addVertex(float var1, float var2, float var3);

   VertexConsumer setColor(int var1, int var2, int var3, int var4);

   VertexConsumer setUv(float var1, float var2);

   VertexConsumer setUv1(int var1, int var2);

   VertexConsumer setUv2(int var1, int var2);

   VertexConsumer setNormal(float var1, float var2, float var3);

   default void addVertex(float $$0, float $$1, float $$2, int $$3, float $$4, float $$5, int $$6, int $$7, float $$8, float $$9, float $$10) {
      this.addVertex($$0, $$1, $$2);
      this.setColor($$3);
      this.setUv($$4, $$5);
      this.setOverlay($$6);
      this.setLight($$7);
      this.setNormal($$8, $$9, $$10);
   }

   default VertexConsumer setColor(float $$0, float $$1, float $$2, float $$3) {
      return this.setColor((int)($$0 * 255.0F), (int)($$1 * 255.0F), (int)($$2 * 255.0F), (int)($$3 * 255.0F));
   }

   default VertexConsumer setColor(int $$0) {
      return this.setColor(ARGB.red($$0), ARGB.green($$0), ARGB.blue($$0), ARGB.alpha($$0));
   }

   default VertexConsumer setLight(int $$0) {
      return this.setUv2($$0 & 65535, $$0 >> 16 & 65535);
   }

   default VertexConsumer setOverlay(int $$0) {
      return this.setUv1($$0 & 65535, $$0 >> 16 & 65535);
   }

   default void putBulkData(PoseStack.Pose $$0, BakedQuad $$1, float $$2, float $$3, float $$4, float $$5, int $$6, int $$7) {
      this.putBulkData($$0, $$1, new float[]{1.0F, 1.0F, 1.0F, 1.0F}, $$2, $$3, $$4, $$5, new int[]{$$6, $$6, $$6, $$6}, $$7, false);
   }

   default void putBulkData(PoseStack.Pose $$0, BakedQuad $$1, float[] $$2, float $$3, float $$4, float $$5, float $$6, int[] $$7, int $$8, boolean $$9) {
      int[] $$10 = $$1.vertices();
      Vector3fc $$11 = $$1.direction().getUnitVec3f();
      Matrix4f $$12 = $$0.pose();
      Vector3f $$13 = $$0.transformNormal($$11, new Vector3f());
      int $$14 = 8;
      int $$15 = $$10.length / 8;
      int $$16 = (int)($$6 * 255.0F);
      int $$17 = $$1.lightEmission();

      try (MemoryStack $$18 = MemoryStack.stackPush()) {
         ByteBuffer $$19 = $$18.malloc(DefaultVertexFormat.BLOCK.getVertexSize());
         IntBuffer $$20 = $$19.asIntBuffer();

         for(int $$21 = 0; $$21 < $$15; ++$$21) {
            $$20.clear();
            $$20.put($$10, $$21 * 8, 8);
            float $$22 = $$19.getFloat(0);
            float $$23 = $$19.getFloat(4);
            float $$24 = $$19.getFloat(8);
            float $$28;
            float $$29;
            float $$30;
            if ($$9) {
               float $$25 = (float)($$19.get(12) & 255);
               float $$26 = (float)($$19.get(13) & 255);
               float $$27 = (float)($$19.get(14) & 255);
               $$28 = $$25 * $$2[$$21] * $$3;
               $$29 = $$26 * $$2[$$21] * $$4;
               $$30 = $$27 * $$2[$$21] * $$5;
            } else {
               $$28 = $$2[$$21] * $$3 * 255.0F;
               $$29 = $$2[$$21] * $$4 * 255.0F;
               $$30 = $$2[$$21] * $$5 * 255.0F;
            }

            int $$34 = ARGB.color($$16, (int)$$28, (int)$$29, (int)$$30);
            int $$35 = LightTexture.lightCoordsWithEmission($$7[$$21], $$17);
            float $$36 = $$19.getFloat(16);
            float $$37 = $$19.getFloat(20);
            Vector3f $$38 = $$12.transformPosition($$22, $$23, $$24, new Vector3f());
            this.addVertex($$38.x(), $$38.y(), $$38.z(), $$34, $$36, $$37, $$8, $$35, $$13.x(), $$13.y(), $$13.z());
         }
      }
   }

   default VertexConsumer addVertex(Vector3f $$0) {
      return this.addVertex($$0.x(), $$0.y(), $$0.z());
   }

   default VertexConsumer addVertex(PoseStack.Pose $$0, Vector3f $$1) {
      return this.addVertex($$0, $$1.x(), $$1.y(), $$1.z());
   }

   default VertexConsumer addVertex(PoseStack.Pose $$0, float $$1, float $$2, float $$3) {
      return this.addVertex($$0.pose(), $$1, $$2, $$3);
   }

   default VertexConsumer addVertex(Matrix4f $$0, float $$1, float $$2, float $$3) {
      Vector3f $$4 = $$0.transformPosition($$1, $$2, $$3, new Vector3f());
      return this.addVertex($$4.x(), $$4.y(), $$4.z());
   }

   default VertexConsumer addVertexWith2DPose(Matrix3x2f $$0, float $$1, float $$2) {
      Vector2f $$3 = $$0.transformPosition($$1, $$2, new Vector2f());
      return this.addVertex($$3.x(), $$3.y(), 0.0F);
   }

   default VertexConsumer setNormal(PoseStack.Pose $$0, float $$1, float $$2, float $$3) {
      Vector3f $$4 = $$0.transformNormal($$1, $$2, $$3, new Vector3f());
      return this.setNormal($$4.x(), $$4.y(), $$4.z());
   }

   default VertexConsumer setNormal(PoseStack.Pose $$0, Vector3f $$1) {
      return this.setNormal($$0, $$1.x(), $$1.y(), $$1.z());
   }
}
