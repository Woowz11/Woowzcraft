package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.Function;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.Equippable;

public class SimpleEquipmentLayer<S extends LivingEntityRenderState, RM extends EntityModel<? super S>, EM extends EntityModel<? super S>>
   extends RenderLayer<S, RM> {
   private final EquipmentLayerRenderer equipmentRenderer;
   private final EquipmentClientInfo.LayerType layer;
   private final Function<S, ItemStack> itemGetter;
   private final EM adultModel;
   private final EM babyModel;
   private final int order;

   public SimpleEquipmentLayer(
      RenderLayerParent<S, RM> $$0, EquipmentLayerRenderer $$1, EquipmentClientInfo.LayerType $$2, Function<S, ItemStack> $$3, EM $$4, EM $$5, int $$6
   ) {
      super($$0);
      this.equipmentRenderer = $$1;
      this.layer = $$2;
      this.itemGetter = $$3;
      this.adultModel = $$4;
      this.babyModel = $$5;
      this.order = $$6;
   }

   public SimpleEquipmentLayer(
      RenderLayerParent<S, RM> $$0, EquipmentLayerRenderer $$1, EquipmentClientInfo.LayerType $$2, Function<S, ItemStack> $$3, EM $$4, EM $$5
   ) {
      this($$0, $$1, $$2, $$3, $$4, $$5, 0);
   }

   public void submit(PoseStack $$0, SubmitNodeCollector $$1, int $$2, S $$3, float $$4, float $$5) {
      ItemStack $$6 = (ItemStack)this.itemGetter.apply($$3);
      Equippable $$7 = $$6.get(DataComponents.EQUIPPABLE);
      if ($$7 != null && !$$7.assetId().isEmpty()) {
         EM $$8 = $$3.isBaby ? this.babyModel : this.adultModel;
         this.equipmentRenderer
            .renderLayers(this.layer, (ResourceKey<EquipmentAsset>)$$7.assetId().get(), $$8, $$3, $$6, $$0, $$1, $$2, null, $$3.outlineColor, this.order);
      }
   }
}
