package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import it.unimi.dsi.fastutil.HashCommon;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.ShelfRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ShelfBlock;
import net.minecraft.world.level.block.entity.ShelfBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class ShelfRenderer implements BlockEntityRenderer<ShelfBlockEntity, ShelfRenderState> {
   private static final float ITEM_SIZE = 0.25F;
   private static final float ALIGN_ITEMS_TO_BOTTOM = -0.25F;
   private final ItemModelResolver itemModelResolver;

   public ShelfRenderer(BlockEntityRendererProvider.Context $$0) {
      this.itemModelResolver = $$0.itemModelResolver();
   }

   public ShelfRenderState createRenderState() {
      return new ShelfRenderState();
   }

   public void extractRenderState(ShelfBlockEntity $$0, ShelfRenderState $$1, float $$2, Vec3 $$3, @Nullable ModelFeatureRenderer.CrumblingOverlay $$4) {
      BlockEntityRenderer.super.extractRenderState($$0, $$1, $$2, $$3, $$4);
      $$1.alignToBottom = $$0.getAlignItemsToBottom();
      NonNullList<ItemStack> $$5 = $$0.getItems();
      int $$6 = HashCommon.long2int($$0.getBlockPos().asLong());

      for(int $$7 = 0; $$7 < $$5.size(); ++$$7) {
         ItemStack $$8 = $$5.get($$7);
         if (!$$8.isEmpty()) {
            ItemStackRenderState $$9 = new ItemStackRenderState();
            this.itemModelResolver.updateForTopItem($$9, $$8, ItemDisplayContext.ON_SHELF, $$0.level(), $$0, $$6 + $$7);
            $$1.items[$$7] = $$9;
         }
      }
   }

   public void submit(ShelfRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      Direction $$4 = $$0.blockState.getValue(ShelfBlock.FACING);
      float $$5 = $$4.getAxis().isHorizontal() ? -$$4.toYRot() : 180.0F;

      for(int $$6 = 0; $$6 < $$0.items.length; ++$$6) {
         ItemStackRenderState $$7 = $$0.items[$$6];
         if ($$7 != null) {
            this.submitItem($$0, $$7, $$1, $$2, $$6, $$5);
         }
      }
   }

   private void submitItem(ShelfRenderState $$0, ItemStackRenderState $$1, PoseStack $$2, SubmitNodeCollector $$3, int $$4, float $$5) {
      float $$6 = (float)($$4 - 1) * 0.3125F;
      Vec3 $$7 = new Vec3((double)$$6, $$0.alignToBottom ? -0.25 : 0.0, -0.25);
      $$2.pushPose();
      $$2.translate(0.5F, 0.5F, 0.5F);
      $$2.mulPose(Axis.YP.rotationDegrees($$5));
      $$2.translate($$7);
      $$2.scale(0.25F, 0.25F, 0.25F);
      AABB $$8 = $$1.getModelBoundingBox();
      double $$9 = -$$8.minY;
      if (!$$0.alignToBottom) {
         $$9 += -($$8.maxY - $$8.minY) / 2.0;
      }

      $$2.translate(0.0, $$9, 0.0);
      $$1.submit($$2, $$3, $$0.lightCoords, OverlayTexture.NO_OVERLAY, 0);
      $$2.popPose();
   }
}
