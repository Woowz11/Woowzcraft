package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.ItemClusterRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.OminousItemSpawner;
import net.minecraft.world.item.ItemStack;

public class OminousItemSpawnerRenderer extends EntityRenderer<OminousItemSpawner, ItemClusterRenderState> {
   private static final float ROTATION_SPEED = 40.0F;
   private static final int TICKS_SCALING = 50;
   private final ItemModelResolver itemModelResolver;
   private final RandomSource random = RandomSource.create();

   protected OminousItemSpawnerRenderer(EntityRendererProvider.Context $$0) {
      super($$0);
      this.itemModelResolver = $$0.getItemModelResolver();
   }

   public ItemClusterRenderState createRenderState() {
      return new ItemClusterRenderState();
   }

   public void extractRenderState(OminousItemSpawner $$0, ItemClusterRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      ItemStack $$3 = $$0.getItem();
      $$1.extractItemGroupRenderState($$0, $$3, this.itemModelResolver);
   }

   public void submit(ItemClusterRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      if (!$$0.item.isEmpty()) {
         $$1.pushPose();
         if ($$0.ageInTicks <= 50.0F) {
            float $$4 = Math.min($$0.ageInTicks, 50.0F) / 50.0F;
            $$1.scale($$4, $$4, $$4);
         }

         float $$5 = Mth.wrapDegrees($$0.ageInTicks * 40.0F);
         $$1.mulPose(Axis.YP.rotationDegrees($$5));
         ItemEntityRenderer.submitMultipleFromCount($$1, $$2, 15728880, $$0, this.random);
         $$1.popPose();
      }
   }
}
