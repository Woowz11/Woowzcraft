package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SectionOcclusionGraph;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.debug.DebugValueAccess;
import org.joml.Matrix4f;
import org.joml.Vector4f;

public class ChunkCullingDebugRenderer implements DebugRenderer.SimpleDebugRenderer {
   public static final Direction[] DIRECTIONS = Direction.values();
   private final Minecraft minecraft;

   public ChunkCullingDebugRenderer(Minecraft $$0) {
      this.minecraft = $$0;
   }

   @Override
   public void render(PoseStack $$0, MultiBufferSource $$1, double $$2, double $$3, double $$4, DebugValueAccess $$5, Frustum $$6) {
      LevelRenderer $$7 = this.minecraft.levelRenderer;
      boolean $$8 = this.minecraft.debugEntries.isCurrentlyEnabled(DebugScreenEntries.CHUNK_SECTION_PATHS);
      boolean $$9 = this.minecraft.debugEntries.isCurrentlyEnabled(DebugScreenEntries.CHUNK_SECTION_VISIBILITY);
      if ($$8 || $$9) {
         SectionOcclusionGraph $$10 = $$7.getSectionOcclusionGraph();

         for(SectionRenderDispatcher.RenderSection $$11 : $$7.getVisibleSections()) {
            SectionOcclusionGraph.Node $$12 = $$10.getNode($$11);
            if ($$12 != null) {
               BlockPos $$13 = $$11.getRenderOrigin();
               $$0.pushPose();
               $$0.translate((double)$$13.getX() - $$2, (double)$$13.getY() - $$3, (double)$$13.getZ() - $$4);
               Matrix4f $$14 = $$0.last().pose();
               if ($$8) {
                  VertexConsumer $$15 = $$1.getBuffer(RenderType.lines());
                  int $$16 = $$12.step == 0 ? 0 : Mth.hsvToRgb((float)$$12.step / 50.0F, 0.9F, 0.9F);
                  int $$17 = $$16 >> 16 & 0xFF;
                  int $$18 = $$16 >> 8 & 0xFF;
                  int $$19 = $$16 & 0xFF;

                  for(int $$20 = 0; $$20 < DIRECTIONS.length; ++$$20) {
                     if ($$12.hasSourceDirection($$20)) {
                        Direction $$21 = DIRECTIONS[$$20];
                        $$15.addVertex($$14, 8.0F, 8.0F, 8.0F)
                           .setColor($$17, $$18, $$19, 255)
                           .setNormal((float)$$21.getStepX(), (float)$$21.getStepY(), (float)$$21.getStepZ());
                        $$15.addVertex($$14, (float)(8 - 16 * $$21.getStepX()), (float)(8 - 16 * $$21.getStepY()), (float)(8 - 16 * $$21.getStepZ()))
                           .setColor($$17, $$18, $$19, 255)
                           .setNormal((float)$$21.getStepX(), (float)$$21.getStepY(), (float)$$21.getStepZ());
                     }
                  }
               }

               if ($$9 && $$11.getSectionMesh().hasRenderableLayers()) {
                  VertexConsumer $$22 = $$1.getBuffer(RenderType.lines());
                  int $$23 = 0;

                  for(Direction $$24 : DIRECTIONS) {
                     for(Direction $$25 : DIRECTIONS) {
                        boolean $$26 = $$11.getSectionMesh().facesCanSeeEachother($$24, $$25);
                        if (!$$26) {
                           ++$$23;
                           $$22.addVertex($$14, (float)(8 + 8 * $$24.getStepX()), (float)(8 + 8 * $$24.getStepY()), (float)(8 + 8 * $$24.getStepZ()))
                              .setColor(255, 0, 0, 255)
                              .setNormal((float)$$24.getStepX(), (float)$$24.getStepY(), (float)$$24.getStepZ());
                           $$22.addVertex($$14, (float)(8 + 8 * $$25.getStepX()), (float)(8 + 8 * $$25.getStepY()), (float)(8 + 8 * $$25.getStepZ()))
                              .setColor(255, 0, 0, 255)
                              .setNormal((float)$$25.getStepX(), (float)$$25.getStepY(), (float)$$25.getStepZ());
                        }
                     }
                  }

                  if ($$23 > 0) {
                     VertexConsumer $$27 = $$1.getBuffer(RenderType.debugQuads());
                     float $$28 = 0.5F;
                     float $$29 = 0.2F;
                     $$27.addVertex($$14, 0.5F, 15.5F, 0.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                     $$27.addVertex($$14, 15.5F, 15.5F, 0.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                     $$27.addVertex($$14, 15.5F, 15.5F, 15.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                     $$27.addVertex($$14, 0.5F, 15.5F, 15.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                     $$27.addVertex($$14, 0.5F, 0.5F, 15.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                     $$27.addVertex($$14, 15.5F, 0.5F, 15.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                     $$27.addVertex($$14, 15.5F, 0.5F, 0.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                     $$27.addVertex($$14, 0.5F, 0.5F, 0.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                     $$27.addVertex($$14, 0.5F, 15.5F, 0.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                     $$27.addVertex($$14, 0.5F, 15.5F, 15.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                     $$27.addVertex($$14, 0.5F, 0.5F, 15.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                     $$27.addVertex($$14, 0.5F, 0.5F, 0.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                     $$27.addVertex($$14, 15.5F, 0.5F, 0.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                     $$27.addVertex($$14, 15.5F, 0.5F, 15.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                     $$27.addVertex($$14, 15.5F, 15.5F, 15.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                     $$27.addVertex($$14, 15.5F, 15.5F, 0.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                     $$27.addVertex($$14, 0.5F, 0.5F, 0.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                     $$27.addVertex($$14, 15.5F, 0.5F, 0.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                     $$27.addVertex($$14, 15.5F, 15.5F, 0.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                     $$27.addVertex($$14, 0.5F, 15.5F, 0.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                     $$27.addVertex($$14, 0.5F, 15.5F, 15.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                     $$27.addVertex($$14, 15.5F, 15.5F, 15.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                     $$27.addVertex($$14, 15.5F, 0.5F, 15.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                     $$27.addVertex($$14, 0.5F, 0.5F, 15.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                  }
               }

               $$0.popPose();
            }
         }
      }

      Frustum $$30 = $$7.getCapturedFrustum();
      if ($$30 != null) {
         $$0.pushPose();
         $$0.translate((float)($$30.getCamX() - $$2), (float)($$30.getCamY() - $$3), (float)($$30.getCamZ() - $$4));
         Matrix4f $$31 = $$0.last().pose();
         Vector4f[] $$32 = $$30.getFrustumPoints();
         VertexConsumer $$33 = $$1.getBuffer(RenderType.debugQuads());
         this.addFrustumQuad($$33, $$31, $$32, 0, 1, 2, 3, 0, 1, 1);
         this.addFrustumQuad($$33, $$31, $$32, 4, 5, 6, 7, 1, 0, 0);
         this.addFrustumQuad($$33, $$31, $$32, 0, 1, 5, 4, 1, 1, 0);
         this.addFrustumQuad($$33, $$31, $$32, 2, 3, 7, 6, 0, 0, 1);
         this.addFrustumQuad($$33, $$31, $$32, 0, 4, 7, 3, 0, 1, 0);
         this.addFrustumQuad($$33, $$31, $$32, 1, 5, 6, 2, 1, 0, 1);
         VertexConsumer $$34 = $$1.getBuffer(RenderType.lines());
         this.addFrustumVertex($$34, $$31, $$32[0]);
         this.addFrustumVertex($$34, $$31, $$32[1]);
         this.addFrustumVertex($$34, $$31, $$32[1]);
         this.addFrustumVertex($$34, $$31, $$32[2]);
         this.addFrustumVertex($$34, $$31, $$32[2]);
         this.addFrustumVertex($$34, $$31, $$32[3]);
         this.addFrustumVertex($$34, $$31, $$32[3]);
         this.addFrustumVertex($$34, $$31, $$32[0]);
         this.addFrustumVertex($$34, $$31, $$32[4]);
         this.addFrustumVertex($$34, $$31, $$32[5]);
         this.addFrustumVertex($$34, $$31, $$32[5]);
         this.addFrustumVertex($$34, $$31, $$32[6]);
         this.addFrustumVertex($$34, $$31, $$32[6]);
         this.addFrustumVertex($$34, $$31, $$32[7]);
         this.addFrustumVertex($$34, $$31, $$32[7]);
         this.addFrustumVertex($$34, $$31, $$32[4]);
         this.addFrustumVertex($$34, $$31, $$32[0]);
         this.addFrustumVertex($$34, $$31, $$32[4]);
         this.addFrustumVertex($$34, $$31, $$32[1]);
         this.addFrustumVertex($$34, $$31, $$32[5]);
         this.addFrustumVertex($$34, $$31, $$32[2]);
         this.addFrustumVertex($$34, $$31, $$32[6]);
         this.addFrustumVertex($$34, $$31, $$32[3]);
         this.addFrustumVertex($$34, $$31, $$32[7]);
         $$0.popPose();
      }
   }

   private void addFrustumVertex(VertexConsumer $$0, Matrix4f $$1, Vector4f $$2) {
      $$0.addVertex($$1, $$2.x(), $$2.y(), $$2.z()).setColor(-16777216).setNormal(0.0F, 0.0F, -1.0F);
   }

   private void addFrustumQuad(VertexConsumer $$0, Matrix4f $$1, Vector4f[] $$2, int $$3, int $$4, int $$5, int $$6, int $$7, int $$8, int $$9) {
      float $$10 = 0.25F;
      $$0.addVertex($$1, $$2[$$3].x(), $$2[$$3].y(), $$2[$$3].z()).setColor((float)$$7, (float)$$8, (float)$$9, 0.25F);
      $$0.addVertex($$1, $$2[$$4].x(), $$2[$$4].y(), $$2[$$4].z()).setColor((float)$$7, (float)$$8, (float)$$9, 0.25F);
      $$0.addVertex($$1, $$2[$$5].x(), $$2[$$5].y(), $$2[$$5].z()).setColor((float)$$7, (float)$$8, (float)$$9, 0.25F);
      $$0.addVertex($$1, $$2[$$6].x(), $$2[$$6].y(), $$2[$$6].z()).setColor((float)$$7, (float)$$8, (float)$$9, 0.25F);
   }
}
