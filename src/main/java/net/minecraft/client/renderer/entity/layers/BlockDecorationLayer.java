package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.AbstractBannerBlock;
import net.minecraft.world.level.block.AbstractChestBlock;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CopperGolemStatueBlock;
import net.minecraft.world.level.block.FlowerBedBlock;
import net.minecraft.world.level.block.state.BlockState;

public class BlockDecorationLayer<S extends EntityRenderState, M extends EntityModel<S>> extends RenderLayer<S, M> {
   private final Function<S, Optional<BlockState>> blockState;
   private final Consumer<PoseStack> transform;

   public BlockDecorationLayer(RenderLayerParent<S, M> $$0, Function<S, Optional<BlockState>> $$1, Consumer<PoseStack> $$2) {
      super($$0);
      this.blockState = $$1;
      this.transform = $$2;
   }

   @Override
   public void submit(PoseStack $$0, SubmitNodeCollector $$1, int $$2, S $$3, float $$4, float $$5) {
      Optional<BlockState> $$6 = (Optional)this.blockState.apply($$3);
      if (!$$6.isEmpty()) {
         BlockState $$7 = (BlockState)$$6.get();
         Block $$8 = $$7.getBlock();
         boolean $$9 = $$8 instanceof CopperGolemStatueBlock;
         $$0.pushPose();
         this.transform.accept($$0);
         if (!$$9) {
            $$0.mulPose(Axis.ZP.rotationDegrees(180.0F));
         }

         if ($$9 || $$8 instanceof AbstractSkullBlock || $$8 instanceof AbstractBannerBlock || $$8 instanceof AbstractChestBlock) {
            $$0.mulPose(Axis.YP.rotationDegrees(180.0F));
         }

         if ($$8 instanceof FlowerBedBlock) {
            $$0.translate(-0.25, -1.5, -0.25);
         } else if (!$$9) {
            $$0.translate(-0.5, -1.5, -0.5);
         } else {
            $$0.translate(-0.5, 0.0, -0.5);
         }

         $$1.submitBlock($$0, $$7, $$2, OverlayTexture.NO_OVERLAY, $$3.outlineColor);
         $$0.popPose();
      }
   }
}
