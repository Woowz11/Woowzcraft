package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.level.redstone.Orientation;
import org.joml.Vector3f;

public class RedstoneWireOrientationsRenderer implements DebugRenderer.SimpleDebugRenderer {
   @Override
   public void render(PoseStack $$0, MultiBufferSource $$1, double $$2, double $$3, double $$4, DebugValueAccess $$5, Frustum $$6) {
      VertexConsumer $$7 = $$1.getBuffer(RenderType.lines());
      $$5.forEachBlock(DebugSubscriptions.REDSTONE_WIRE_ORIENTATIONS, ($$5x, $$6x) -> {
         Vector3f $$7xx = $$5x.getBottomCenter().subtract($$2, $$3 - 0.1, $$4).toVector3f();
         ShapeRenderer.renderVector($$0, $$7, $$7xx, $$6x.getFront().getUnitVec3().scale(0.5), -16776961);
         ShapeRenderer.renderVector($$0, $$7, $$7xx, $$6x.getUp().getUnitVec3().scale(0.4), -65536);
         ShapeRenderer.renderVector($$0, $$7, $$7xx, $$6x.getSide().getUnitVec3().scale(0.3), -256);
      });
   }
}
