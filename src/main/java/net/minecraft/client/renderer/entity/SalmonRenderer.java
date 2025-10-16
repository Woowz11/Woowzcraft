package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.SalmonModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.SalmonRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Salmon;

public class SalmonRenderer extends MobRenderer<Salmon, SalmonRenderState, SalmonModel> {
   private static final ResourceLocation SALMON_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/fish/salmon.png");
   private final SalmonModel smallSalmonModel;
   private final SalmonModel mediumSalmonModel;
   private final SalmonModel largeSalmonModel;

   public SalmonRenderer(EntityRendererProvider.Context $$0) {
      super($$0, new SalmonModel($$0.bakeLayer(ModelLayers.SALMON)), 0.4F);
      this.smallSalmonModel = new SalmonModel($$0.bakeLayer(ModelLayers.SALMON_SMALL));
      this.mediumSalmonModel = new SalmonModel($$0.bakeLayer(ModelLayers.SALMON));
      this.largeSalmonModel = new SalmonModel($$0.bakeLayer(ModelLayers.SALMON_LARGE));
   }

   public void extractRenderState(Salmon $$0, SalmonRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.variant = $$0.getVariant();
   }

   public ResourceLocation getTextureLocation(SalmonRenderState $$0) {
      return SALMON_LOCATION;
   }

   public SalmonRenderState createRenderState() {
      return new SalmonRenderState();
   }

   protected void setupRotations(SalmonRenderState $$0, PoseStack $$1, float $$2, float $$3) {
      super.setupRotations($$0, $$1, $$2, $$3);
      float $$4 = 1.0F;
      float $$5 = 1.0F;
      if (!$$0.isInWater) {
         $$4 = 1.3F;
         $$5 = 1.7F;
      }

      float $$6 = $$4 * 4.3F * Mth.sin($$5 * 0.6F * $$0.ageInTicks);
      $$1.mulPose(Axis.YP.rotationDegrees($$6));
      if (!$$0.isInWater) {
         $$1.translate(0.2F, 0.1F, 0.0F);
         $$1.mulPose(Axis.ZP.rotationDegrees(90.0F));
      }
   }

   public void submit(SalmonRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      this.model = switch($$0.variant) {
         case SMALL -> this.smallSalmonModel;
         case MEDIUM -> this.mediumSalmonModel;
         case LARGE -> this.largeSalmonModel;
         default -> throw new MatchException(null, null);
      };
      super.submit($$0, $$1, $$2, $$3);
   }
}
