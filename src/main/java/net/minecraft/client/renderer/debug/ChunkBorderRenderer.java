package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.util.ARGB;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import org.joml.Matrix4f;

public class ChunkBorderRenderer implements DebugRenderer.SimpleDebugRenderer {
   private final Minecraft minecraft;
   private static final int CELL_BORDER = ARGB.color(255, 0, 155, 155);
   private static final int YELLOW = ARGB.color(255, 255, 255, 0);

   public ChunkBorderRenderer(Minecraft $$0) {
      this.minecraft = $$0;
   }

   @Override
   public void render(PoseStack $$0, MultiBufferSource $$1, double $$2, double $$3, double $$4, DebugValueAccess $$5, Frustum $$6) {
      Entity $$7 = this.minecraft.gameRenderer.getMainCamera().getEntity();
      float $$8 = (float)((double)this.minecraft.level.getMinY() - $$3);
      float $$9 = (float)((double)(this.minecraft.level.getMaxY() + 1) - $$3);
      ChunkPos $$10 = $$7.chunkPosition();
      float $$11 = (float)((double)$$10.getMinBlockX() - $$2);
      float $$12 = (float)((double)$$10.getMinBlockZ() - $$4);
      VertexConsumer $$13 = $$1.getBuffer(RenderType.debugLineStrip(1.0));
      Matrix4f $$14 = $$0.last().pose();

      for(int $$15 = -16; $$15 <= 32; $$15 += 16) {
         for(int $$16 = -16; $$16 <= 32; $$16 += 16) {
            $$13.addVertex($$14, $$11 + (float)$$15, $$8, $$12 + (float)$$16).setColor(1.0F, 0.0F, 0.0F, 0.0F);
            $$13.addVertex($$14, $$11 + (float)$$15, $$8, $$12 + (float)$$16).setColor(1.0F, 0.0F, 0.0F, 0.5F);
            $$13.addVertex($$14, $$11 + (float)$$15, $$9, $$12 + (float)$$16).setColor(1.0F, 0.0F, 0.0F, 0.5F);
            $$13.addVertex($$14, $$11 + (float)$$15, $$9, $$12 + (float)$$16).setColor(1.0F, 0.0F, 0.0F, 0.0F);
         }
      }

      for(int $$17 = 2; $$17 < 16; $$17 += 2) {
         int $$18 = $$17 % 4 == 0 ? CELL_BORDER : YELLOW;
         $$13.addVertex($$14, $$11 + (float)$$17, $$8, $$12).setColor(1.0F, 1.0F, 0.0F, 0.0F);
         $$13.addVertex($$14, $$11 + (float)$$17, $$8, $$12).setColor($$18);
         $$13.addVertex($$14, $$11 + (float)$$17, $$9, $$12).setColor($$18);
         $$13.addVertex($$14, $$11 + (float)$$17, $$9, $$12).setColor(1.0F, 1.0F, 0.0F, 0.0F);
         $$13.addVertex($$14, $$11 + (float)$$17, $$8, $$12 + 16.0F).setColor(1.0F, 1.0F, 0.0F, 0.0F);
         $$13.addVertex($$14, $$11 + (float)$$17, $$8, $$12 + 16.0F).setColor($$18);
         $$13.addVertex($$14, $$11 + (float)$$17, $$9, $$12 + 16.0F).setColor($$18);
         $$13.addVertex($$14, $$11 + (float)$$17, $$9, $$12 + 16.0F).setColor(1.0F, 1.0F, 0.0F, 0.0F);
      }

      for(int $$19 = 2; $$19 < 16; $$19 += 2) {
         int $$20 = $$19 % 4 == 0 ? CELL_BORDER : YELLOW;
         $$13.addVertex($$14, $$11, $$8, $$12 + (float)$$19).setColor(1.0F, 1.0F, 0.0F, 0.0F);
         $$13.addVertex($$14, $$11, $$8, $$12 + (float)$$19).setColor($$20);
         $$13.addVertex($$14, $$11, $$9, $$12 + (float)$$19).setColor($$20);
         $$13.addVertex($$14, $$11, $$9, $$12 + (float)$$19).setColor(1.0F, 1.0F, 0.0F, 0.0F);
         $$13.addVertex($$14, $$11 + 16.0F, $$8, $$12 + (float)$$19).setColor(1.0F, 1.0F, 0.0F, 0.0F);
         $$13.addVertex($$14, $$11 + 16.0F, $$8, $$12 + (float)$$19).setColor($$20);
         $$13.addVertex($$14, $$11 + 16.0F, $$9, $$12 + (float)$$19).setColor($$20);
         $$13.addVertex($$14, $$11 + 16.0F, $$9, $$12 + (float)$$19).setColor(1.0F, 1.0F, 0.0F, 0.0F);
      }

      for(int $$21 = this.minecraft.level.getMinY(); $$21 <= this.minecraft.level.getMaxY() + 1; $$21 += 2) {
         float $$22 = (float)((double)$$21 - $$3);
         int $$23 = $$21 % 8 == 0 ? CELL_BORDER : YELLOW;
         $$13.addVertex($$14, $$11, $$22, $$12).setColor(1.0F, 1.0F, 0.0F, 0.0F);
         $$13.addVertex($$14, $$11, $$22, $$12).setColor($$23);
         $$13.addVertex($$14, $$11, $$22, $$12 + 16.0F).setColor($$23);
         $$13.addVertex($$14, $$11 + 16.0F, $$22, $$12 + 16.0F).setColor($$23);
         $$13.addVertex($$14, $$11 + 16.0F, $$22, $$12).setColor($$23);
         $$13.addVertex($$14, $$11, $$22, $$12).setColor($$23);
         $$13.addVertex($$14, $$11, $$22, $$12).setColor(1.0F, 1.0F, 0.0F, 0.0F);
      }

      $$13 = $$1.getBuffer(RenderType.debugLineStrip(2.0));

      for(int $$24 = 0; $$24 <= 16; $$24 += 16) {
         for(int $$25 = 0; $$25 <= 16; $$25 += 16) {
            $$13.addVertex($$14, $$11 + (float)$$24, $$8, $$12 + (float)$$25).setColor(0.25F, 0.25F, 1.0F, 0.0F);
            $$13.addVertex($$14, $$11 + (float)$$24, $$8, $$12 + (float)$$25).setColor(0.25F, 0.25F, 1.0F, 1.0F);
            $$13.addVertex($$14, $$11 + (float)$$24, $$9, $$12 + (float)$$25).setColor(0.25F, 0.25F, 1.0F, 1.0F);
            $$13.addVertex($$14, $$11 + (float)$$24, $$9, $$12 + (float)$$25).setColor(0.25F, 0.25F, 1.0F, 0.0F);
         }
      }

      for(int $$26 = this.minecraft.level.getMinY(); $$26 <= this.minecraft.level.getMaxY() + 1; $$26 += 16) {
         float $$27 = (float)((double)$$26 - $$3);
         $$13.addVertex($$14, $$11, $$27, $$12).setColor(0.25F, 0.25F, 1.0F, 0.0F);
         $$13.addVertex($$14, $$11, $$27, $$12).setColor(0.25F, 0.25F, 1.0F, 1.0F);
         $$13.addVertex($$14, $$11, $$27, $$12 + 16.0F).setColor(0.25F, 0.25F, 1.0F, 1.0F);
         $$13.addVertex($$14, $$11 + 16.0F, $$27, $$12 + 16.0F).setColor(0.25F, 0.25F, 1.0F, 1.0F);
         $$13.addVertex($$14, $$11 + 16.0F, $$27, $$12).setColor(0.25F, 0.25F, 1.0F, 1.0F);
         $$13.addVertex($$14, $$11, $$27, $$12).setColor(0.25F, 0.25F, 1.0F, 1.0F);
         $$13.addVertex($$14, $$11, $$27, $$12).setColor(0.25F, 0.25F, 1.0F, 0.0F);
      }
   }
}
