package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.TropicalFishModelA;
import net.minecraft.client.model.TropicalFishModelB;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.TropicalFishPatternLayer;
import net.minecraft.client.renderer.entity.state.TropicalFishRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.TropicalFish;

public class TropicalFishRenderer extends MobRenderer<TropicalFish, TropicalFishRenderState, EntityModel<TropicalFishRenderState>> {
   private final EntityModel<TropicalFishRenderState> modelA = this.getModel();
   private final EntityModel<TropicalFishRenderState> modelB;
   private static final ResourceLocation MODEL_A_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/fish/tropical_a.png");
   private static final ResourceLocation MODEL_B_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/fish/tropical_b.png");

   public TropicalFishRenderer(EntityRendererProvider.Context $$0) {
      super($$0, new TropicalFishModelA($$0.bakeLayer(ModelLayers.TROPICAL_FISH_SMALL)), 0.15F);
      this.modelB = new TropicalFishModelB($$0.bakeLayer(ModelLayers.TROPICAL_FISH_LARGE));
      this.addLayer(new TropicalFishPatternLayer(this, $$0.getModelSet()));
   }

   public ResourceLocation getTextureLocation(TropicalFishRenderState $$0) {
      return switch($$0.pattern.base()) {
         case SMALL -> MODEL_A_TEXTURE;
         case LARGE -> MODEL_B_TEXTURE;
         default -> throw new MatchException(null, null);
      };
   }

   public TropicalFishRenderState createRenderState() {
      return new TropicalFishRenderState();
   }

   public void extractRenderState(TropicalFish $$0, TropicalFishRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.pattern = $$0.getPattern();
      $$1.baseColor = $$0.getBaseColor().getTextureDiffuseColor();
      $$1.patternColor = $$0.getPatternColor().getTextureDiffuseColor();
   }

   public void submit(TropicalFishRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      this.model = switch($$0.pattern.base()) {
         case SMALL -> this.modelA;
         case LARGE -> this.modelB;
         default -> throw new MatchException(null, null);
      };
      super.submit($$0, $$1, $$2, $$3);
   }

   protected int getModelTint(TropicalFishRenderState $$0) {
      return $$0.baseColor;
   }

   protected void setupRotations(TropicalFishRenderState $$0, PoseStack $$1, float $$2, float $$3) {
      super.setupRotations($$0, $$1, $$2, $$3);
      float $$4 = 4.3F * Mth.sin(0.6F * $$0.ageInTicks);
      $$1.mulPose(Axis.YP.rotationDegrees($$4));
      if (!$$0.isInWater) {
         $$1.translate(0.2F, 0.1F, 0.0F);
         $$1.mulPose(Axis.ZP.rotationDegrees(90.0F));
      }
   }
}
