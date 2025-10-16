package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LightningBoltRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LightningBolt;
import org.joml.Matrix4f;

public class LightningBoltRenderer extends EntityRenderer<LightningBolt, LightningBoltRenderState> {
   public LightningBoltRenderer(EntityRendererProvider.Context $$0) {
      super($$0);
   }

   public void submit(LightningBoltRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      float[] $$4 = new float[8];
      float[] $$5 = new float[8];
      float $$6 = 0.0F;
      float $$7 = 0.0F;
      RandomSource $$8 = RandomSource.create($$0.seed);

      for(int $$9 = 7; $$9 >= 0; --$$9) {
         $$4[$$9] = $$6;
         $$5[$$9] = $$7;
         $$6 += (float)($$8.nextInt(11) - 5);
         $$7 += (float)($$8.nextInt(11) - 5);
      }

      float $$10 = $$6;
      float $$11 = $$7;
      $$2.submitCustomGeometry($$1, RenderType.lightning(), ($$5x, $$6x) -> {
         Matrix4f $$7xx = $$5x.pose();

         for(int $$8 = 0; $$8 < 4; ++$$8) {
            RandomSource $$9 = RandomSource.create($$0.seed);

            for(int $$10xx = 0; $$10xx < 3; ++$$10xx) {
               int $$11xx = 7;
               int $$12 = 0;
               if ($$10xx > 0) {
                  $$11xx = 7 - $$10xx;
               }

               if ($$10xx > 0) {
                  $$12 = $$11xx - 2;
               }

               float $$13 = $$4[$$11xx] - $$10;
               float $$14 = $$5[$$11xx] - $$11;

               for(int $$15 = $$11xx; $$15 >= $$12; --$$15) {
                  float $$16 = $$13;
                  float $$17 = $$14;
                  if ($$10xx == 0) {
                     $$13 += (float)($$9.nextInt(11) - 5);
                     $$14 += (float)($$9.nextInt(11) - 5);
                  } else {
                     $$13 += (float)($$9.nextInt(31) - 15);
                     $$14 += (float)($$9.nextInt(31) - 15);
                  }

                  float $$18 = 0.5F;
                  float $$19 = 0.45F;
                  float $$20 = 0.45F;
                  float $$21 = 0.5F;
                  float $$22 = 0.1F + (float)$$8 * 0.2F;
                  if ($$10xx == 0) {
                     $$22 *= (float)$$15 * 0.1F + 1.0F;
                  }

                  float $$23 = 0.1F + (float)$$8 * 0.2F;
                  if ($$10xx == 0) {
                     $$23 *= ((float)$$15 - 1.0F) * 0.1F + 1.0F;
                  }

                  quad($$7xx, $$6x, $$13, $$14, $$15, $$16, $$17, 0.45F, 0.45F, 0.5F, $$22, $$23, false, false, true, false);
                  quad($$7xx, $$6x, $$13, $$14, $$15, $$16, $$17, 0.45F, 0.45F, 0.5F, $$22, $$23, true, false, true, true);
                  quad($$7xx, $$6x, $$13, $$14, $$15, $$16, $$17, 0.45F, 0.45F, 0.5F, $$22, $$23, true, true, false, true);
                  quad($$7xx, $$6x, $$13, $$14, $$15, $$16, $$17, 0.45F, 0.45F, 0.5F, $$22, $$23, false, true, false, false);
               }
            }
         }
      });
   }

   private static void quad(
      Matrix4f $$0,
      VertexConsumer $$1,
      float $$2,
      float $$3,
      int $$4,
      float $$5,
      float $$6,
      float $$7,
      float $$8,
      float $$9,
      float $$10,
      float $$11,
      boolean $$12,
      boolean $$13,
      boolean $$14,
      boolean $$15
   ) {
      $$1.addVertex($$0, $$2 + ($$12 ? $$11 : -$$11), (float)($$4 * 16), $$3 + ($$13 ? $$11 : -$$11)).setColor($$7, $$8, $$9, 0.3F);
      $$1.addVertex($$0, $$5 + ($$12 ? $$10 : -$$10), (float)(($$4 + 1) * 16), $$6 + ($$13 ? $$10 : -$$10)).setColor($$7, $$8, $$9, 0.3F);
      $$1.addVertex($$0, $$5 + ($$14 ? $$10 : -$$10), (float)(($$4 + 1) * 16), $$6 + ($$15 ? $$10 : -$$10)).setColor($$7, $$8, $$9, 0.3F);
      $$1.addVertex($$0, $$2 + ($$14 ? $$11 : -$$11), (float)($$4 * 16), $$3 + ($$15 ? $$11 : -$$11)).setColor($$7, $$8, $$9, 0.3F);
   }

   public LightningBoltRenderState createRenderState() {
      return new LightningBoltRenderState();
   }

   public void extractRenderState(LightningBolt $$0, LightningBoltRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.seed = $$0.seed;
   }

   protected boolean affectedByCulling(LightningBolt $$0) {
      return false;
   }
}
