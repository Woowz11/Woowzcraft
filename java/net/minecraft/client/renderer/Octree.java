package net.minecraft.client.renderer;

import javax.annotation.Nullable;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;

public class Octree {
   private final Octree.Branch root;
   final BlockPos cameraSectionCenter;

   public Octree(SectionPos $$0, int $$1, int $$2, int $$3) {
      int $$4 = $$1 * 2 + 1;
      int $$5 = Mth.smallestEncompassingPowerOfTwo($$4);
      int $$6 = $$1 * 16;
      BlockPos $$7 = $$0.origin();
      this.cameraSectionCenter = $$0.center();
      int $$8 = $$7.getX() - $$6;
      int $$9 = $$8 + $$5 * 16 - 1;
      int $$10 = $$5 >= $$2 ? $$3 : $$7.getY() - $$6;
      int $$11 = $$10 + $$5 * 16 - 1;
      int $$12 = $$7.getZ() - $$6;
      int $$13 = $$12 + $$5 * 16 - 1;
      this.root = new Octree.Branch(new BoundingBox($$8, $$10, $$12, $$9, $$11, $$13));
   }

   public boolean add(SectionRenderDispatcher.RenderSection $$0) {
      return this.root.add($$0);
   }

   public void visitNodes(Octree.OctreeVisitor $$0, Frustum $$1, int $$2) {
      this.root.visitNodes($$0, false, $$1, 0, $$2, true);
   }

   boolean isClose(double $$0, double $$1, double $$2, double $$3, double $$4, double $$5, int $$6) {
      int $$7 = this.cameraSectionCenter.getX();
      int $$8 = this.cameraSectionCenter.getY();
      int $$9 = this.cameraSectionCenter.getZ();
      return (double)$$7 > $$0 - (double)$$6
         && (double)$$7 < $$3 + (double)$$6
         && (double)$$8 > $$1 - (double)$$6
         && (double)$$8 < $$4 + (double)$$6
         && (double)$$9 > $$2 - (double)$$6
         && (double)$$9 < $$5 + (double)$$6;
   }

   static enum AxisSorting {
      XYZ(4, 2, 1),
      XZY(4, 1, 2),
      YXZ(2, 4, 1),
      YZX(1, 4, 2),
      ZXY(2, 1, 4),
      ZYX(1, 2, 4);

      final int xShift;
      final int yShift;
      final int zShift;

      private AxisSorting(final int param3, final int param4, final int param5) {
         this.xShift = $$0;
         this.yShift = $$1;
         this.zShift = $$2;
      }

      public static Octree.AxisSorting getAxisSorting(int $$0, int $$1, int $$2) {
         if ($$0 > $$1 && $$0 > $$2) {
            return $$1 > $$2 ? XYZ : XZY;
         } else if ($$1 > $$0 && $$1 > $$2) {
            return $$0 > $$2 ? YXZ : YZX;
         } else {
            return $$0 > $$1 ? ZXY : ZYX;
         }
      }
   }

   class Branch implements Octree.Node {
      private final Octree.Node[] nodes = new Octree.Node[8];
      private final BoundingBox boundingBox;
      private final int bbCenterX;
      private final int bbCenterY;
      private final int bbCenterZ;
      private final Octree.AxisSorting sorting;
      private final boolean cameraXDiffNegative;
      private final boolean cameraYDiffNegative;
      private final boolean cameraZDiffNegative;

      public Branch(final BoundingBox param2) {
         this.boundingBox = $$0;
         this.bbCenterX = this.boundingBox.minX() + this.boundingBox.getXSpan() / 2;
         this.bbCenterY = this.boundingBox.minY() + this.boundingBox.getYSpan() / 2;
         this.bbCenterZ = this.boundingBox.minZ() + this.boundingBox.getZSpan() / 2;
         int $$1 = Octree.this.cameraSectionCenter.getX() - this.bbCenterX;
         int $$2 = Octree.this.cameraSectionCenter.getY() - this.bbCenterY;
         int $$3 = Octree.this.cameraSectionCenter.getZ() - this.bbCenterZ;
         this.sorting = Octree.AxisSorting.getAxisSorting(Math.abs($$1), Math.abs($$2), Math.abs($$3));
         this.cameraXDiffNegative = $$1 < 0;
         this.cameraYDiffNegative = $$2 < 0;
         this.cameraZDiffNegative = $$3 < 0;
      }

      public boolean add(SectionRenderDispatcher.RenderSection $$0) {
         long $$1 = $$0.getSectionNode();
         boolean $$2 = SectionPos.sectionToBlockCoord(SectionPos.x($$1)) - this.bbCenterX < 0;
         boolean $$3 = SectionPos.sectionToBlockCoord(SectionPos.y($$1)) - this.bbCenterY < 0;
         boolean $$4 = SectionPos.sectionToBlockCoord(SectionPos.z($$1)) - this.bbCenterZ < 0;
         boolean $$5 = $$2 != this.cameraXDiffNegative;
         boolean $$6 = $$3 != this.cameraYDiffNegative;
         boolean $$7 = $$4 != this.cameraZDiffNegative;
         int $$8 = getNodeIndex(this.sorting, $$5, $$6, $$7);
         if (this.areChildrenLeaves()) {
            boolean $$9 = this.nodes[$$8] != null;
            this.nodes[$$8] = Octree.this.new Leaf($$0);
            return !$$9;
         } else if (this.nodes[$$8] != null) {
            Octree.Branch $$10 = (Octree.Branch)this.nodes[$$8];
            return $$10.add($$0);
         } else {
            BoundingBox $$11 = this.createChildBoundingBox($$2, $$3, $$4);
            Octree.Branch $$12 = Octree.this.new Branch($$11);
            this.nodes[$$8] = $$12;
            return $$12.add($$0);
         }
      }

