package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.EquipmentAssetManager;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import net.minecraft.world.item.equipment.trim.TrimPattern;

public class EquipmentLayerRenderer {
   private static final int NO_LAYER_COLOR = 0;
   private final EquipmentAssetManager equipmentAssets;
   private final Function<EquipmentLayerRenderer.LayerTextureKey, ResourceLocation> layerTextureLookup;
   private final Function<EquipmentLayerRenderer.TrimSpriteKey, TextureAtlasSprite> trimSpriteLookup;

   public EquipmentLayerRenderer(EquipmentAssetManager $$0, TextureAtlas $$1) {
      this.equipmentAssets = $$0;
      this.layerTextureLookup = Util.memoize((Function)($$0x -> $$0x.layer.getTextureLocation($$0x.layerType)));
      this.trimSpriteLookup = Util.memoize((Function)($$1x -> $$1.getSprite($$1x.spriteId())));
   }

   public <S> void renderLayers(
      EquipmentClientInfo.LayerType $$0,
      ResourceKey<EquipmentAsset> $$1,
      Model<? super S> $$2,
      S $$3,
      ItemStack $$4,
      PoseStack $$5,
      SubmitNodeCollector $$6,
      int $$7,
      int $$8
   ) {
      this.renderLayers($$0, $$1, $$2, $$3, $$4, $$5, $$6, $$7, null, $$8, 1);
   }

   public <S> void renderLayers(
      EquipmentClientInfo.LayerType $$0,
      ResourceKey<EquipmentAsset> $$1,
      Model<? super S> $$2,
      S $$3,
      ItemStack $$4,
      PoseStack $$5,
      SubmitNodeCollector $$6,
      int $$7,
      @Nullable ResourceLocation $$8,
      int $$9,
      int $$10
   ) {
      List<EquipmentClientInfo.Layer> $$11 = this.equipmentAssets.get($$1).getLayers($$0);
      if (!$$11.isEmpty()) {
         int $$12 = DyedItemColor.getOrDefault($$4, 0);
         boolean $$13 = $$4.hasFoil();
         int $$14 = $$10;

         for(EquipmentClientInfo.Layer $$15 : $$11) {
            int $$16 = getColorForLayer($$15, $$12);
            if ($$16 != 0) {
               ResourceLocation $$17 = $$15.usePlayerTexture() && $$8 != null
                  ? $$8
                  : (ResourceLocation)this.layerTextureLookup.apply(new EquipmentLayerRenderer.LayerTextureKey($$0, $$15));
               $$6.order($$14++).submitModel($$2, $$3, $$5, RenderType.armorCutoutNoCull($$17), $$7, OverlayTexture.NO_OVERLAY, $$16, null, $$9, null);
               if ($$13) {
                  $$6.order($$14++).submitModel($$2, $$3, $$5, RenderType.armorEntityGlint(), $$7, OverlayTexture.NO_OVERLAY, $$16, null, $$9, null);
               }

               $$13 = false;
            }
         }

         ArmorTrim $$18 = $$4.get(DataComponents.TRIM);
         if ($$18 != null) {
            TextureAtlasSprite $$19 = (TextureAtlasSprite)this.trimSpriteLookup.apply(new EquipmentLayerRenderer.TrimSpriteKey($$18, $$0, $$1));
            RenderType $$20 = Sheets.armorTrimsSheet(((TrimPattern)$$18.pattern().value()).decal());
            $$6.order($$14++).submitModel($$2, $$3, $$5, $$20, $$7, OverlayTexture.NO_OVERLAY, -1, $$19, $$9, null);
         }
      }
   }

   private static int getColorForLayer(EquipmentClientInfo.Layer $$0, int $$1) {
      Optional<EquipmentClientInfo.Dyeable> $$2 = $$0.dyeable();
      if ($$2.isPresent()) {
         int $$3 = ((EquipmentClientInfo.Dyeable)$$2.get()).colorWhenUndyed().map(ARGB::opaque).orElse(0);
         return $$1 != 0 ? $$1 : $$3;
      } else {
         return -1;
      }
   }

   static record LayerTextureKey(EquipmentClientInfo.LayerType layerType, EquipmentClientInfo.Layer layer) {
      final EquipmentClientInfo.LayerType layerType;
      final EquipmentClientInfo.Layer layer;
   }

   static record TrimSpriteKey(ArmorTrim trim, EquipmentClientInfo.LayerType layerType, ResourceKey<EquipmentAsset> equipmentAssetId) {
      public ResourceLocation spriteId() {
         return this.trim.layerAssetId(this.layerType.trimAssetPrefix(), this.equipmentAssetId);
      }
   }
}
