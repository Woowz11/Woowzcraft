package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.projectile.DragonFireball;

public class DragonFireballRenderer extends EntityRenderer<DragonFireball, EntityRenderState> {
   private static final ResourceLocation TEXTURE_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/enderdragon/dragon_fireball.png");
   private static final RenderType RENDER_TYPE = RenderType.entityCutoutNoCull(TEXTURE_LOCATION);

   public DragonFireballRenderer(EntityRendererProvider.Context $$0) {
      super($$0);
   }

   protected int getBlockLightLevel(DragonFireball $$0, BlockPos $$1) {
      return 15;
   }

   @Override
   public void submit(EntityRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      $$1.pushPose();
      $$1.scale(2.0F, 2.0F, 2.0F);
      $$1.mulPose($$3.orientation);
      $$2.submitCustomGeometry($$1, RENDER_TYPE, ($$1x, $$2x) -> {
         vertex($$2x, $$1x, $$0.lightCoords, 0.0F, 0, 0, 1);
         vertex($$2x, $$1x, $$0.lightCoords, 1.0F, 0, 1, 1);
         vertex($$2x, $$1x, $$0.lightCoords, 1.0F, 1, 1, 0);
         vertex($$2x, $$1x, $$0.lightCoords, 0.0F, 1, 0, 0);
      });
      $$1.popPose();
      super.submit($$0, $$1, $$2, $$3);
   }

   private static void vertex(VertexConsumer $$0, PoseStack.Pose $$1, int $$2, float $$3, int $$4, int $$5, int $$6) {
      $$0.addVertex($$1, $$3 - 0.5F, (float)$$4 - 0.25F, 0.0F)
         .setColor(-1)
         .setUv((float)$$5, (float)$$6)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight($$2)
         .setNormal($$1, 0.0F, 1.0F, 0.0F);
   }

   @Override
   public EntityRenderState createRenderState() {
      return new EntityRenderState();
   }
}
