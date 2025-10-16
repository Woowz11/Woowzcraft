package net.minecraft.client.renderer.feature;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.AtlasManager;
import net.minecraft.client.resources.model.ModelBakery;
import org.joml.Quaternionf;

public class FlameFeatureRenderer {
   public void render(SubmitNodeCollection $$0, MultiBufferSource.BufferSource $$1, AtlasManager $$2) {
      for(SubmitNodeStorage.FlameSubmit $$3 : $$0.getFlameSubmits()) {
         this.renderFlame($$3.pose(), $$1, $$3.entityRenderState(), $$3.rotation(), $$2);
      }
   }

   private void renderFlame(PoseStack.Pose $$0, MultiBufferSource $$1, EntityRenderState $$2, Quaternionf $$3, AtlasManager $$4) {
      TextureAtlasSprite $$5 = $$4.get(ModelBakery.FIRE_0);
      TextureAtlasSprite $$6 = $$4.get(ModelBakery.FIRE_1);
      float $$7 = $$2.boundingBoxWidth * 1.4F;
      $$0.scale($$7, $$7, $$7);
      float $$8 = 0.5F;
      float $$9 = 0.0F;
      float $$10 = $$2.boundingBoxHeight / $$7;
      float $$11 = 0.0F;
      $$0.rotate($$3);
      $$0.translate(0.0F, 0.0F, 0.3F - (float)((int)$$10) * 0.02F);
      float $$12 = 0.0F;
      int $$13 = 0;

      for(VertexConsumer $$14 = $$1.getBuffer(Sheets.cutoutBlockSheet()); $$10 > 0.0F; ++$$13) {
         TextureAtlasSprite $$15 = $$13 % 2 == 0 ? $$5 : $$6;
         float $$16 = $$15.getU0();
         float $$17 = $$15.getV0();
         float $$18 = $$15.getU1();
         float $$19 = $$15.getV1();
         if ($$13 / 2 % 2 == 0) {
            float $$20 = $$18;
            $$18 = $$16;
            $$16 = $$20;
         }

         fireVertex($$0, $$14, -$$8 - 0.0F, 0.0F - $$11, $$12, $$18, $$19);
         fireVertex($$0, $$14, $$8 - 0.0F, 0.0F - $$11, $$12, $$16, $$19);
         fireVertex($$0, $$14, $$8 - 0.0F, 1.4F - $$11, $$12, $$16, $$17);
         fireVertex($$0, $$14, -$$8 - 0.0F, 1.4F - $$11, $$12, $$18, $$17);
         $$10 -= 0.45F;
         $$11 -= 0.45F;
         $$8 *= 0.9F;
         $$12 -= 0.03F;
      }
   }

   private static void fireVertex(PoseStack.Pose $$0, VertexConsumer $$1, float $$2, float $$3, float $$4, float $$5, float $$6) {
      $$1.addVertex($$0, $$2, $$3, $$4).setColor(-1).setUv($$5, $$6).setUv1(0, 10).setLight(240).setNormal($$0, 0.0F, 1.0F, 0.0F);
   }
}
