package net.minecraft.client.renderer.feature;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.OutlineBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.item.ItemStackRenderState;

public class ItemFeatureRenderer {
   private final PoseStack poseStack = new PoseStack();

   public void render(SubmitNodeCollection $$0, MultiBufferSource.BufferSource $$1, OutlineBufferSource $$2) {
      for(SubmitNodeStorage.ItemSubmit $$3 : $$0.getItemSubmits()) {
         this.poseStack.pushPose();
         this.poseStack.last().set($$3.pose());
         ItemRenderer.renderItem(
            $$3.displayContext(), this.poseStack, $$1, $$3.lightCoords(), $$3.overlayCoords(), $$3.tintLayers(), $$3.quads(), $$3.renderType(), $$3.foilType()
         );
         if ($$3.outlineColor() != 0) {
            $$2.setColor($$3.outlineColor());
            ItemRenderer.renderItem(
               $$3.displayContext(),
               this.poseStack,
               $$2,
               $$3.lightCoords(),
               $$3.overlayCoords(),
               $$3.tintLayers(),
               $$3.quads(),
               $$3.renderType(),
               ItemStackRenderState.FoilType.NONE
            );
         }

         this.poseStack.popPose();
      }
   }
}
