package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.ExperienceOrbRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ExperienceOrb;

public class ExperienceOrbRenderer extends EntityRenderer<ExperienceOrb, ExperienceOrbRenderState> {
   private static final ResourceLocation EXPERIENCE_ORB_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/experience_orb.png");
   private static final RenderType RENDER_TYPE = RenderType.itemEntityTranslucentCull(EXPERIENCE_ORB_LOCATION);

   public ExperienceOrbRenderer(EntityRendererProvider.Context $$0) {
      super($$0);
      this.shadowRadius = 0.15F;
      this.shadowStrength = 0.75F;
   }

   protected int getBlockLightLevel(ExperienceOrb $$0, BlockPos $$1) {
      return Mth.clamp(super.getBlockLightLevel($$0, $$1) + 7, 0, 15);
   }

   public void submit(ExperienceOrbRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      $$1.pushPose();
      int $$4 = $$0.icon;
      float $$5 = (float)($$4 % 4 * 16 + 0) / 64.0F;
      float $$6 = (float)($$4 % 4 * 16 + 16) / 64.0F;
      float $$7 = (float)($$4 / 4 * 16 + 0) / 64.0F;
      float $$8 = (float)($$4 / 4 * 16 + 16) / 64.0F;
      float $$9 = 1.0F;
      float $$10 = 0.5F;
      float $$11 = 0.25F;
      float $$12 = 255.0F;
      float $$13 = $$0.ageInTicks / 2.0F;
      int $$14 = (int)((Mth.sin($$13 + 0.0F) + 1.0F) * 0.5F * 255.0F);
      int $$15 = 255;
      int $$16 = (int)((Mth.sin($$13 + (float) (Math.PI * 4.0 / 3.0)) + 1.0F) * 0.1F * 255.0F);
      $$1.translate(0.0F, 0.1F, 0.0F);
      $$1.mulPose($$3.orientation);
      float $$17 = 0.3F;
      $$1.scale(0.3F, 0.3F, 0.3F);
      $$2.submitCustomGeometry($$1, RENDER_TYPE, ($$7x, $$8x) -> {
         vertex($$8x, $$7x, -0.5F, -0.25F, $$14, 255, $$16, $$5, $$8, $$0.lightCoords);
         vertex($$8x, $$7x, 0.5F, -0.25F, $$14, 255, $$16, $$6, $$8, $$0.lightCoords);
         vertex($$8x, $$7x, 0.5F, 0.75F, $$14, 255, $$16, $$6, $$7, $$0.lightCoords);
         vertex($$8x, $$7x, -0.5F, 0.75F, $$14, 255, $$16, $$5, $$7, $$0.lightCoords);
      });
      $$1.popPose();
      super.submit($$0, $$1, $$2, $$3);
   }

   private static void vertex(VertexConsumer $$0, PoseStack.Pose $$1, float $$2, float $$3, int $$4, int $$5, int $$6, float $$7, float $$8, int $$9) {
      $$0.addVertex($$1, $$2, $$3, 0.0F)
         .setColor($$4, $$5, $$6, 128)
         .setUv($$7, $$8)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight($$9)
         .setNormal($$1, 0.0F, 1.0F, 0.0F);
   }

   public ExperienceOrbRenderState createRenderState() {
      return new ExperienceOrbRenderState();
   }

   public void extractRenderState(ExperienceOrb $$0, ExperienceOrbRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.icon = $$0.getIcon();
   }
}
