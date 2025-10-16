package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.util.debug.DebugStructureInfo;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public class StructureRenderer implements DebugRenderer.SimpleDebugRenderer {
   @Override
   public void render(PoseStack $$0, MultiBufferSource $$1, double $$2, double $$3, double $$4, DebugValueAccess $$5, Frustum $$6) {
      VertexConsumer $$7 = $$1.getBuffer(RenderType.lines());
      $$5.forEachChunk(DebugSubscriptions.STRUCTURES, ($$5x, $$6x) -> {
         for(DebugStructureInfo $$7xx : $$6x) {
            renderBox($$0, $$2, $$3, $$4, $$7, $$7xx.boundingBox(), 1.0F, 1.0F, 1.0F, 1.0F);

            for(DebugStructureInfo.Piece $$8 : $$7xx.pieces()) {
               if ($$8.isStart()) {
                  renderBox($$0, $$2, $$3, $$4, $$7, $$8.boundingBox(), 0.0F, 1.0F, 0.0F, 1.0F);
               } else {
                  renderBox($$0, $$2, $$3, $$4, $$7, $$8.boundingBox(), 0.0F, 0.0F, 1.0F, 1.0F);
               }
            }
         }
      });
   }

   private static void renderBox(
      PoseStack $$0, double $$1, double $$2, double $$3, VertexConsumer $$4, BoundingBox $$5, float $$6, float $$7, float $$8, float $$9
   ) {
      ShapeRenderer.renderLineBox(
         $$0.last(),
         $$4,
         (double)$$5.minX() - $$1,
         (double)$$5.minY() - $$2,
         (double)$$5.minZ() - $$3,
         (double)($$5.maxX() + 1) - $$1,
         (double)($$5.maxY() + 1) - $$2,
         (double)($$5.maxZ() + 1) - $$3,
         $$6,
         $$7,
         $$8,
         $$9,
         $$6,
         $$7,
         $$8
      );
   }
}
