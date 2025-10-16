package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.CatModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.CatCollarLayer;
import net.minecraft.client.renderer.entity.state.CatRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Cat;

public class CatRenderer extends AgeableMobRenderer<Cat, CatRenderState, CatModel> {
   public CatRenderer(EntityRendererProvider.Context $$0) {
      super($$0, new CatModel($$0.bakeLayer(ModelLayers.CAT)), new CatModel($$0.bakeLayer(ModelLayers.CAT_BABY)), 0.4F);
      this.addLayer(new CatCollarLayer(this, $$0.getModelSet()));
   }

   public ResourceLocation getTextureLocation(CatRenderState $$0) {
      return $$0.texture;
   }

   public CatRenderState createRenderState() {
      return new CatRenderState();
   }

   public void extractRenderState(Cat $$0, CatRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.texture = $$0.getVariant().value().assetInfo().texturePath();
      $$1.isCrouching = $$0.isCrouching();
      $$1.isSprinting = $$0.isSprinting();
      $$1.isSitting = $$0.isInSittingPose();
      $$1.lieDownAmount = $$0.getLieDownAmount($$2);
      $$1.lieDownAmountTail = $$0.getLieDownAmountTail($$2);
      $$1.relaxStateOneAmount = $$0.getRelaxStateOneAmount($$2);
      $$1.isLyingOnTopOfSleepingPlayer = $$0.isLyingOnTopOfSleepingPlayer();
      $$1.collarColor = $$0.isTame() ? $$0.getCollarColor() : null;
   }

   protected void setupRotations(CatRenderState $$0, PoseStack $$1, float $$2, float $$3) {
      super.setupRotations($$0, $$1, $$2, $$3);
      float $$4 = $$0.lieDownAmount;
      if ($$4 > 0.0F) {
         $$1.translate(0.4F * $$4, 0.15F * $$4, 0.1F * $$4);
         $$1.mulPose(Axis.ZP.rotationDegrees(Mth.rotLerp($$4, 0.0F, 90.0F)));
         if ($$0.isLyingOnTopOfSleepingPlayer) {
            $$1.translate(0.15F * $$4, 0.0F, 0.0F);
         }
      }
   }
}
