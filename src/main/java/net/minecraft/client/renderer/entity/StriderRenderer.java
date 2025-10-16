package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.StriderModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.SimpleEquipmentLayer;
import net.minecraft.client.renderer.entity.state.StriderRenderState;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.Strider;

public class StriderRenderer extends AgeableMobRenderer<Strider, StriderRenderState, StriderModel> {
   private static final ResourceLocation STRIDER_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/strider/strider.png");
   private static final ResourceLocation COLD_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/strider/strider_cold.png");
   private static final float SHADOW_RADIUS = 0.5F;

   public StriderRenderer(EntityRendererProvider.Context $$0) {
      super($$0, new StriderModel($$0.bakeLayer(ModelLayers.STRIDER)), new StriderModel($$0.bakeLayer(ModelLayers.STRIDER_BABY)), 0.5F);
      this.addLayer(
         new SimpleEquipmentLayer<>(
            this,
            $$0.getEquipmentRenderer(),
            EquipmentClientInfo.LayerType.STRIDER_SADDLE,
            $$0x -> $$0x.saddle,
            new StriderModel($$0.bakeLayer(ModelLayers.STRIDER_SADDLE)),
            new StriderModel($$0.bakeLayer(ModelLayers.STRIDER_BABY_SADDLE))
         )
      );
   }

   public ResourceLocation getTextureLocation(StriderRenderState $$0) {
      return $$0.isSuffocating ? COLD_LOCATION : STRIDER_LOCATION;
   }

   protected float getShadowRadius(StriderRenderState $$0) {
      float $$1 = super.getShadowRadius($$0);
      return $$0.isBaby ? $$1 * 0.5F : $$1;
   }

   public StriderRenderState createRenderState() {
      return new StriderRenderState();
   }

   public void extractRenderState(Strider $$0, StriderRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.saddle = $$0.getItemBySlot(EquipmentSlot.SADDLE).copy();
      $$1.isSuffocating = $$0.isSuffocating();
      $$1.isRidden = $$0.isVehicle();
   }

   protected boolean isShaking(StriderRenderState $$0) {
      return super.isShaking($$0) || $$0.isSuffocating;
   }
}
