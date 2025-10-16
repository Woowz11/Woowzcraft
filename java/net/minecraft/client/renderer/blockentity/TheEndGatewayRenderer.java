package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.EndGatewayRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.TheEndGatewayBlockEntity;
import net.minecraft.world.phys.Vec3;

public class TheEndGatewayRenderer extends AbstractEndPortalRenderer<TheEndGatewayBlockEntity, EndGatewayRenderState> {
   private static final ResourceLocation BEAM_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/end_gateway_beam.png");

   public EndGatewayRenderState createRenderState() {
      return new EndGatewayRenderState();
   }

   public void extractRenderState(
      TheEndGatewayBlockEntity $$0, EndGatewayRenderState $$1, float $$2, Vec3 $$3, @Nullable ModelFeatureRenderer.CrumblingOverlay $$4
   ) {
      super.extractRenderState($$0, $$1, $$2, $$3, $$4);
      Level $$5 = $$0.getLevel();
      if ($$0.isSpawning() || $$0.isCoolingDown() && $$5 != null) {
         $$1.scale = $$0.isSpawning() ? $$0.getSpawnPercent($$2) : $$0.getCooldownPercent($$2);
         double $$6 = $$0.isSpawning() ? (double)$$0.getLevel().getMaxY() : 50.0;
         $$1.scale = Mth.sin($$1.scale * (float) Math.PI);
         $$1.height = Mth.floor((double)$$1.scale * $$6);
         $$1.color = $$0.isSpawning() ? DyeColor.MAGENTA.getTextureDiffuseColor() : DyeColor.PURPLE.getTextureDiffuseColor();
         $$1.animationTime = $$0.getLevel() != null ? (float)Math.floorMod($$0.getLevel().getGameTime(), 40) + $$2 : 0.0F;
      } else {
         $$1.height = 0;
      }
   }

   public void submit(EndGatewayRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      if ($$0.height > 0) {
         BeaconRenderer.submitBeaconBeam($$1, $$2, BEAM_LOCATION, $$0.scale, $$0.animationTime, -$$0.height, $$0.height * 2, $$0.color, 0.15F, 0.175F);
      }

      super.submit($$0, $$1, $$2, $$3);
   }

   @Override
   protected float getOffsetUp() {
      return 1.0F;
   }

   @Override
   protected float getOffsetDown() {
      return 0.0F;
   }

   @Override
   protected RenderType renderType() {
      return RenderType.endGateway();
   }

   @Override
   public int getViewDistance() {
      return 256;
   }
}
