package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Map;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.WolfModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.WolfRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Crackiness;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.Equippable;

public class WolfArmorLayer extends RenderLayer<WolfRenderState, WolfModel> {
   private final WolfModel adultModel;
   private final WolfModel babyModel;
   private final EquipmentLayerRenderer equipmentRenderer;
   private static final Map<Crackiness.Level, ResourceLocation> ARMOR_CRACK_LOCATIONS = Map.of(
      Crackiness.Level.LOW,
      ResourceLocation.withDefaultNamespace("textures/entity/wolf/wolf_armor_crackiness_low.png"),
      Crackiness.Level.MEDIUM,
      ResourceLocation.withDefaultNamespace("textures/entity/wolf/wolf_armor_crackiness_medium.png"),
      Crackiness.Level.HIGH,
      ResourceLocation.withDefaultNamespace("textures/entity/wolf/wolf_armor_crackiness_high.png")
   );

   public WolfArmorLayer(RenderLayerParent<WolfRenderState, WolfModel> $$0, EntityModelSet $$1, EquipmentLayerRenderer $$2) {
      super($$0);
      this.adultModel = new WolfModel($$1.bakeLayer(ModelLayers.WOLF_ARMOR));
      this.babyModel = new WolfModel($$1.bakeLayer(ModelLayers.WOLF_BABY_ARMOR));
      this.equipmentRenderer = $$2;
   }

   public void submit(PoseStack $$0, SubmitNodeCollector $$1, int $$2, WolfRenderState $$3, float $$4, float $$5) {
      ItemStack $$6 = $$3.bodyArmorItem;
      Equippable $$7 = $$6.get(DataComponents.EQUIPPABLE);
      if ($$7 != null && !$$7.assetId().isEmpty()) {
         WolfModel $$8 = $$3.isBaby ? this.babyModel : this.adultModel;
         this.equipmentRenderer
            .renderLayers(
               EquipmentClientInfo.LayerType.WOLF_BODY, (ResourceKey<EquipmentAsset>)$$7.assetId().get(), $$8, $$3, $$6, $$0, $$1, $$2, $$3.outlineColor
            );
         this.maybeRenderCracks($$0, $$1, $$2, $$6, $$8, $$3);
      }
   }

   private void maybeRenderCracks(PoseStack $$0, SubmitNodeCollector $$1, int $$2, ItemStack $$3, Model<WolfRenderState> $$4, WolfRenderState $$5) {
      Crackiness.Level $$6 = Crackiness.WOLF_ARMOR.byDamage($$3);
      if ($$6 != Crackiness.Level.NONE) {
         ResourceLocation $$7 = (ResourceLocation)ARMOR_CRACK_LOCATIONS.get($$6);
         $$1.submitModel($$4, $$5, $$0, RenderType.armorTranslucent($$7), $$2, OverlayTexture.NO_OVERLAY, $$5.outlineColor, null);
      }
   }
}
