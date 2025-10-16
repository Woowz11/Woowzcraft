package net.minecraft.client.resources.model;

import com.mojang.math.OctahedralGroup;
import com.mojang.math.Quadrant;
import com.mojang.math.Transformation;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.Util;
import net.minecraft.core.BlockMath;
import net.minecraft.core.Direction;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

public enum BlockModelRotation implements ModelState {
   X0_Y0(Quadrant.R0, Quadrant.R0),
   X0_Y90(Quadrant.R0, Quadrant.R90),
   X0_Y180(Quadrant.R0, Quadrant.R180),
   X0_Y270(Quadrant.R0, Quadrant.R270),
   X90_Y0(Quadrant.R90, Quadrant.R0),
   X90_Y90(Quadrant.R90, Quadrant.R90),
   X90_Y180(Quadrant.R90, Quadrant.R180),
   X90_Y270(Quadrant.R90, Quadrant.R270),
   X180_Y0(Quadrant.R180, Quadrant.R0),
   X180_Y90(Quadrant.R180, Quadrant.R90),
   X180_Y180(Quadrant.R180, Quadrant.R180),
   X180_Y270(Quadrant.R180, Quadrant.R270),
   X270_Y0(Quadrant.R270, Quadrant.R0),
   X270_Y90(Quadrant.R270, Quadrant.R90),
   X270_Y180(Quadrant.R270, Quadrant.R180),
   X270_Y270(Quadrant.R270, Quadrant.R270);

   private static final BlockModelRotation[][] XY_TABLE = Util.make(new BlockModelRotation[Quadrant.values().length][Quadrant.values().length], $$0 -> {
      for(BlockModelRotation $$1 : values()) {
         $$0[$$1.xRotation.ordinal()][$$1.yRotation.ordinal()] = $$1;
      }
   });
   private final Quadrant xRotation;
   private final Quadrant yRotation;
   final Transformation transformation;
   private final OctahedralGroup actualRotation;
   final Map<Direction, Matrix4fc> faceMapping = new EnumMap(Direction.class);
   final Map<Direction, Matrix4fc> inverseFaceMapping = new EnumMap(Direction.class);
   private final BlockModelRotation.WithUvLock withUvLock = new BlockModelRotation.WithUvLock(this);

   private BlockModelRotation(final Quadrant param3, final Quadrant param4) {
      this.xRotation = $$0;
      this.yRotation = $$1;
      this.actualRotation = OctahedralGroup.fromXYAngles($$0, $$1);
      if (this.actualRotation != OctahedralGroup.IDENTITY) {
         this.transformation = new Transformation(new Matrix4f(this.actualRotation.transformation()));
      } else {
         this.transformation = Transformation.identity();
      }

      for(Direction $$2 : Direction.values()) {
         Matrix4fc $$3 = BlockMath.getFaceTransformation(this.transformation, $$2).getMatrix();
         this.faceMapping.put($$2, $$3);
         this.inverseFaceMapping.put($$2, $$3.invertAffine(new Matrix4f()));
      }
   }

   @Override
   public Transformation transformation() {
      return this.transformation;
   }

   public static BlockModelRotation by(Quadrant $$0, Quadrant $$1) {
      return XY_TABLE[$$0.ordinal()][$$1.ordinal()];
   }

   public OctahedralGroup actualRotation() {
      return this.actualRotation;
   }

   public ModelState withUvLock() {
      return this.withUvLock;
   }

   static record WithUvLock(BlockModelRotation parent) implements ModelState {
      @Override
      public Transformation transformation() {
         return this.parent.transformation;
      }

      @Override
      public Matrix4fc faceTransformation(Direction $$0) {
         return (Matrix4fc)this.parent.faceMapping.getOrDefault($$0, NO_TRANSFORM);
      }

      @Override
      public Matrix4fc inverseFaceTransformation(Direction $$0) {
         return (Matrix4fc)this.parent.inverseFaceMapping.getOrDefault($$0, NO_TRANSFORM);
      }
   }
}
