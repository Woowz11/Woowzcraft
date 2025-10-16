package net.minecraft.client.renderer.feature;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class ShadowFeatureRenderer {
   private static final RenderType SHADOW_RENDER_TYPE = RenderType.entityShadow(ResourceLocation.withDefaultNamespace("textures/misc/shadow.png"));

   public void render(SubmitNodeCollection $$0, MultiBufferSource.BufferSource $$1) {
      VertexConsumer $$2 = $$1.getBuffer(SHADOW_RENDER_TYPE);

      for(SubmitNodeStorage.ShadowSubmit $$3 : $$0.getShadowSubmits()) {
         for(EntityRenderState.ShadowPiece $$4 : $$3.pieces()) {
            AABB $$5 = $$4.shapeBelow().bounds();
            float $$6 = $$4.relativeX() + (float)$$5.minX;
            float $$7 = $$4.relativeX() + (float)$$5.maxX;
            float $$8 = $$4.relativeY() + (float)$$5.minY;
            float $$9 = $$4.relativeZ() + (float)$$5.minZ;
            float $$10 = $$4.relativeZ() + (float)$$5.maxZ;
            float $$11 = $$3.radius();
            float $$12 = -$$6 / 2.0F / $$11 + 0.5F;
            float $$13 = -$$7 / 2.0F / $$11 + 0.5F;
            float $$14 = -$$9 / 2.0F / $$11 + 0.5F;
            float $$15 = -$$10 / 2.0F / $$11 + 0.5F;
            int $$16 = ARGB.white($$4.alpha());
            shadowVertex($$3.pose(), $$2, $$16, $$6, $$8, $$9, $$12, $$14);
            shadowVertex($$3.pose(), $$2, $$16, $$6, $$8, $$10, $$12, $$15);
            shadowVertex($$3.pose(), $$2, $$16, $$7, $$8, $$10, $$13, $$15);
            shadowVertex($$3.pose(), $$2, $$16, $$7, $$8, $$9, $$13, $$14);
         }
      }
   }

   private static void shadowVertex(Matrix4f $$0, VertexConsumer $$1, int $$2, float $$3, float $$4, float $$5, float $$6, float $$7) {
      Vector3f $$8 = $$0.transformPosition($$3, $$4, $$5, new Vector3f());
      $$1.addVertex($$8.x(), $$8.y(), $$8.z(), $$2, $$6, $$7, OverlayTexture.NO_OVERLAY, 15728880, 0.0F, 1.0F, 0.0F);
   }
}
