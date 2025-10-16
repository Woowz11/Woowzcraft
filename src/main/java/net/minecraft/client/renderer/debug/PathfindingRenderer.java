package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Locale;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.debug.DebugPathInfo;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;

public class PathfindingRenderer implements DebugRenderer.SimpleDebugRenderer {
   private static final float MAX_RENDER_DIST = 80.0F;
   private static final int MAX_TARGETING_DIST = 8;
   private static final boolean SHOW_ONLY_SELECTED = false;
   private static final boolean SHOW_OPEN_CLOSED = true;
   private static final boolean SHOW_OPEN_CLOSED_COST_MALUS = false;
   private static final boolean SHOW_OPEN_CLOSED_NODE_TYPE_WITH_TEXT = false;
   private static final boolean SHOW_OPEN_CLOSED_NODE_TYPE_WITH_BOX = true;
   private static final boolean SHOW_GROUND_LABELS = true;
   private static final float TEXT_SCALE = 0.02F;

   @Override
   public void render(PoseStack $$0, MultiBufferSource $$1, double $$2, double $$3, double $$4, DebugValueAccess $$5, Frustum $$6) {
      $$5.forEachEntity(DebugSubscriptions.ENTITY_PATHS, ($$5x, $$6x) -> renderPath($$0, $$1, $$2, $$3, $$4, $$6x.path(), $$6x.maxNodeDistance()));
   }

   private static void renderPath(PoseStack $$0, MultiBufferSource $$1, double $$2, double $$3, double $$4, Path $$5, float $$6) {
      renderPath($$0, $$1, $$5, $$6, true, true, $$2, $$3, $$4);
   }

   public static void renderPath(PoseStack $$0, MultiBufferSource $$1, Path $$2, float $$3, boolean $$4, boolean $$5, double $$6, double $$7, double $$8) {
      renderPathLine($$0, $$1.getBuffer(RenderType.debugLineStrip(6.0)), $$2, $$6, $$7, $$8);
      BlockPos $$9 = $$2.getTarget();
      if (distanceToCamera($$9, $$6, $$7, $$8) <= 80.0F) {
         DebugRenderer.renderFilledBox(
            $$0,
            $$1,
            new AABB(
                  (double)((float)$$9.getX() + 0.25F),
                  (double)((float)$$9.getY() + 0.25F),
                  (double)$$9.getZ() + 0.25,
                  (double)((float)$$9.getX() + 0.75F),
                  (double)((float)$$9.getY() + 0.75F),
                  (double)((float)$$9.getZ() + 0.75F)
               )
               .move(-$$6, -$$7, -$$8),
            0.0F,
            1.0F,
            0.0F,
            0.5F
         );

         for(int $$10 = 0; $$10 < $$2.getNodeCount(); ++$$10) {
            Node $$11 = $$2.getNode($$10);
            if (distanceToCamera($$11.asBlockPos(), $$6, $$7, $$8) <= 80.0F) {
               float $$12 = $$10 == $$2.getNextNodeIndex() ? 1.0F : 0.0F;
               float $$13 = $$10 == $$2.getNextNodeIndex() ? 0.0F : 1.0F;
               DebugRenderer.renderFilledBox(
                  $$0,
                  $$1,
                  new AABB(
                        (double)((float)$$11.x + 0.5F - $$3),
                        (double)((float)$$11.y + 0.01F * (float)$$10),
                        (double)((float)$$11.z + 0.5F - $$3),
                        (double)((float)$$11.x + 0.5F + $$3),
                        (double)((float)$$11.y + 0.25F + 0.01F * (float)$$10),
                        (double)((float)$$11.z + 0.5F + $$3)
                     )
                     .move(-$$6, -$$7, -$$8),
                  $$12,
                  0.0F,
                  $$13,
                  0.5F
               );
            }
         }
      }

      Path.DebugData $$14 = $$2.debugData();
      if ($$4 && $$14 != null) {
         for(Node $$15 : $$14.closedSet()) {
            if (distanceToCamera($$15.asBlockPos(), $$6, $$7, $$8) <= 80.0F) {
               DebugRenderer.renderFilledBox(
                  $$0,
                  $$1,
                  new AABB(
                        (double)((float)$$15.x + 0.5F - $$3 / 2.0F),
                        (double)((float)$$15.y + 0.01F),
                        (double)((float)$$15.z + 0.5F - $$3 / 2.0F),
                        (double)((float)$$15.x + 0.5F + $$3 / 2.0F),
                        (double)$$15.y + 0.1,
                        (double)((float)$$15.z + 0.5F + $$3 / 2.0F)
                     )
                     .move(-$$6, -$$7, -$$8),
                  1.0F,
                  0.8F,
                  0.8F,
                  0.5F
               );
            }
         }

         for(Node $$16 : $$14.openSet()) {
            if (distanceToCamera($$16.asBlockPos(), $$6, $$7, $$8) <= 80.0F) {
               DebugRenderer.renderFilledBox(
                  $$0,
                  $$1,
                  new AABB(
                        (double)((float)$$16.x + 0.5F - $$3 / 2.0F),
                        (double)((float)$$16.y + 0.01F),
                        (double)((float)$$16.z + 0.5F - $$3 / 2.0F),
                        (double)((float)$$16.x + 0.5F + $$3 / 2.0F),
                        (double)$$16.y + 0.1,
                        (double)((float)$$16.z + 0.5F + $$3 / 2.0F)
                     )
                     .move(-$$6, -$$7, -$$8),
                  0.8F,
                  1.0F,
                  1.0F,
                  0.5F
               );
            }
         }
      }

      if ($$5) {
         for(int $$17 = 0; $$17 < $$2.getNodeCount(); ++$$17) {
            Node $$18 = $$2.getNode($$17);
            if (distanceToCamera($$18.asBlockPos(), $$6, $$7, $$8) <= 80.0F) {
               DebugRenderer.renderFloatingText(
                  $$0, $$1, String.valueOf($$18.type), (double)$$18.x + 0.5, (double)$$18.y + 0.75, (double)$$18.z + 0.5, -1, 0.02F, true, 0.0F, true
               );
               DebugRenderer.renderFloatingText(
                  $$0,
                  $$1,
                  String.format(Locale.ROOT, "%.2f", $$18.costMalus),
                  (double)$$18.x + 0.5,
                  (double)$$18.y + 0.25,
                  (double)$$18.z + 0.5,
                  -1,
                  0.02F,
                  true,
                  0.0F,
                  true
               );
            }
         }
      }
   }

   public static void renderPathLine(PoseStack $$0, VertexConsumer $$1, Path $$2, double $$3, double $$4, double $$5) {
      for(int $$6 = 0; $$6 < $$2.getNodeCount(); ++$$6) {
         Node $$7 = $$2.getNode($$6);
         if (!(distanceToCamera($$7.asBlockPos(), $$3, $$4, $$5) > 80.0F)) {
            float $$8 = (float)$$6 / (float)$$2.getNodeCount() * 0.33F;
            int $$9 = $$6 == 0 ? -16777216 : ARGB.opaque(Mth.hsvToRgb($$8, 0.9F, 0.9F));
            $$1.addVertex($$0.last(), (float)((double)$$7.x - $$3 + 0.5), (float)((double)$$7.y - $$4 + 0.5), (float)((double)$$7.z - $$5 + 0.5))
               .setColor($$9);
         }
      }
   }

   private static float distanceToCamera(BlockPos $$0, double $$1, double $$2, double $$3) {
      return (float)(Math.abs((double)$$0.getX() - $$1) + Math.abs((double)$$0.getY() - $$2) + Math.abs((double)$$0.getZ() - $$3));
   }
}
