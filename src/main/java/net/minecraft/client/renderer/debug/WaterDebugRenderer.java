package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;

public class WaterDebugRenderer implements DebugRenderer.SimpleDebugRenderer {
   private final Minecraft minecraft;

   public WaterDebugRenderer(Minecraft $$0) {
      this.minecraft = $$0;
   }

   @Override
   public void render(PoseStack $$0, MultiBufferSource $$1, double $$2, double $$3, double $$4, DebugValueAccess $$5, Frustum $$6) {
      BlockPos $$7 = this.minecraft.player.blockPosition();
      LevelReader $$8 = this.minecraft.player.level();

      for(BlockPos $$9 : BlockPos.betweenClosed($$7.offset(-10, -10, -10), $$7.offset(10, 10, 10))) {
         FluidState $$10 = $$8.getFluidState($$9);
         if ($$10.is(FluidTags.WATER)) {
            double $$11 = (double)((float)$$9.getY() + $$10.getHeight($$8, $$9));
            DebugRenderer.renderFilledBox(
               $$0,
               $$1,
               new AABB(
                     (double)((float)$$9.getX() + 0.01F),
                     (double)((float)$$9.getY() + 0.01F),
                     (double)((float)$$9.getZ() + 0.01F),
                     (double)((float)$$9.getX() + 0.99F),
                     $$11,
                     (double)((float)$$9.getZ() + 0.99F)
                  )
                  .move(-$$2, -$$3, -$$4),
               0.0F,
               1.0F,
               0.0F,
               0.15F
            );
         }
      }

      for(BlockPos $$12 : BlockPos.betweenClosed($$7.offset(-10, -10, -10), $$7.offset(10, 10, 10))) {
         FluidState $$13 = $$8.getFluidState($$12);
         if ($$13.is(FluidTags.WATER)) {
            DebugRenderer.renderFloatingText(
               $$0,
               $$1,
               String.valueOf($$13.getAmount()),
               (double)$$12.getX() + 0.5,
               (double)((float)$$12.getY() + $$13.getHeight($$8, $$12)),
               (double)$$12.getZ() + 0.5,
               -16777216
            );
         }
      }
   }
}