      private static int getNodeIndex(Octree.AxisSorting $$0, boolean $$1, boolean $$2, boolean $$3) {
         int $$4 = 0;
         if ($$1) {
            $$4 += $$0.xShift;
         }

         if ($$2) {
            $$4 += $$0.yShift;
         }

         if ($$3) {
            $$4 += $$0.zShift;
         }

         return $$4;
      }

      private boolean areChildrenLeaves() {
         return this.boundingBox.getXSpan() == 32;
      }

      private BoundingBox createChildBoundingBox(boolean $$0, boolean $$1, boolean $$2) {
         int $$3;
         int $$4;
         if ($$0) {
            $$3 = this.boundingBox.minX();
            $$4 = this.bbCenterX - 1;
         } else {
            $$3 = this.bbCenterX;
            $$4 = this.boundingBox.maxX();
         }

         int $$7;
         int $$8;
         if ($$1) {
            $$7 = this.boundingBox.minY();
            $$8 = this.bbCenterY - 1;
         } else {
            $$7 = this.bbCenterY;
            $$8 = this.boundingBox.maxY();
         }

         int $$11;
         int $$12;
         if ($$2) {
            $$11 = this.boundingBox.minZ();
            $$12 = this.bbCenterZ - 1;
         } else {
            $$11 = this.bbCenterZ;
            $$12 = this.boundingBox.maxZ();
         }

         return new BoundingBox($$3, $$7, $$11, $$4, $$8, $$12);
      }

      @Override
      public void visitNodes(Octree.OctreeVisitor $$0, boolean $$1, Frustum $$2, int $$3, int $$4, boolean $$5) {
         boolean $$6 = $$1;
         if (!$$1) {
            int $$7 = $$2.cubeInFrustum(this.boundingBox);
            $$1 = $$7 == -2;
            $$6 = $$7 == -2 || $$7 == -1;
         }

         if ($$6) {
            $$5 = $$5
               && Octree.this.isClose(
                  (double)this.boundingBox.minX(),
                  (double)this.boundingBox.minY(),
                  (double)this.boundingBox.minZ(),
                  (double)this.boundingBox.maxX(),
                  (double)this.boundingBox.maxY(),
                  (double)this.boundingBox.maxZ(),
                  $$4
               );
            $$0.visit(this, $$1, $$3, $$5);

            for(Octree.Node $$8 : this.nodes) {
               if ($$8 != null) {
                  $$8.visitNodes($$0, $$1, $$2, $$3 + 1, $$4, $$5);
               }
            }
         }
      }

      @Nullable
      @Override
      public SectionRenderDispatcher.RenderSection getSection() {
         return null;
      }

      @Override
      public AABB getAABB() {
         return new AABB(
            (double)this.boundingBox.minX(),
            (double)this.boundingBox.minY(),
            (double)this.boundingBox.minZ(),
            (double)(this.boundingBox.maxX() + 1),
            (double)(this.boundingBox.maxY() + 1),
            (double)(this.boundingBox.maxZ() + 1)
         );
      }
   }

   final class Leaf implements Octree.Node {
      private final SectionRenderDispatcher.RenderSection section;

      Leaf(final SectionRenderDispatcher.RenderSection param2) {
         this.section = $$0;
      }

      @Override
      public void visitNodes(Octree.OctreeVisitor $$0, boolean $$1, Frustum $$2, int $$3, int $$4, boolean $$5) {
         AABB $$6 = this.section.getBoundingBox();
         if ($$1 || $$2.isVisible(this.getSection().getBoundingBox())) {
            $$5 = $$5 && Octree.this.isClose($$6.minX, $$6.minY, $$6.minZ, $$6.maxX, $$6.maxY, $$6.maxZ, $$4);
            $$0.visit(this, $$1, $$3, $$5);
         }
      }

      @Override
      public SectionRenderDispatcher.RenderSection getSection() {
         return this.section;
      }

      @Override
      public AABB getAABB() {
         return this.section.getBoundingBox();
      }
   }

   public interface Node {
      void visitNodes(Octree.OctreeVisitor var1, boolean var2, Frustum var3, int var4, int var5, boolean var6);

      @Nullable
      SectionRenderDispatcher.RenderSection getSection();

      AABB getAABB();
   }

   @FunctionalInterface
   public interface OctreeVisitor {
      void visit(Octree.Node var1, boolean var2, int var3, boolean var4);
   }
}
