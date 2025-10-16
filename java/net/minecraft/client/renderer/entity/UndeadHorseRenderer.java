package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.AbstractEquineModel;
import net.minecraft.client.model.EquineSaddleModel;
import net.minecraft.client.model.HorseModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.SimpleEquipmentLayer;
import net.minecraft.client.renderer.entity.state.EquineRenderState;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.horse.AbstractHorse;

public class UndeadHorseRenderer extends AbstractHorseRenderer<AbstractHorse, EquineRenderState, AbstractEquineModel<EquineRenderState>> {
   private final ResourceLocation texture;

   public UndeadHorseRenderer(EntityRendererProvider.Context $$0, UndeadHorseRenderer.Type $$1) {
      super($$0, new HorseModel($$0.bakeLayer($$1.model)), new HorseModel($$0.bakeLayer($$1.babyModel)));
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

   public ResourceLocation getTextureLocation(EquineRenderState $$0) {
      return this.texture;
   }

   public EquineRenderState createRenderState() {
      return new EquineRenderState();
   }

   public static enum Type {
      SKELETON(
         ResourceLocation.withDefaultNamespace("textures/entity/horse/horse_skeleton.png"),
         ModelLayers.SKELETON_HORSE,
         ModelLayers.SKELETON_HORSE_BABY,
         EquipmentClientInfo.LayerType.SKELETON_HORSE_SADDLE,
         ModelLayers.SKELETON_HORSE_SADDLE,
         ModelLayers.SKELETON_HORSE_BABY_SADDLE
      ),
      ZOMBIE(
         ResourceLocation.withDefaultNamespace("textures/entity/horse/horse_zombie.png"),
         ModelLayers.ZOMBIE_HORSE,
         ModelLayers.ZOMBIE_HORSE_BABY,
         EquipmentClientInfo.LayerType.ZOMBIE_HORSE_SADDLE,
         ModelLayers.ZOMBIE_HORSE_SADDLE,
         ModelLayers.ZOMBIE_HORSE_BABY_SADDLE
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
