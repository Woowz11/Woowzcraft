package net.minecraft.client.model.geom;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class ModelPart {
   public static final float DEFAULT_SCALE = 1.0F;
   public float x;
   public float y;
   public float z;
   public float xRot;
   public float yRot;
   public float zRot;
   public float xScale = 1.0F;
   public float yScale = 1.0F;
   public float zScale = 1.0F;
   public boolean visible = true;
   public boolean skipDraw;
   private final List<ModelPart.Cube> cubes;
   private final Map<String, ModelPart> children;
   private PartPose initialPose = PartPose.ZERO;

   public ModelPart(List<ModelPart.Cube> $$0, Map<String, ModelPart> $$1) {
      this.cubes = $$0;
      this.children = $$1;
   }

   public PartPose storePose() {
      return PartPose.offsetAndRotation(this.x, this.y, this.z, this.xRot, this.yRot, this.zRot);
   }

   public PartPose getInitialPose() {
      return this.initialPose;
   }

   public void setInitialPose(PartPose $$0) {
      this.initialPose = $$0;
   }

   public void resetPose() {
      this.loadPose(this.initialPose);
   }

   public void loadPose(PartPose $$0) {
      this.x = $$0.x();
      this.y = $$0.y();
      this.z = $$0.z();
      this.xRot = $$0.xRot();
      this.yRot = $$0.yRot();
      this.zRot = $$0.zRot();
      this.xScale = $$0.xScale();
      this.yScale = $$0.yScale();
      this.zScale = $$0.zScale();
   }

   public boolean hasChild(String $$0) {
      return this.children.containsKey($$0);
   }

   public ModelPart getChild(String $$0) {
      ModelPart $$1 = (ModelPart)this.children.get($$0);
      if ($$1 == null) {
         throw new NoSuchElementException("Can't find part " + $$0);
      } else {
         return $$1;
      }
   }

   public void setPos(float $$0, float $$1, float $$2) {
      this.x = $$0;
      this.y = $$1;
      this.z = $$2;
   }

   public void setRotation(float $$0, float $$1, float $$2) {
      this.xRot = $$0;
      this.yRot = $$1;
      this.zRot = $$2;
   }

   public void render(PoseStack $$0, VertexConsumer $$1, int $$2, int $$3) {
      this.render($$0, $$1, $$2, $$3, -1);
   }

   public void render(PoseStack $$0, VertexConsumer $$1, int $$2, int $$3, int $$4) {
      if (this.visible) {
         if (!this.cubes.isEmpty() || !this.children.isEmpty()) {
            $$0.pushPose();
            this.translateAndRotate($$0);
            if (!this.skipDraw) {
               this.compile($$0.last(), $$1, $$2, $$3, $$4);
            }

            for(ModelPart $$5 : this.children.values()) {
               $$5.render($$0, $$1, $$2, $$3, $$4);
            }

            $$0.popPose();
         }
      }
   }

   public void rotateBy(Quaternionf $$0) {
      Matrix3f $$1 = new Matrix3f().rotationZYX(this.zRot, this.yRot, this.xRot);
      Matrix3f $$2 = $$1.rotate($$0);
      Vector3f $$3 = $$2.getEulerAnglesZYX(new Vector3f());
      this.setRotation($$3.x, $$3.y, $$3.z);
   }

   public void getExtentsForGui(PoseStack $$0, Set<Vector3f> $$1) {
      this.visit($$0, ($$1x, $$2, $$3, $$4) -> {
         for(ModelPart.Polygon $$5 : $$4.polygons) {
            for(ModelPart.Vertex $$6 : $$5.vertices()) {
               float $$7 = $$6.worldX();
               float $$8 = $$6.worldY();
               float $$9 = $$6.worldZ();
               Vector3f $$10 = $$1x.pose().transformPosition($$7, $$8, $$9, new Vector3f());
               $$1.add($$10);
            }
         }
      });
   }

   public void visit(PoseStack $$0, ModelPart.Visitor $$1) {
      this.visit($$0, $$1, "");
   }

   private void visit(PoseStack $$0, ModelPart.Visitor $$1, String $$2) {
      if (!this.cubes.isEmpty() || !this.children.isEmpty()) {
         $$0.pushPose();
         this.translateAndRotate($$0);
         PoseStack.Pose $$3 = $$0.last();

         for(int $$4 = 0; $$4 < this.cubes.size(); ++$$4) {
            $$1.visit($$3, $$2, $$4, (ModelPart.Cube)this.cubes.get($$4));
         }

         String $$5 = $$2 + "/";
         this.children.forEach(($$3x, $$4) -> $$4.visit($$0, $$1, $$5 + $$3x));
         $$0.popPose();
      }
   }

   public void translateAndRotate(PoseStack $$0) {
      $$0.translate(this.x / 16.0F, this.y / 16.0F, this.z / 16.0F);
      if (this.xRot != 0.0F || this.yRot != 0.0F || this.zRot != 0.0F) {
         $$0.mulPose(new Quaternionf().rotationZYX(this.zRot, this.yRot, this.xRot));
      }

      if (this.xScale != 1.0F || this.yScale != 1.0F || this.zScale != 1.0F) {
         $$0.scale(this.xScale, this.yScale, this.zScale);
      }
   }

   private void compile(PoseStack.Pose $$0, VertexConsumer $$1, int $$2, int $$3, int $$4) {
      for(ModelPart.Cube $$5 : this.cubes) {
         $$5.compile($$0, $$1, $$2, $$3, $$4);
      }
   }

   public ModelPart.Cube getRandomCube(RandomSource $$0) {
      return (ModelPart.Cube)this.cubes.get($$0.nextInt(this.cubes.size()));
   }

   public boolean isEmpty() {
      return this.cubes.isEmpty();
   }

   public void offsetPos(Vector3f $$0) {
      this.x += $$0.x();
      this.y += $$0.y();
      this.z += $$0.z();
   }

   public void offsetRotation(Vector3f $$0) {
      this.xRot += $$0.x();
      this.yRot += $$0.y();
      this.zRot += $$0.z();
   }

   public void offsetScale(Vector3f $$0) {
      this.xScale += $$0.x();
      this.yScale += $$0.y();
      this.zScale += $$0.z();
   }

   public List<ModelPart> getAllParts() {
      List<ModelPart> $$0 = new ArrayList();
      $$0.add(this);
      this.addAllChildren(($$1, $$2) -> $$0.add($$2));
      return List.copyOf($$0);
   }

   public Function<String, ModelPart> createPartLookup() {
      Map<String, ModelPart> $$0 = new HashMap();
      $$0.put("root", this);
      this.addAllChildren($$0::putIfAbsent);
      return $$0::get;
   }

   private void addAllChildren(BiConsumer<String, ModelPart> $$0) {
      for(Entry<String, ModelPart> $$1 : this.children.entrySet()) {
         $$0.accept((String)$$1.getKey(), (ModelPart)$$1.getValue());
      }

      for(ModelPart $$2 : this.children.values()) {
         $$2.addAllChildren($$0);
      }
   }

   public static class Cube {
      public final ModelPart.Polygon[] polygons;
      public final float minX;
      public final float minY;
      public final float minZ;
      public final float maxX;
      public final float maxY;
      public final float maxZ;

      public Cube(
         int $$0,
         int $$1,
         float $$2,
         float $$3,
         float $$4,
         float $$5,
         float $$6,
         float $$7,
         float $$8,
         float $$9,
         float $$10,
         boolean $$11,
         float $$12,
         float $$13,
         Set<Direction> $$14
      ) {
         this.minX = $$2;
         this.minY = $$3;
         this.minZ = $$4;
         this.maxX = $$2 + $$5;
         this.maxY = $$3 + $$6;
         this.maxZ = $$4 + $$7;
         this.polygons = new ModelPart.Polygon[$$14.size()];
         float $$15 = $$2 + $$5;
         float $$16 = $$3 + $$6;
         float $$17 = $$4 + $$7;
         $$2 -= $$8;
         $$3 -= $$9;
         $$4 -= $$10;
         $$15 += $$8;
         $$16 += $$9;
         $$17 += $$10;
         if ($$11) {
            float $$18 = $$15;
            $$15 = $$2;
            $$2 = $$18;
         }

         ModelPart.Vertex $$19 = new ModelPart.Vertex($$2, $$3, $$4, 0.0F, 0.0F);
         ModelPart.Vertex $$20 = new ModelPart.Vertex($$15, $$3, $$4, 0.0F, 8.0F);
         ModelPart.Vertex $$21 = new ModelPart.Vertex($$15, $$16, $$4, 8.0F, 8.0F);
         ModelPart.Vertex $$22 = new ModelPart.Vertex($$2, $$16, $$4, 8.0F, 0.0F);
         ModelPart.Vertex $$23 = new ModelPart.Vertex($$2, $$3, $$17, 0.0F, 0.0F);
         ModelPart.Vertex $$24 = new ModelPart.Vertex($$15, $$3, $$17, 0.0F, 8.0F);
         ModelPart.Vertex $$25 = new ModelPart.Vertex($$15, $$16, $$17, 8.0F, 8.0F);
         ModelPart.Vertex $$26 = new ModelPart.Vertex($$2, $$16, $$17, 8.0F, 0.0F);
         float $$27 = (float)$$0;
         float $$28 = (float)$$0 + $$7;
         float $$29 = (float)$$0 + $$7 + $$5;
         float $$30 = (float)$$0 + $$7 + $$5 + $$5;
         float $$31 = (float)$$0 + $$7 + $$5 + $$7;
         float $$32 = (float)$$0 + $$7 + $$5 + $$7 + $$5;
         float $$33 = (float)$$1;
         float $$34 = (float)$$1 + $$7;
         float $$35 = (float)$$1 + $$7 + $$6;
         int $$36 = 0;
         if ($$14.contains(Direction.DOWN)) {
            this.polygons[$$36++] = new ModelPart.Polygon(
               new ModelPart.Vertex[]{$$24, $$23, $$19, $$20}, $$28, $$33, $$29, $$34, $$12, $$13, $$11, Direction.DOWN
            );
         }

         if ($$14.contains(Direction.UP)) {
            this.polygons[$$36++] = new ModelPart.Polygon(
               new ModelPart.Vertex[]{$$21, $$22, $$26, $$25}, $$29, $$34, $$30, $$33, $$12, $$13, $$11, Direction.UP
            );
         }

         if ($$14.contains(Direction.WEST)) {
            this.polygons[$$36++] = new ModelPart.Polygon(
               new ModelPart.Vertex[]{$$19, $$23, $$26, $$22}, $$27, $$34, $$28, $$35, $$12, $$13, $$11, Direction.WEST
            );
         }

         if ($$14.contains(Direction.NORTH)) {
            this.polygons[$$36++] = new ModelPart.Polygon(
               new ModelPart.Vertex[]{$$20, $$19, $$22, $$21}, $$28, $$34, $$29, $$35, $$12, $$13, $$11, Direction.NORTH
            );
         }

         if ($$14.contains(Direction.EAST)) {
            this.polygons[$$36++] = new ModelPart.Polygon(
               new ModelPart.Vertex[]{$$24, $$20, $$21, $$25}, $$29, $$34, $$31, $$35, $$12, $$13, $$11, Direction.EAST
            );
         }

         if ($$14.contains(Direction.SOUTH)) {
            this.polygons[$$36] = new ModelPart.Polygon(
               new ModelPart.Vertex[]{$$23, $$24, $$25, $$26}, $$31, $$34, $$32, $$35, $$12, $$13, $$11, Direction.SOUTH
            );
         }
      }

      public void compile(PoseStack.Pose $$0, VertexConsumer $$1, int $$2, int $$3, int $$4) {
         Matrix4f $$5 = $$0.pose();
         Vector3f $$6 = new Vector3f();

         for(ModelPart.Polygon $$7 : this.polygons) {
            Vector3f $$8 = $$0.transformNormal($$7.normal, $$6);
            float $$9 = $$8.x();
            float $$10 = $$8.y();
            float $$11 = $$8.z();

            for(ModelPart.Vertex $$12 : $$7.vertices) {
               float $$13 = $$12.worldX();
               float $$14 = $$12.worldY();
               float $$15 = $$12.worldZ();
               Vector3f $$16 = $$5.transformPosition($$13, $$14, $$15, $$6);
               $$1.addVertex($$16.x(), $$16.y(), $$16.z(), $$4, $$12.u, $$12.v, $$3, $$2, $$9, $$10, $$11);
            }
         }
      }
   }

   public static record Polygon(ModelPart.Vertex[] vertices, Vector3fc normal) {
      final ModelPart.Vertex[] vertices;
      final Vector3fc normal;

      public Polygon(ModelPart.Vertex[] $$0, float $$1, float $$2, float $$3, float $$4, float $$5, float $$6, boolean $$7, Direction $$8) {
         this($$0, ($$7 ? mirrorFacing($$8) : $$8).getUnitVec3f());
         float $$9 = 0.0F / $$5;
         float $$10 = 0.0F / $$6;
         $$0[0] = $$0[0].remap($$3 / $$5 - $$9, $$2 / $$6 + $$10);
         $$0[1] = $$0[1].remap($$1 / $$5 + $$9, $$2 / $$6 + $$10);
         $$0[2] = $$0[2].remap($$1 / $$5 + $$9, $$4 / $$6 - $$10);
         $$0[3] = $$0[3].remap($$3 / $$5 - $$9, $$4 / $$6 - $$10);
         if ($$7) {
            int $$11 = $$0.length;

            for(int $$12 = 0; $$12 < $$11 / 2; ++$$12) {
               ModelPart.Vertex $$13 = $$0[$$12];
               $$0[$$12] = $$0[$$11 - 1 - $$12];
               $$0[$$11 - 1 - $$12] = $$13;
            }
         }
      }

      private static Direction mirrorFacing(Direction $$0) {
         return $$0.getAxis() == Direction.Axis.X ? $$0.getOpposite() : $$0;
      }
   }

   public static record Vertex(float x, float y, float z, float u, float v) {
      final float u;
      final float v;
      public static final float SCALE_FACTOR = 16.0F;

      public ModelPart.Vertex remap(float $$0, float $$1) {
         return new ModelPart.Vertex(this.x, this.y, this.z, $$0, $$1);
      }

      public float worldX() {
         return this.x / 16.0F;
      }

      public float worldY() {
         return this.y / 16.0F;
      }

      public float worldZ() {
         return this.z / 16.0F;
      }
   }

   @FunctionalInterface
   public interface Visitor {
      void visit(PoseStack.Pose var1, String var2, int var3, ModelPart.Cube var4);
   }
}
