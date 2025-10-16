package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.WolfModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.WolfRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;

public class WolfCollarLayer extends RenderLayer<WolfRenderState, WolfModel> {
   private static final ResourceLocation WOLF_COLLAR_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/wolf/wolf_collar.png");

   public WolfCollarLayer(RenderLayerParent<WolfRenderState, WolfModel> $$0) {
      super($$0);
   }

   public void submit(PoseStack $$0, SubmitNodeCollector $$1, int $$2, WolfRenderState $$3, float $$4, float $$5) {
      DyeColor $$6 = $$3.collarColor;
      if ($$6 != null && !$$3.isInvisible) {
         int $$7 = $$6.getTextureDiffuseColor();
         $$1.order(1)
            .submitModel(
               this.getParentModel(),
               $$3,
               $$0,
               RenderType.entityCutoutNoCull(WOLF_COLLAR_LOCATION),
               $$2,
               OverlayTexture.NO_OVERLAY,
               $$7,
               null,
               $$3.outlineColor,
               null
            );
      }
   }
}
