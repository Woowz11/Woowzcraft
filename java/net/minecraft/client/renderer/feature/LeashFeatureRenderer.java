package net.minecraft.client.renderer.feature;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

public class LeashFeatureRenderer {
   private static final int LEASH_RENDER_STEPS = 24;
   private static final float LEASH_WIDTH = 0.05F;

   public void render(SubmitNodeCollection $$0, MultiBufferSource.BufferSource $$1) {
      for(SubmitNodeStorage.LeashSubmit $$2 : $$0.getLeashSubmits()) {
         renderLeash($$2.pose(), $$1, $$2.leashState());
      }
   }

   private static void renderLeash(Matrix4f $$0, MultiBufferSource $$1, EntityRenderState.LeashState $$2) {
      float $$3 = (float)($$2.end.x - $$2.start.x);
      float $$4 = (float)($$2.end.y - $$2.start.y);
      float $$5 = (float)($$2.end.z - $$2.start.z);
      float $$6 = Mth.invSqrt($$3 * $$3 + $$5 * $$5) * 0.05F / 2.0F;
      float $$7 = $$5 * $$6;
      float $$8 = $$3 * $$6;
      $$0.translate((float)$$2.offset.x, (float)$$2.offset.y, (float)$$2.offset.z);
      VertexConsumer $$9 = $$1.getBuffer(RenderType.leash());

      for(int $$10 = 0; $$10 <= 24; ++$$10) {
         addVertexPair($$9, $$0, $$3, $$4, $$5, 0.05F, $$7, $$8, $$10, false, $$2);
      }

      for(int $$11 = 24; $$11 >= 0; --$$11) {
         addVertexPair($$9, $$0, $$3, $$4, $$5, 0.0F, $$7, $$8, $$11, true, $$2);
      }
   }

   private static void addVertexPair(
      VertexConsumer $$0,
      Matrix4f $$1,
      float $$2,
      float $$3,
      float $$4,
      float $$5,
      float $$6,
      float $$7,
      int $$8,
      boolean $$9,
      EntityRenderState.LeashState $$10
   ) {
      float $$11 = (float)$$8 / 24.0F;
      int $$12 = (int)Mth.lerp($$11, (float)$$10.startBlockLight, (float)$$10.endBlockLight);
      int $$13 = (int)Mth.lerp($$11, (float)$$10.startSkyLight, (float)$$10.endSkyLight);
      int $$14 = LightTexture.pack($$12, $$13);
      float $$15 = $$8 % 2 == ($$9 ? 1 : 0) ? 0.7F : 1.0F;
      float $$16 = 0.5F * $$15;
      float $$17 = 0.4F * $$15;
      float $$18 = 0.3F * $$15;
      float $$19 = $$2 * $$11;
      float $$20;
      if ($$10.slack) {
         $$20 = $$3 > 0.0F ? $$3 * $$11 * $$11 : $$3 - $$3 * (1.0F - $$11) * (1.0F - $$11);
      } else {
         $$20 = $$3 * $$11;
      }

      float $$22 = $$4 * $$11;
      $$0.addVertex($$1, $$19 - $$6, $$20 + $$5, $$22 + $$7).setColor($$16, $$17, $$18, 1.0F).setLight($$14);
      $$0.addVertex($$1, $$19 + $$6, $$20 + 0.05F - $$5, $$22 - $$7).setColor($$16, $$17, $$18, 1.0F).setLight($$14);
   }
}
