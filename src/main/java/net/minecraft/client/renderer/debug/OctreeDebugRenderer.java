package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Octree;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.util.Mth;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.phys.AABB;
import org.apache.commons.lang3.mutable.MutableInt;

public class OctreeDebugRenderer implements DebugRenderer.SimpleDebugRenderer {
   private final Minecraft minecraft;

   public OctreeDebugRenderer(Minecraft $$0) {
      this.minecraft = $$0;
   }

   @Override
   public void render(PoseStack $$0, MultiBufferSource $$1, double $$2, double $$3, double $$4, DebugValueAccess $$5, Frustum $$6) {
      Octree $$7 = this.minecraft.levelRenderer.getSectionOcclusionGraph().getOctree();
      MutableInt $$8 = new MutableInt(0);
      $$7.visitNodes(($$6x, $$7x, $$8x, $$9) -> this.renderNode($$6x, $$0, $$1, $$2, $$3, $$4, $$8x, $$7x, $$8, $$9), $$6, 32);
   }

   private void renderNode(
      Octree.Node $$0, PoseStack $$1, MultiBufferSource $$2, double $$3, double $$4, double $$5, int $$6, boolean $$7, MutableInt $$8, boolean $$9
   ) {
      AABB $$10 = $$0.getAABB();
      double $$11 = $$10.getXsize();
      long $$12 = Math.round($$11 / 16.0);
      if ($$12 == 1L) {
         $$8.add(1);
         double $$13 = $$10.getCenter().x;
         double $$14 = $$10.getCenter().y;
         double $$15 = $$10.getCenter().z;
         int $$16 = $$9 ? -16711936 : -1;
         DebugRenderer.renderFloatingText($$1, $$2, String.valueOf($$8.getValue()), $$13, $$14, $$15, $$16, 0.3F);
      }

      VertexConsumer $$17 = $$2.getBuffer(RenderType.lines());
      long $$18 = $$12 + 5L;
      ShapeRenderer.renderLineBox(
         $$1.last(),
         $$17,
         $$10.deflate(0.1 * (double)$$6).move(-$$3, -$$4, -$$5),
         getColorComponent($$18, 0.3F),
         getColorComponent($$18, 0.8F),
         getColorComponent($$18, 0.5F),
         $$7 ? 0.4F : 1.0F
      );
   }

   private static float getColorComponent(long $$0, float $$1) {
      float $$2 = 0.1F;
      return Mth.frac($$1 * (float)$$0) * 0.9F + 0.1F;
   }
}
