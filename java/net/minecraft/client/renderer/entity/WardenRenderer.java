package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.WardenModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.LivingEntityEmissiveLayer;
import net.minecraft.client.renderer.entity.state.WardenRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.warden.Warden;

public class WardenRenderer extends MobRenderer<Warden, WardenRenderState, WardenModel> {
   private static final ResourceLocation TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/warden/warden.png");
   private static final ResourceLocation BIOLUMINESCENT_LAYER_TEXTURE = ResourceLocation.withDefaultNamespace(
      "textures/entity/warden/warden_bioluminescent_layer.png"
   );
   private static final ResourceLocation HEART_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/warden/warden_heart.png");
   private static final ResourceLocation PULSATING_SPOTS_TEXTURE_1 = ResourceLocation.withDefaultNamespace(
      "textures/entity/warden/warden_pulsating_spots_1.png"
   );
   private static final ResourceLocation PULSATING_SPOTS_TEXTURE_2 = ResourceLocation.withDefaultNamespace(
      "textures/entity/warden/warden_pulsating_spots_2.png"
   );

   public WardenRenderer(EntityRendererProvider.Context $$0) {
      super($$0, new WardenModel($$0.bakeLayer(ModelLayers.WARDEN)), 0.9F);
      WardenModel $$1 = new WardenModel($$0.bakeLayer(ModelLayers.WARDEN_BIOLUMINESCENT));
      WardenModel $$2 = new WardenModel($$0.bakeLayer(ModelLayers.WARDEN_PULSATING_SPOTS));
      WardenModel $$3 = new WardenModel($$0.bakeLayer(ModelLayers.WARDEN_TENDRILS));
      WardenModel $$4 = new WardenModel($$0.bakeLayer(ModelLayers.WARDEN_HEART));
      this.addLayer(
         new LivingEntityEmissiveLayer<>(this, $$0x -> BIOLUMINESCENT_LAYER_TEXTURE, ($$0x, $$1x) -> 1.0F, $$1, RenderType::entityTranslucentEmissive, false)
      );
      this.addLayer(
         new LivingEntityEmissiveLayer<>(
            this,
            $$0x -> PULSATING_SPOTS_TEXTURE_1,
            ($$0x, $$1x) -> Math.max(0.0F, Mth.cos($$1x * 0.045F) * 0.25F),
            $$2,
            RenderType::entityTranslucentEmissive,
            false
         )
      );
      this.addLayer(
         new LivingEntityEmissiveLayer<>(
            this,
            $$0x -> PULSATING_SPOTS_TEXTURE_2,
            ($$0x, $$1x) -> Math.max(0.0F, Mth.cos($$1x * 0.045F + (float) Math.PI) * 0.25F),
            $$2,
            RenderType::entityTranslucentEmissive,
            false
         )
      );
      this.addLayer(
         new LivingEntityEmissiveLayer<>(this, $$0x -> TEXTURE, ($$0x, $$1x) -> $$0x.tendrilAnimation, $$3, RenderType::entityTranslucentEmissive, false)
      );
      this.addLayer(
         new LivingEntityEmissiveLayer<>(this, $$0x -> HEART_TEXTURE, ($$0x, $$1x) -> $$0x.heartAnimation, $$4, RenderType::entityTranslucentEmissive, false)
      );
   }

   public ResourceLocation getTextureLocation(WardenRenderState $$0) {
      return TEXTURE;
   }

   public WardenRenderState createRenderState() {
      return new WardenRenderState();
   }

   public void extractRenderState(Warden $$0, WardenRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.tendrilAnimation = $$0.getTendrilAnimation($$2);
      $$1.heartAnimation = $$0.getHeartAnimation($$2);
      $$1.roarAnimationState.copyFrom($$0.roarAnimationState);
      $$1.sniffAnimationState.copyFrom($$0.sniffAnimationState);
      $$1.emergeAnimationState.copyFrom($$0.emergeAnimationState);
      $$1.diggingAnimationState.copyFrom($$0.diggingAnimationState);
      $$1.attackAnimationState.copyFrom($$0.attackAnimationState);
      $$1.sonicBoomAnimationState.copyFrom($$0.sonicBoomAnimationState);
   }
}
