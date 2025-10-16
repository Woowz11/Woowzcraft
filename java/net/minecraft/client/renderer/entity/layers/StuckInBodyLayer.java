package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public abstract class StuckInBodyLayer<M extends PlayerModel, S> extends RenderLayer<AvatarRenderState, M> {
   private final Model<S> model;
   private final S modelState;
   private final ResourceLocation texture;
   private final StuckInBodyLayer.PlacementStyle placementStyle;

   public StuckInBodyLayer(LivingEntityRenderer<?, AvatarRenderState, M> $$0, Model<S> $$1, S $$2, ResourceLocation $$3, StuckInBodyLayer.PlacementStyle $$4) {
      super($$0);
      this.model = $$1;
      this.modelState = $$2;
      this.texture = $$3;
      this.placementStyle = $$4;
   }

   protected abstract int numStuck(AvatarRenderState var1);

   private void submitStuckItem(PoseStack $$0, SubmitNodeCollector $$1, int $$2, float $$3, float $$4, float $$5, int $$6) {
      float $$7 = Mth.sqrt($$3 * $$3 + $$5 * $$5);
      float $$8 = (float)(Math.atan2((double)$$3, (double)$$5) * 180.0F / (float)Math.PI);
      float $$9 = (float)(Math.atan2((double)$$4, (double)$$7) * 180.0F / (float)Math.PI);
      $$0.mulPose(Axis.YP.rotationDegrees($$8 - 90.0F));
      $$0.mulPose(Axis.ZP.rotationDegrees($$9));
      $$1.submitModel(this.model, this.modelState, $$0, this.model.renderType(this.texture), $$2, OverlayTexture.NO_OVERLAY, $$6, null);
   }

   public void submit(PoseStack $$0, SubmitNodeCollector $$1, int $$2, AvatarRenderState $$3, float $$4, float $$5) {
      int $$6 = this.numStuck($$3);
      if ($$6 > 0) {
         RandomSource $$7 = RandomSource.create((long)$$3.id);

         for(int $$8 = 0; $$8 < $$6; ++$$8) {
            $$0.pushPose();
            ModelPart $$9 = this.getParentModel().getRandomBodyPart($$7);
            ModelPart.Cube $$10 = $$9.getRandomCube($$7);
            $$9.translateAndRotate($$0);
            float $$11 = $$7.nextFloat();
            float $$12 = $$7.nextFloat();
            float $$13 = $$7.nextFloat();
            if (this.placementStyle == StuckInBodyLayer.PlacementStyle.ON_SURFACE) {
               int $$14 = $$7.nextInt(3);
               switch($$14) {
                  case 0:
                     $$11 = snapToFace($$11);
                     break;
                  case 1:
                     $$12 = snapToFace($$12);
                     break;
                  default:
                     $$13 = snapToFace($$13);
               }
            }

            $$0.translate(
               Mth.lerp($$11, $$10.minX, $$10.maxX) / 16.0F, Mth.lerp($$12, $$10.minY, $$10.maxY) / 16.0F, Mth.lerp($$13, $$10.minZ, $$10.maxZ) / 16.0F
            );
            this.submitStuckItem($$0, $$1, $$2, -($$11 * 2.0F - 1.0F), -($$12 * 2.0F - 1.0F), -($$13 * 2.0F - 1.0F), $$3.outlineColor);
            $$0.popPose();
         }
      }
   }

   private static float snapToFace(float $$0) {
      return $$0 > 0.5F ? 1.0F : 0.5F;
   }

   public static enum PlacementStyle {
      IN_CUBE,
      ON_SURFACE;
   }
}
