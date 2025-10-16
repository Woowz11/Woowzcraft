package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.MinecartTntRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.vehicle.MinecartTNT;
import net.minecraft.world.level.block.state.BlockState;

public class TntMinecartRenderer extends AbstractMinecartRenderer<MinecartTNT, MinecartTntRenderState> {
   public TntMinecartRenderer(EntityRendererProvider.Context $$0) {
      super($$0, ModelLayers.TNT_MINECART);
   }

   protected void submitMinecartContents(MinecartTntRenderState $$0, BlockState $$1, PoseStack $$2, SubmitNodeCollector $$3, int $$4) {
      float $$5 = $$0.fuseRemainingInTicks;
      if ($$5 > -1.0F && $$5 < 10.0F) {
         float $$6 = 1.0F - $$5 / 10.0F;
         $$6 = Mth.clamp($$6, 0.0F, 1.0F);
         $$6 *= $$6;
         $$6 *= $$6;
         float $$7 = 1.0F + $$6 * 0.3F;
         $$2.scale($$7, $$7, $$7);
      }

      submitWhiteSolidBlock($$1, $$2, $$3, $$4, $$5 > -1.0F && (int)$$5 / 5 % 2 == 0, $$0.outlineColor);
   }

   public static void submitWhiteSolidBlock(BlockState $$0, PoseStack $$1, SubmitNodeCollector $$2, int $$3, boolean $$4, int $$5) {
      int $$6;
      if ($$4) {
         $$6 = OverlayTexture.pack(OverlayTexture.u(1.0F), 10);
      } else {
         $$6 = OverlayTexture.NO_OVERLAY;
      }

      $$2.submitBlock($$1, $$0, $$3, $$6, $$5);
   }

   public MinecartTntRenderState createRenderState() {
      return new MinecartTntRenderState();
   }

   public void extractRenderState(MinecartTNT $$0, MinecartTntRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.fuseRemainingInTicks = $$0.getFuse() > -1 ? (float)$$0.getFuse() - $$2 + 1.0F : -1.0F;
   }
}
