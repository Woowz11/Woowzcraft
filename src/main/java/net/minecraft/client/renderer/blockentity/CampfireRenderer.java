package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.CampfireRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.phys.Vec3;

public class CampfireRenderer implements BlockEntityRenderer<CampfireBlockEntity, CampfireRenderState> {
   private static final float SIZE = 0.375F;
   private final ItemModelResolver itemModelResolver;

   public CampfireRenderer(BlockEntityRendererProvider.Context $$0) {
      this.itemModelResolver = $$0.itemModelResolver();
   }

   public CampfireRenderState createRenderState() {
      return new CampfireRenderState();
   }

   public void extractRenderState(CampfireBlockEntity $$0, CampfireRenderState $$1, float $$2, Vec3 $$3, @Nullable ModelFeatureRenderer.CrumblingOverlay $$4) {
      BlockEntityRenderer.super.extractRenderState($$0, $$1, $$2, $$3, $$4);
      $$1.facing = $$0.getBlockState().getValue(CampfireBlock.FACING);
      int $$5 = (int)$$0.getBlockPos().asLong();
      $$1.items = new ArrayList();

      for(int $$6 = 0; $$6 < $$0.getItems().size(); ++$$6) {
         ItemStackRenderState $$7 = new ItemStackRenderState();
         this.itemModelResolver.updateForTopItem($$7, $$0.getItems().get($$6), ItemDisplayContext.FIXED, $$0.getLevel(), null, $$5 + $$6);
         $$1.items.add($$7);
      }
   }

   public void submit(CampfireRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      Direction $$4 = $$0.facing;
      List<ItemStackRenderState> $$5 = $$0.items;

      for(int $$6 = 0; $$6 < $$5.size(); ++$$6) {
         ItemStackRenderState $$7 = (ItemStackRenderState)$$5.get($$6);
         if (!$$7.isEmpty()) {
            $$1.pushPose();
            $$1.translate(0.5F, 0.44921875F, 0.5F);
            Direction $$8 = Direction.from2DDataValue(($$6 + $$4.get2DDataValue()) % 4);
            float $$9 = -$$8.toYRot();
            $$1.mulPose(Axis.YP.rotationDegrees($$9));
            $$1.mulPose(Axis.XP.rotationDegrees(90.0F));
            $$1.translate(-0.3125F, -0.3125F, 0.0F);
            $$1.scale(0.375F, 0.375F, 0.375F);
            $$7.submit($$1, $$2, $$0.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            $$1.popPose();
         }
      }
   }
}
