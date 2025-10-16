package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.VaultRenderState;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.state.ItemClusterRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.vault.VaultBlockEntity;
import net.minecraft.world.level.block.entity.vault.VaultClientData;
import net.minecraft.world.phys.Vec3;

public class VaultRenderer implements BlockEntityRenderer<VaultBlockEntity, VaultRenderState> {
   private final ItemModelResolver itemModelResolver;
   private final RandomSource random = RandomSource.create();

   public VaultRenderer(BlockEntityRendererProvider.Context $$0) {
      this.itemModelResolver = $$0.itemModelResolver();
   }

   public VaultRenderState createRenderState() {
      return new VaultRenderState();
   }

   public void extractRenderState(VaultBlockEntity $$0, VaultRenderState $$1, float $$2, Vec3 $$3, @Nullable ModelFeatureRenderer.CrumblingOverlay $$4) {
      BlockEntityRenderer.super.extractRenderState($$0, $$1, $$2, $$3, $$4);
      ItemStack $$5 = $$0.getSharedData().getDisplayItem();
      if (VaultBlockEntity.Client.shouldDisplayActiveEffects($$0.getSharedData()) && !$$5.isEmpty() && $$0.getLevel() != null) {
         $$1.displayItem = new ItemClusterRenderState();
         this.itemModelResolver.updateForTopItem($$1.displayItem.item, $$5, ItemDisplayContext.GROUND, $$0.getLevel(), null, 0);
         $$1.displayItem.count = ItemClusterRenderState.getRenderedAmount($$5.getCount());
         $$1.displayItem.seed = ItemClusterRenderState.getSeedForItemStack($$5);
         VaultClientData $$6 = $$0.getClientData();
         $$1.spin = Mth.rotLerp($$2, $$6.previousSpin(), $$6.currentSpin());
      }
   }

   public void submit(VaultRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      if ($$0.displayItem != null) {
         $$1.pushPose();
         $$1.translate(0.5F, 0.4F, 0.5F);
         $$1.mulPose(Axis.YP.rotationDegrees($$0.spin));
         ItemEntityRenderer.renderMultipleFromCount($$1, $$2, $$0.lightCoords, $$0.displayItem, this.random);
         $$1.popPose();
      }
   }
}
