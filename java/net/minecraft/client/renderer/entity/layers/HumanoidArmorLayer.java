package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.Equippable;

public class HumanoidArmorLayer<S extends HumanoidRenderState, M extends HumanoidModel<S>, A extends HumanoidModel<S>> extends RenderLayer<S, M> {
   private final ArmorModelSet<A> modelSet;
   private final ArmorModelSet<A> babyModelSet;
   private final EquipmentLayerRenderer equipmentRenderer;

   public HumanoidArmorLayer(RenderLayerParent<S, M> $$0, ArmorModelSet<A> $$1, EquipmentLayerRenderer $$2) {
      this($$0, $$1, $$1, $$2);
   }

   public HumanoidArmorLayer(RenderLayerParent<S, M> $$0, ArmorModelSet<A> $$1, ArmorModelSet<A> $$2, EquipmentLayerRenderer $$3) {
      super($$0);
      this.modelSet = $$1;
      this.babyModelSet = $$2;
      this.equipmentRenderer = $$3;
   }

   public static boolean shouldRender(ItemStack $$0, EquipmentSlot $$1) {
      Equippable $$2 = $$0.get(DataComponents.EQUIPPABLE);
      return $$2 != null && shouldRender($$2, $$1);
   }

   private static boolean shouldRender(Equippable $$0, EquipmentSlot $$1) {
      return $$0.assetId().isPresent() && $$0.slot() == $$1;
   }

   public void submit(PoseStack $$0, SubmitNodeCollector $$1, int $$2, S $$3, float $$4, float $$5) {
      this.renderArmorPiece($$0, $$1, $$3.chestEquipment, EquipmentSlot.CHEST, $$2, $$3);
      this.renderArmorPiece($$0, $$1, $$3.legsEquipment, EquipmentSlot.LEGS, $$2, $$3);
      this.renderArmorPiece($$0, $$1, $$3.feetEquipment, EquipmentSlot.FEET, $$2, $$3);
      this.renderArmorPiece($$0, $$1, $$3.headEquipment, EquipmentSlot.HEAD, $$2, $$3);
   }

   private void renderArmorPiece(PoseStack $$0, SubmitNodeCollector $$1, ItemStack $$2, EquipmentSlot $$3, int $$4, S $$5) {
      Equippable $$6 = $$2.get(DataComponents.EQUIPPABLE);
      if ($$6 != null && shouldRender($$6, $$3)) {
         A $$7 = this.getArmorModel($$5, $$3);
         EquipmentClientInfo.LayerType $$8 = this.usesInnerModel($$3)
            ? EquipmentClientInfo.LayerType.HUMANOID_LEGGINGS
            : EquipmentClientInfo.LayerType.HUMANOID;
         this.equipmentRenderer.renderLayers($$8, (ResourceKey<EquipmentAsset>)$$6.assetId().orElseThrow(), $$7, $$5, $$2, $$0, $$1, $$4, $$5.outlineColor);
      }
   }

   private A getArmorModel(S $$0, EquipmentSlot $$1) {
      return (A)($$0.isBaby ? this.babyModelSet : this.modelSet).get($$1);
   }

   private boolean usesInnerModel(EquipmentSlot $$0) {
      return $$0 == EquipmentSlot.LEGS;
   }
}
