package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerCapeModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.EquipmentAssetManager;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.Equippable;

public class CapeLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
   private final HumanoidModel<AvatarRenderState> model;
   private final EquipmentAssetManager equipmentAssets;

   public CapeLayer(RenderLayerParent<AvatarRenderState, PlayerModel> $$0, EntityModelSet $$1, EquipmentAssetManager $$2) {
      super($$0);
      this.model = new PlayerCapeModel($$1.bakeLayer(ModelLayers.PLAYER_CAPE));
      this.equipmentAssets = $$2;
   }

   private boolean hasLayer(ItemStack $$0, EquipmentClientInfo.LayerType $$1) {
      Equippable $$2 = $$0.get(DataComponents.EQUIPPABLE);
      if ($$2 != null && !$$2.assetId().isEmpty()) {
         EquipmentClientInfo $$3 = this.equipmentAssets.get((ResourceKey<EquipmentAsset>)$$2.assetId().get());
         return !$$3.getLayers($$1).isEmpty();
      } else {
         return false;
      }
   }

   public void submit(PoseStack $$0, SubmitNodeCollector $$1, int $$2, AvatarRenderState $$3, float $$4, float $$5) {
      if (!$$3.isInvisible && $$3.showCape) {
         PlayerSkin $$6 = $$3.skin;
         if ($$6.cape() != null) {
            if (!this.hasLayer($$3.chestEquipment, EquipmentClientInfo.LayerType.WINGS)) {
               $$0.pushPose();
               if (this.hasLayer($$3.chestEquipment, EquipmentClientInfo.LayerType.HUMANOID)) {
                  $$0.translate(0.0F, -0.053125F, 0.06875F);
               }

               $$1.submitModel(this.model, $$3, $$0, RenderType.entitySolid($$6.cape().texturePath()), $$2, OverlayTexture.NO_OVERLAY, $$3.outlineColor, null);
               $$0.popPose();
            }
         }
      }
   }
}
