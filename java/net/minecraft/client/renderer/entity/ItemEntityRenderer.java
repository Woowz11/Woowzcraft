package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.ItemClusterRenderState;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;

public class ItemEntityRenderer extends EntityRenderer<ItemEntity, ItemEntityRenderState> {
   private static final float ITEM_MIN_HOVER_HEIGHT = 0.0625F;
   private static final float ITEM_BUNDLE_OFFSET_SCALE = 0.15F;
   private static final float FLAT_ITEM_DEPTH_THRESHOLD = 0.0625F;
   private final ItemModelResolver itemModelResolver;
   private final RandomSource random = RandomSource.create();

   public ItemEntityRenderer(EntityRendererProvider.Context $$0) {
      super($$0);
      this.itemModelResolver = $$0.getItemModelResolver();
      this.shadowRadius = 0.15F;
      this.shadowStrength = 0.75F;
   }

   public ItemEntityRenderState createRenderState() {
      return new ItemEntityRenderState();
   }

   public void extractRenderState(ItemEntity $$0, ItemEntityRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.bobOffset = $$0.bobOffs;
      $$1.extractItemGroupRenderState($$0, $$0.getItem(), this.itemModelResolver);
   }

   public void submit(ItemEntityRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      if (!$$0.item.isEmpty()) {
         $$1.pushPose();
         AABB $$4 = $$0.item.getModelBoundingBox();
         float $$5 = -((float)$$4.minY) + 0.0625F;
         float $$6 = Mth.sin($$0.ageInTicks / 10.0F + $$0.bobOffset) * 0.1F + 0.1F;
         $$1.translate(0.0F, $$6 + $$5, 0.0F);
         float $$7 = ItemEntity.getSpin($$0.ageInTicks, $$0.bobOffset);
         $$1.mulPose(Axis.YP.rotation($$7));
         submitMultipleFromCount($$1, $$2, $$0.lightCoords, $$0, this.random, $$4);
         $$1.popPose();
         super.submit($$0, $$1, $$2, $$3);
      }
   }

   public static void submitMultipleFromCount(PoseStack $$0, SubmitNodeCollector $$1, int $$2, ItemClusterRenderState $$3, RandomSource $$4) {
      submitMultipleFromCount($$0, $$1, $$2, $$3, $$4, $$3.item.getModelBoundingBox());
   }

   public static void submitMultipleFromCount(PoseStack $$0, SubmitNodeCollector $$1, int $$2, ItemClusterRenderState $$3, RandomSource $$4, AABB $$5) {
      int $$6 = $$3.count;
      if ($$6 != 0) {
         $$4.setSeed((long)$$3.seed);
         ItemStackRenderState $$7 = $$3.item;
         float $$8 = (float)$$5.getZsize();
         if ($$8 > 0.0625F) {
            $$7.submit($$0, $$1, $$2, OverlayTexture.NO_OVERLAY, $$3.outlineColor);

            for(int $$9 = 1; $$9 < $$6; ++$$9) {
               $$0.pushPose();
               float $$10 = ($$4.nextFloat() * 2.0F - 1.0F) * 0.15F;
               float $$11 = ($$4.nextFloat() * 2.0F - 1.0F) * 0.15F;
               float $$12 = ($$4.nextFloat() * 2.0F - 1.0F) * 0.15F;
               $$0.translate($$10, $$11, $$12);
               $$7.submit($$0, $$1, $$2, OverlayTexture.NO_OVERLAY, $$3.outlineColor);
               $$0.popPose();
            }
         } else {
            float $$13 = $$8 * 1.5F;
            $$0.translate(0.0F, 0.0F, -($$13 * (float)($$6 - 1) / 2.0F));
            $$7.submit($$0, $$1, $$2, OverlayTexture.NO_OVERLAY, $$3.outlineColor);
            $$0.translate(0.0F, 0.0F, $$13);

            for(int $$14 = 1; $$14 < $$6; ++$$14) {
               $$0.pushPose();
               float $$15 = ($$4.nextFloat() * 2.0F - 1.0F) * 0.15F * 0.5F;
               float $$16 = ($$4.nextFloat() * 2.0F - 1.0F) * 0.15F * 0.5F;
               $$0.translate($$15, $$16, 0.0F);
               $$7.submit($$0, $$1, $$2, OverlayTexture.NO_OVERLAY, $$3.outlineColor);
               $$0.popPose();
               $$0.translate(0.0F, 0.0F, $$13);
            }
         }
      }
   }

   public static void renderMultipleFromCount(PoseStack $$0, SubmitNodeCollector $$1, int $$2, ItemClusterRenderState $$3, RandomSource $$4) {
      AABB $$5 = $$3.item.getModelBoundingBox();
      int $$6 = $$3.count;
      if ($$6 != 0) {
         $$4.setSeed((long)$$3.seed);
         ItemStackRenderState $$7 = $$3.item;
         float $$8 = (float)$$5.getZsize();
         if ($$8 > 0.0625F) {
            $$7.submit($$0, $$1, $$2, OverlayTexture.NO_OVERLAY, $$3.outlineColor);

            for(int $$9 = 1; $$9 < $$6; ++$$9) {
               $$0.pushPose();
               float $$10 = ($$4.nextFloat() * 2.0F - 1.0F) * 0.15F;
               float $$11 = ($$4.nextFloat() * 2.0F - 1.0F) * 0.15F;
               float $$12 = ($$4.nextFloat() * 2.0F - 1.0F) * 0.15F;
               $$0.translate($$10, $$11, $$12);
               $$7.submit($$0, $$1, $$2, OverlayTexture.NO_OVERLAY, $$3.outlineColor);
               $$0.popPose();
            }
         } else {
            float $$13 = $$8 * 1.5F;
            $$0.translate(0.0F, 0.0F, -($$13 * (float)($$6 - 1) / 2.0F));
            $$7.submit($$0, $$1, $$2, OverlayTexture.NO_OVERLAY, $$3.outlineColor);
            $$0.translate(0.0F, 0.0F, $$13);

            for(int $$14 = 1; $$14 < $$6; ++$$14) {
               $$0.pushPose();
               float $$15 = ($$4.nextFloat() * 2.0F - 1.0F) * 0.15F * 0.5F;
               float $$16 = ($$4.nextFloat() * 2.0F - 1.0F) * 0.15F * 0.5F;
               $$0.translate($$15, $$16, 0.0F);
               $$7.submit($$0, $$1, $$2, OverlayTexture.NO_OVERLAY, $$3.outlineColor);
               $$0.popPose();
               $$0.translate(0.0F, 0.0F, $$13);
            }
         }
      }
   }
}
