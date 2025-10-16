package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.ThrownItemRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemDisplayContext;

public class ThrownItemRenderer<T extends Entity & ItemSupplier> extends EntityRenderer<T, ThrownItemRenderState> {
   private final ItemModelResolver itemModelResolver;
   private final float scale;
   private final boolean fullBright;

   public ThrownItemRenderer(EntityRendererProvider.Context $$0, float $$1, boolean $$2) {
      super($$0);
      this.itemModelResolver = $$0.getItemModelResolver();
      this.scale = $$1;
      this.fullBright = $$2;
   }

   public ThrownItemRenderer(EntityRendererProvider.Context $$0) {
      this($$0, 1.0F, false);
   }

   @Override
   protected int getBlockLightLevel(T $$0, BlockPos $$1) {
      return this.fullBright ? 15 : super.getBlockLightLevel($$0, $$1);
   }

   public void submit(ThrownItemRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      $$1.pushPose();
      $$1.scale(this.scale, this.scale, this.scale);
      $$1.mulPose($$3.orientation);
      $$0.item.submit($$1, $$2, $$0.lightCoords, OverlayTexture.NO_OVERLAY, $$0.outlineColor);
      $$1.popPose();
      super.submit($$0, $$1, $$2, $$3);
   }

   public ThrownItemRenderState createRenderState() {
      return new ThrownItemRenderState();
   }

   public void extractRenderState(T $$0, ThrownItemRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      this.itemModelResolver.updateForNonLiving($$1.item, $$0.getItem(), ItemDisplayContext.GROUND, $$0);
   }
}
