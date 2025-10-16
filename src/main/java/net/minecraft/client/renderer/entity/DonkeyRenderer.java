package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.DonkeyModel;
import net.minecraft.client.model.EquineSaddleModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.SimpleEquipmentLayer;
import net.minecraft.client.renderer.entity.state.DonkeyRenderState;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.horse.AbstractChestedHorse;

public class DonkeyRenderer<T extends AbstractChestedHorse> extends AbstractHorseRenderer<T, DonkeyRenderState, DonkeyModel> {
   private final ResourceLocation texture;

   public DonkeyRenderer(EntityRendererProvider.Context $$0, DonkeyRenderer.Type $$1) {
      super($$0, new DonkeyModel($$0.bakeLayer($$1.model)), new DonkeyModel($$0.bakeLayer($$1.babyModel)));
      this.texture = $$1.texture;
      this.addLayer(
         new SimpleEquipmentLayer<>(
            this,
            $$0.getEquipmentRenderer(),
            $$1.saddleLayer,
            $$0x -> $$0x.saddle,
            new EquineSaddleModel($$0.bakeLayer($$1.saddleModel)),
            new EquineSaddleModel($$0.bakeLayer($$1.babySaddleModel))
         )
      );
   }

   public ResourceLocation getTextureLocation(DonkeyRenderState $$0) {
      return this.texture;
   }

   public DonkeyRenderState createRenderState() {
      return new DonkeyRenderState();
   }

   public void extractRenderState(T $$0, DonkeyRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.hasChest = $$0.hasChest();
   }

   public static enum Type {
      DONKEY(
         ResourceLocation.withDefaultNamespace("textures/entity/horse/donkey.png"),
         ModelLayers.DONKEY,
         ModelLayers.DONKEY_BABY,
         EquipmentClientInfo.LayerType.DONKEY_SADDLE,
         ModelLayers.DONKEY_SADDLE,
         ModelLayers.DONKEY_BABY_SADDLE
      ),
      MULE(
         ResourceLocation.withDefaultNamespace("textures/entity/horse/mule.png"),
         ModelLayers.MULE,
         ModelLayers.MULE_BABY,
         EquipmentClientInfo.LayerType.MULE_SADDLE,
         ModelLayers.MULE_SADDLE,
         ModelLayers.MULE_BABY_SADDLE
      );

      final ResourceLocation texture;
      final ModelLayerLocation model;
      final ModelLayerLocation babyModel;
      final EquipmentClientInfo.LayerType saddleLayer;
      final ModelLayerLocation saddleModel;
      final ModelLayerLocation babySaddleModel;

      private Type(
         final ResourceLocation param3,
         final ModelLayerLocation param4,
         final ModelLayerLocation param5,
         final EquipmentClientInfo.LayerType param6,
         final ModelLayerLocation param7,
         final ModelLayerLocation param8
      ) {
         this.texture = $$0;
         this.model = $$1;
         this.babyModel = $$2;
         this.saddleLayer = $$3;
         this.saddleModel = $$4;
         this.babySaddleModel = $$5;
      }
   }
}
