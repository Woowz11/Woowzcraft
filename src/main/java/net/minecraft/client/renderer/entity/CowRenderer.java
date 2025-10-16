package net.minecraft.client.renderer.entity;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Map;
import net.minecraft.client.model.AdultAndBabyModelPair;
import net.minecraft.client.model.CowModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.CowRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.CowVariant;

public class CowRenderer extends MobRenderer<Cow, CowRenderState, CowModel> {
   private final Map<CowVariant.ModelType, AdultAndBabyModelPair<CowModel>> models;

   public CowRenderer(EntityRendererProvider.Context $$0) {
      super($$0, new CowModel($$0.bakeLayer(ModelLayers.COW)), 0.7F);
      this.models = bakeModels($$0);
   }

   private static Map<CowVariant.ModelType, AdultAndBabyModelPair<CowModel>> bakeModels(EntityRendererProvider.Context $$0) {
      return Maps.newEnumMap(
         Map.of(
            CowVariant.ModelType.NORMAL,
            new AdultAndBabyModelPair<CowModel>(new CowModel($$0.bakeLayer(ModelLayers.COW)), new CowModel($$0.bakeLayer(ModelLayers.COW_BABY))),
            CowVariant.ModelType.WARM,
            new AdultAndBabyModelPair<CowModel>(new CowModel($$0.bakeLayer(ModelLayers.WARM_COW)), new CowModel($$0.bakeLayer(ModelLayers.WARM_COW_BABY))),
            CowVariant.ModelType.COLD,
            new AdultAndBabyModelPair<CowModel>(new CowModel($$0.bakeLayer(ModelLayers.COLD_COW)), new CowModel($$0.bakeLayer(ModelLayers.COLD_COW_BABY)))
         )
      );
   }

   public ResourceLocation getTextureLocation(CowRenderState $$0) {
      return $$0.variant == null ? MissingTextureAtlasSprite.getLocation() : $$0.variant.modelAndTexture().asset().texturePath();
   }

   public CowRenderState createRenderState() {
      return new CowRenderState();
   }

   public void extractRenderState(Cow $$0, CowRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.variant = $$0.getVariant().value();
   }

   public void submit(CowRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      if ($$0.variant != null) {
         this.model = (EntityModel)((AdultAndBabyModelPair)this.models.get($$0.variant.modelAndTexture().model())).getModel($$0.isBaby);
         super.submit($$0, $$1, $$2, $$3);
      }
   }
}
