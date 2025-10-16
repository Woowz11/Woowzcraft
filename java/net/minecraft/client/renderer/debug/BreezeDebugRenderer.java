package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.util.debug.DebugBreezeInfo;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class BreezeDebugRenderer implements DebugRenderer.SimpleDebugRenderer {
   private static final int JUMP_TARGET_LINE_COLOR = ARGB.color(255, 255, 100, 255);
   private static final int TARGET_LINE_COLOR = ARGB.color(255, 100, 255, 255);
   private static final int INNER_CIRCLE_COLOR = ARGB.color(255, 0, 255, 0);
   private static final int MIDDLE_CIRCLE_COLOR = ARGB.color(255, 255, 165, 0);
   private static final int OUTER_CIRCLE_COLOR = ARGB.color(255, 255, 0, 0);
   private static final int CIRCLE_VERTICES = 20;
   private static final float SEGMENT_SIZE_RADIANS = (float) (Math.PI / 10);
   private final Minecraft minecraft;

   public BreezeDebugRenderer(Minecraft $$0) {
      this.minecraft = $$0;
   }

   @Override
   public void render(PoseStack $$0, MultiBufferSource $$1, double $$2, double $$3, double $$4, DebugValueAccess $$5, Frustum $$6) {
      ClientLevel $$7 = this.minecraft.level;
      $$5.forEachEntity(
         DebugSubscriptions.BREEZES,
         ($$6x, $$7x) -> {
            $$7x.attackTarget()
               .map($$7::getEntity)
               .map($$0xx -> $$0xx.getPosition(this.minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(true)))
               .ifPresent($$6xx -> {
                  drawLine($$0, $$1, $$2, $$3, $$4, $$6x.position(), $$6xx, TARGET_LINE_COLOR);
                  Vec3 $$7xxx = $$6xx.add(0.0, 0.01F, 0.0);
                  drawCircle($$0.last().pose(), $$2, $$3, $$4, $$1.getBuffer(RenderType.debugLineStrip(2.0)), $$7xxx, 4.0F, INNER_CIRCLE_COLOR);
                  drawCircle($$0.last().pose(), $$2, $$3, $$4, $$1.getBuffer(RenderType.debugLineStrip(2.0)), $$7xxx, 8.0F, MIDDLE_CIRCLE_COLOR);
                  drawCircle($$0.last().pose(), $$2, $$3, $$4, $$1.getBuffer(RenderType.debugLineStrip(2.0)), $$7xxx, 24.0F, OUTER_CIRCLE_COLOR);
               });
            $$7x.jumpTarget().ifPresent($$6xx -> {
               drawLine($$0, $$1, $$2, $$3, $$4, $$6x.position(), $$6xx.getCenter(), JUMP_TARGET_LINE_COLOR);
               DebugRenderer.renderFilledBox(
                  $$0, $$1, AABB.unitCubeFromLowerCorner(Vec3.atLowerCornerOf($$6xx)).move(-$$2, -$$3, -$$4), 1.0F, 0.0F, 0.0F, 1.0F
               );
            });
         }
      );
   }

   private static void drawLine(PoseStack $$0, MultiBufferSource $$1, double $$2, double $$3, double $$4, Vec3 $$5, Vec3 $$6, int $$7) {
      VertexConsumer $$8 = $$1.getBuffer(RenderType.debugLineStrip(2.0));
      $$8.addVertex($$0.last(), (float)($$5.x - $$2), (float)($$5.y - $$3), (float)($$5.z - $$4)).setColor($$7);
      $$8.addVertex($$0.last(), (float)($$6.x - $$2), (float)($$6.y - $$3), (float)($$6.z - $$4)).setColor($$7);
   }

   private static void drawCircle(Matrix4f $$0, double $$1, double $$2, double $$3, VertexConsumer $$4, Vec3 $$5, float $$6, int $$7) {
      for(int $$8 = 0; $$8 < 20; ++$$8) {
         drawCircleVertex($$8, $$0, $$1, $$2, $$3, $$4, $$5, $$6, $$7);
      }

      drawCircleVertex(0, $$0, $$1, $$2, $$3, $$4, $$5, $$6, $$7);
   }

   private static void drawCircleVertex(int $$0, Matrix4f $$1, double $$2, double $$3, double $$4, VertexConsumer $$5, Vec3 $$6, float $$7, int $$8) {
      float $$9 = (float)$$0 * (float) (Math.PI / 10);
      Vec3 $$10 = $$6.add((double)$$7 * Math.cos((double)$$9), 0.0, (double)$$7 * Math.sin((double)$$9));
      $$5.addVertex($$1, (float)($$10.x - $$2), (float)($$10.y - $$3), (float)($$10.z - $$4)).setColor($$8);
   }
}
