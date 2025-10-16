package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.ParrotModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ParrotRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.ParrotRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.animal.Parrot;

public class ParrotOnShoulderLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
   private final ParrotModel model;

   public ParrotOnShoulderLayer(RenderLayerParent<AvatarRenderState, PlayerModel> $$0, EntityModelSet $$1) {
      super($$0);
      this.model = new ParrotModel($$1.bakeLayer(ModelLayers.PARROT));
   }

   public void submit(PoseStack $$0, SubmitNodeCollector $$1, int $$2, AvatarRenderState $$3, float $$4, float $$5) {
      Parrot.Variant $$6 = $$3.parrotOnLeftShoulder;
      if ($$6 != null) {
         this.submitOnShoulder($$0, $$1, $$2, $$3, $$6, $$4, $$5, true);
      }

      Parrot.Variant $$7 = $$3.parrotOnRightShoulder;
      if ($$7 != null) {
         this.submitOnShoulder($$0, $$1, $$2, $$3, $$7, $$4, $$5, false);
      }
   }

   private void submitOnShoulder(PoseStack $$0, SubmitNodeCollector $$1, int $$2, AvatarRenderState $$3, Parrot.Variant $$4, float $$5, float $$6, boolean $$7) {
      $$0.pushPose();
      $$0.translate($$7 ? 0.4F : -0.4F, $$3.isCrouching ? -1.3F : -1.5F, 0.0F);
      ParrotRenderState $$8 = new ParrotRenderState();
      $$8.pose = ParrotModel.Pose.ON_SHOULDER;
      $$8.ageInTicks = $$3.ageInTicks;
      $$8.walkAnimationPos = $$3.walkAnimationPos;
      $$8.walkAnimationSpeed = $$3.walkAnimationSpeed;
      $$8.yRot = $$5;
      $$8.xRot = $$6;
      $$1.submitModel(
         this.model, $$8, $$0, this.model.renderType(ParrotRenderer.getVariantTexture($$4)), $$2, OverlayTexture.NO_OVERLAY, $$3.outlineColor, null
      );
      $$0.popPose();
   }
}
