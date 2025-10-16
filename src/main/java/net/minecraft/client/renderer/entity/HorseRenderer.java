package net.minecraft.client.renderer.entity;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.client.model.EquineSaddleModel;
import net.minecraft.client.model.HorseModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.HorseMarkingLayer;
import net.minecraft.client.renderer.entity.layers.SimpleEquipmentLayer;
import net.minecraft.client.renderer.entity.state.HorseRenderState;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.animal.horse.Variant;

public final class HorseRenderer extends AbstractHorseRenderer<Horse, HorseRenderState, HorseModel> {
   private static final Map<Variant, ResourceLocation> LOCATION_BY_VARIANT = Maps.newEnumMap(
      Map.of(
         Variant.WHITE,
         ResourceLocation.withDefaultNamespace("textures/entity/horse/horse_white.png"),
         Variant.CREAMY,
         ResourceLocation.withDefaultNamespace("textures/entity/horse/horse_creamy.png"),
         Variant.CHESTNUT,
         ResourceLocation.withDefaultNamespace("textures/entity/horse/horse_chestnut.png"),
         Variant.BROWN,
         ResourceLocation.withDefaultNamespace("textures/entity/horse/horse_brown.png"),
         Variant.BLACK,
         ResourceLocation.withDefaultNamespace("textures/entity/horse/horse_black.png"),
         Variant.GRAY,
         ResourceLocation.withDefaultNamespace("textures/entity/horse/horse_gray.png"),
         Variant.DARK_BROWN,
         ResourceLocation.withDefaultNamespace("textures/entity/horse/horse_darkbrown.png")
      )
   );

   public HorseRenderer(EntityRendererProvider.Context $$0) {
      super($$0, new HorseModel($$0.bakeLayer(ModelLayers.HORSE)), new HorseModel($$0.bakeLayer(ModelLayers.HORSE_BABY)));
      this.addLayer(new HorseMarkingLayer(this));
      this.addLayer(
         new SimpleEquipmentLayer<>(
            this,
            $$0.getEquipmentRenderer(),
            EquipmentClientInfo.LayerType.HORSE_BODY,
            $$0x -> $$0x.bodyArmorItem,
            new HorseModel($$0.bakeLayer(ModelLayers.HORSE_ARMOR)),
            new HorseModel($$0.bakeLayer(ModelLayers.HORSE_BABY_ARMOR)),
            2
         )
      );
      this.addLayer(
         new SimpleEquipmentLayer<>(
            this,
            $$0.getEquipmentRenderer(),
            EquipmentClientInfo.LayerType.HORSE_SADDLE,
            $$0x -> $$0x.saddle,
            new EquineSaddleModel($$0.bakeLayer(ModelLayers.HORSE_SADDLE)),
            new EquineSaddleModel($$0.bakeLayer(ModelLayers.HORSE_BABY_SADDLE)),
            2
         )
      );
   }

   public ResourceLocation getTextureLocation(HorseRenderState $$0) {
      return (ResourceLocation)LOCATION_BY_VARIANT.get($$0.variant);
   }

   public HorseRenderState createRenderState() {
      return new HorseRenderState();
   }

   public void extractRenderState(Horse $$0, HorseRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.variant = $$0.getVariant();
      $$1.markings = $$0.getMarkings();
      $$1.bodyArmorItem = $$0.getBodyArmorItem().copy();
   }
}
