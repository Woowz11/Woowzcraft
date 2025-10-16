package net.minecraft.client.renderer.feature;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.client.renderer.entity.state.HitboxRenderState;
import net.minecraft.client.renderer.entity.state.HitboxesRenderState;
import net.minecraft.client.renderer.entity.state.ServerHitboxesRenderState;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class HitboxFeatureRenderer {
   public void render(SubmitNodeCollection $$0, MultiBufferSource.BufferSource $$1) {
      for(SubmitNodeStorage.HitboxSubmit $$2 : $$0.getHitboxSubmits()) {
         VertexConsumer $$3 = $$1.getBuffer(RenderType.lines());
         PoseStack $$4 = new PoseStack();
         $$4.mulPose($$2.pose());
         renderHitboxesAndViewVector($$4, $$2.hitboxesRenderState(), $$3, $$2.entityRenderState().eyeHeight);
         ServerHitboxesRenderState $$5 = $$2.entityRenderState().serverHitboxesRenderState;
         if ($$5 != null) {
            if ($$5.missing()) {
               HitboxRenderState $$6 = (HitboxRenderState)$$2.hitboxesRenderState().hitboxes().getFirst();
               DebugRenderer.renderFloatingText($$4, $$1, "Missing", $$2.entityRenderState().x, $$6.y1() + 1.5, $$2.entityRenderState().z, -65536);
            } else if ($$5.hitboxes() != null) {
               $$4.translate(
                  $$5.serverEntityX() - $$2.entityRenderState().x,
                  $$5.serverEntityY() - $$2.entityRenderState().y,
                  $$5.serverEntityZ() - $$2.entityRenderState().z
               );
               renderHitboxesAndViewVector($$4, $$5.hitboxes(), $$3, $$5.eyeHeight());
               Vec3 $$7 = new Vec3($$5.deltaMovementX(), $$5.deltaMovementY(), $$5.deltaMovementZ());
               ShapeRenderer.renderVector($$4, $$3, new Vector3f(), $$7, -256);
            }
         }
      }
   }

   private static void renderHitboxesAndViewVector(PoseStack $$0, HitboxesRenderState $$1, VertexConsumer $$2, float $$3) {
      for(HitboxRenderState $$4 : $$1.hitboxes()) {
         renderHitbox($$0, $$2, $$4);
      }

      Vec3 $$5 = new Vec3($$1.viewX(), $$1.viewY(), $$1.viewZ());
      ShapeRenderer.renderVector($$0, $$2, new Vector3f(0.0F, $$3, 0.0F), $$5.scale(2.0), -16776961);
   }

   private static void renderHitbox(PoseStack $$0, VertexConsumer $$1, HitboxRenderState $$2) {
      $$0.pushPose();
      $$0.translate($$2.offsetX(), $$2.offsetY(), $$2.offsetZ());
      ShapeRenderer.renderLineBox($$0.last(), $$1, $$2.x0(), $$2.y0(), $$2.z0(), $$2.x1(), $$2.y1(), $$2.z1(), $$2.red(), $$2.green(), $$2.blue(), 1.0F);
      $$0.popPose();
   }
}
