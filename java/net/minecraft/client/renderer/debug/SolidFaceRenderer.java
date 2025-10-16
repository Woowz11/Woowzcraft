package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Matrix4f;

public class SolidFaceRenderer implements DebugRenderer.SimpleDebugRenderer {
   private final Minecraft minecraft;

   public SolidFaceRenderer(Minecraft $$0) {
      this.minecraft = $$0;
   }

   @Override
   public void render(PoseStack $$0, MultiBufferSource $$1, double $$2, double $$3, double $$4, DebugValueAccess $$5, Frustum $$6) {
      Matrix4f $$7 = $$0.last().pose();
      BlockGetter $$8 = this.minecraft.player.level();
      BlockPos $$9 = BlockPos.containing($$2, $$3, $$4);

      for(BlockPos $$10 : BlockPos.betweenClosed($$9.offset(-6, -6, -6), $$9.offset(6, 6, 6))) {
         BlockState $$11 = $$8.getBlockState($$10);
         if (!$$11.is(Blocks.AIR)) {
            VoxelShape $$12 = $$11.getShape($$8, $$10);

            for(AABB $$13 : $$12.toAabbs()) {
               AABB $$14 = $$13.move($$10).inflate(0.002);
               float $$15 = (float)($$14.minX - $$2);
               float $$16 = (float)($$14.minY - $$3);
               float $$17 = (float)($$14.minZ - $$4);
               float $$18 = (float)($$14.maxX - $$2);
               float $$19 = (float)($$14.maxY - $$3);
               float $$20 = (float)($$14.maxZ - $$4);
               int $$21 = -2130771968;
               if ($$11.isFaceSturdy($$8, $$10, Direction.WEST)) {
                  VertexConsumer $$22 = $$1.getBuffer(RenderType.debugFilledBox());
                  $$22.addVertex($$7, $$15, $$16, $$17).setColor(-2130771968);
                  $$22.addVertex($$7, $$15, $$16, $$20).setColor(-2130771968);
                  $$22.addVertex($$7, $$15, $$19, $$17).setColor(-2130771968);
                  $$22.addVertex($$7, $$15, $$19, $$20).setColor(-2130771968);
               }

               if ($$11.isFaceSturdy($$8, $$10, Direction.SOUTH)) {
                  VertexConsumer $$23 = $$1.getBuffer(RenderType.debugFilledBox());
                  $$23.addVertex($$7, $$15, $$19, $$20).setColor(-2130771968);
                  $$23.addVertex($$7, $$15, $$16, $$20).setColor(-2130771968);
                  $$23.addVertex($$7, $$18, $$19, $$20).setColor(-2130771968);
                  $$23.addVertex($$7, $$18, $$16, $$20).setColor(-2130771968);
               }

               if ($$11.isFaceSturdy($$8, $$10, Direction.EAST)) {
                  VertexConsumer $$24 = $$1.getBuffer(RenderType.debugFilledBox());
                  $$24.addVertex($$7, $$18, $$16, $$20).setColor(-2130771968);
                  $$24.addVertex($$7, $$18, $$16, $$17).setColor(-2130771968);
                  $$24.addVertex($$7, $$18, $$19, $$20).setColor(-2130771968);
                  $$24.addVertex($$7, $$18, $$19, $$17).setColor(-2130771968);
               }

               if ($$11.isFaceSturdy($$8, $$10, Direction.NORTH)) {
                  VertexConsumer $$25 = $$1.getBuffer(RenderType.debugFilledBox());
                  $$25.addVertex($$7, $$18, $$19, $$17).setColor(-2130771968);
                  $$25.addVertex($$7, $$18, $$16, $$17).setColor(-2130771968);
                  $$25.addVertex($$7, $$15, $$19, $$17).setColor(-2130771968);
                  $$25.addVertex($$7, $$15, $$16, $$17).setColor(-2130771968);
               }

               if ($$11.isFaceSturdy($$8, $$10, Direction.DOWN)) {
                  VertexConsumer $$26 = $$1.getBuffer(RenderType.debugFilledBox());
                  $$26.addVertex($$7, $$15, $$16, $$17).setColor(-2130771968);
                  $$26.addVertex($$7, $$18, $$16, $$17).setColor(-2130771968);
                  $$26.addVertex($$7, $$15, $$16, $$20).setColor(-2130771968);
                  $$26.addVertex($$7, $$18, $$16, $$20).setColor(-2130771968);
               }

               if ($$11.isFaceSturdy($$8, $$10, Direction.UP)) {
                  VertexConsumer $$27 = $$1.getBuffer(RenderType.debugFilledBox());
                  $$27.addVertex($$7, $$15, $$19, $$17).setColor(-2130771968);
                  $$27.addVertex($$7, $$15, $$19, $$20).setColor(-2130771968);
                  $$27.addVertex($$7, $$18, $$19, $$17).setColor(-2130771968);
                  $$27.addVertex($$7, $$18, $$19, $$20).setColor(-2130771968);
               }
            }
         }
      }
   }
}
