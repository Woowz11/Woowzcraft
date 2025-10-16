package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.util.debug.DebugEntityBlockIntersection;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debug.DebugValueAccess;

public class EntityBlockIntersectionDebugRenderer implements DebugRenderer.SimpleDebugRenderer {
   private static final float PADDING = 0.02F;

   @Override
   public void render(PoseStack $$0, MultiBufferSource $$1, double $$2, double $$3, double $$4, DebugValueAccess $$5, Frustum $$6) {
      $$5.forEachBlock(DebugSubscriptions.ENTITY_BLOCK_INTERSECTIONS, ($$2x, $$3x) -> {
         float $$4xx = ARGB.redFloat($$3x.color());
         float $$5xx = ARGB.greenFloat($$3x.color());
         float $$6xx = ARGB.blueFloat($$3x.color());
         float $$7 = ARGB.alphaFloat($$3x.color());
         DebugRenderer.renderFilledBox($$0, $$1, $$2x, 0.02F, $$4xx, $$5xx, $$6xx, $$7);
      });
   }
}
