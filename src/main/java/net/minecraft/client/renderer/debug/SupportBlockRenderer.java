package net.minecraft.client.renderer.debug;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Collections;
import java.util.List;
import java.util.function.DoubleSupplier;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.shapes.CollisionContext;

public class SupportBlockRenderer implements DebugRenderer.SimpleDebugRenderer {
   private final Minecraft minecraft;
   private double lastUpdateTime = Double.MIN_VALUE;
   private List<Entity> surroundEntities = Collections.emptyList();

   public SupportBlockRenderer(Minecraft $$0) {
      this.minecraft = $$0;
   }

   @Override
   public void render(PoseStack $$0, MultiBufferSource $$1, double $$2, double $$3, double $$4, DebugValueAccess $$5, Frustum $$6) {
      double $$7 = (double)Util.getNanos();
      if ($$7 - this.lastUpdateTime > 1.0E8) {
         this.lastUpdateTime = $$7;
         Entity $$8 = this.minecraft.gameRenderer.getMainCamera().getEntity();
         this.surroundEntities = ImmutableList.copyOf($$8.level().getEntities($$8, $$8.getBoundingBox().inflate(16.0)));
      }

      Player $$9 = this.minecraft.player;
      if ($$9 != null && $$9.mainSupportingBlockPos.isPresent()) {
         this.drawHighlights($$0, $$1, $$2, $$3, $$4, $$9, () -> 0.0, 1.0F, 0.0F, 0.0F);
      }

      for(Entity $$10 : this.surroundEntities) {
         if ($$10 != $$9) {
            this.drawHighlights($$0, $$1, $$2, $$3, $$4, $$10, () -> this.getBias($$10), 0.0F, 1.0F, 0.0F);
         }
      }
   }

   private void drawHighlights(
      PoseStack $$0, MultiBufferSource $$1, double $$2, double $$3, double $$4, Entity $$5, DoubleSupplier $$6, float $$7, float $$8, float $$9
   ) {
      $$5.mainSupportingBlockPos.ifPresent($$10 -> {
         double $$11 = $$6.getAsDouble();
         BlockPos $$12 = $$5.getOnPos();
         this.highlightPosition($$12, $$0, $$2, $$3, $$4, $$1, 0.02 + $$11, $$7, $$8, $$9);
         BlockPos $$13 = $$5.getOnPosLegacy();
         if (!$$13.equals($$12)) {
            this.highlightPosition($$13, $$0, $$2, $$3, $$4, $$1, 0.04 + $$11, 0.0F, 1.0F, 1.0F);
         }
      });
   }

   private double getBias(Entity $$0) {
      return 0.02 * (double)(String.valueOf((double)$$0.getId() + 0.132453657).hashCode() % 1000) / 1000.0;
   }

   private void highlightPosition(
      BlockPos $$0, PoseStack $$1, double $$2, double $$3, double $$4, MultiBufferSource $$5, double $$6, float $$7, float $$8, float $$9
   ) {
      double $$10 = (double)$$0.getX() - $$2 - 2.0 * $$6;
      double $$11 = (double)$$0.getY() - $$3 - 2.0 * $$6;
      double $$12 = (double)$$0.getZ() - $$4 - 2.0 * $$6;
      double $$13 = $$10 + 1.0 + 4.0 * $$6;
      double $$14 = $$11 + 1.0 + 4.0 * $$6;
      double $$15 = $$12 + 1.0 + 4.0 * $$6;
      ShapeRenderer.renderLineBox($$1.last(), $$5.getBuffer(RenderType.lines()), $$10, $$11, $$12, $$13, $$14, $$15, $$7, $$8, $$9, 0.4F);
      DebugRenderer.renderVoxelShape(
         $$1,
         $$5.getBuffer(RenderType.lines()),
         this.minecraft.level.getBlockState($$0).getCollisionShape(this.minecraft.level, $$0, CollisionContext.empty()).move($$0),
         -$$2,
         -$$3,
         -$$4,
         $$7,
         $$8,
         $$9,
         1.0F,
         false
      );
   }
}
