package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.util.debug.DebugGameEventInfo;
import net.minecraft.util.debug.DebugGameEventListenerInfo;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;

public class GameEventListenerRenderer implements DebugRenderer.SimpleDebugRenderer {
   private static final float BOX_HEIGHT = 1.0F;

   private void forEachListener(DebugValueAccess $$0, GameEventListenerRenderer.ListenerVisitor $$1) {
      $$0.forEachBlock(DebugSubscriptions.GAME_EVENT_LISTENERS, ($$1x, $$2) -> $$1.accept($$1x.getCenter(), $$2.listenerRadius()));
      $$0.forEachEntity(DebugSubscriptions.GAME_EVENT_LISTENERS, ($$1x, $$2) -> $$1.accept($$1x.position(), $$2.listenerRadius()));
   }

   @Override
   public void render(PoseStack $$0, MultiBufferSource $$1, double $$2, double $$3, double $$4, DebugValueAccess $$5, Frustum $$6) {
      VertexConsumer $$7 = $$1.getBuffer(RenderType.lines());
      this.forEachListener($$5, ($$5x, $$6x) -> {
         double $$7xx = (double)$$6x * 2.0;
         DebugRenderer.renderVoxelShape($$0, $$7, Shapes.create(AABB.ofSize($$5x, $$7xx, $$7xx, $$7xx)), -$$2, -$$3, -$$4, 1.0F, 1.0F, 0.0F, 0.35F, true);
      });
      VertexConsumer $$8 = $$1.getBuffer(RenderType.debugFilledBox());
      this.forEachListener(
         $$5,
         ($$5x, $$6x) -> ShapeRenderer.addChainedFilledBoxVertices(
               $$0,
               $$8,
               $$5x.x() - 0.25 - $$2,
               $$5x.y() - $$3,
               $$5x.z() - 0.25 - $$4,
               $$5x.x() + 0.25 - $$2,
               $$5x.y() - $$3 + 1.0,
               $$5x.z() + 0.25 - $$4,
               1.0F,
               1.0F,
               0.0F,
               0.35F
            )
      );
      this.forEachListener($$5, ($$2x, $$3x) -> {
         DebugRenderer.renderFloatingText($$0, $$1, "Listener Origin", $$2x.x(), $$2x.y() + 1.8F, $$2x.z(), -1, 0.025F);
         DebugRenderer.renderFloatingText($$0, $$1, BlockPos.containing($$2x).toString(), $$2x.x(), $$2x.y() + 1.5, $$2x.z(), -6959665, 0.025F);
      });
      $$5.forEachEvent(DebugSubscriptions.GAME_EVENTS, ($$2x, $$3x, $$4x) -> {
         Vec3 $$5xx = $$2x.pos();
         double $$6xx = 0.4;
         AABB $$7xx = AABB.ofSize($$5xx.add(0.0, 0.5, 0.0), 0.4, 0.9, 0.4);
         renderFilledBox($$0, $$1, $$7xx, 1.0F, 1.0F, 1.0F, 0.2F);
         DebugRenderer.renderFloatingText($$0, $$1, $$2x.event().getRegisteredName(), $$5xx.x, $$5xx.y + 0.85F, $$5xx.z, -7564911, 0.0075F);
      });
   }

   private static void renderFilledBox(PoseStack $$0, MultiBufferSource $$1, AABB $$2, float $$3, float $$4, float $$5, float $$6) {
      Camera $$7 = Minecraft.getInstance().gameRenderer.getMainCamera();
      if ($$7.isInitialized()) {
         Vec3 $$8 = $$7.getPosition().reverse();
         DebugRenderer.renderFilledBox($$0, $$1, $$2.move($$8), $$3, $$4, $$5, $$6);
      }
   }

   @FunctionalInterface
   interface ListenerVisitor {
      void accept(Vec3 var1, int var2);
   }
}
