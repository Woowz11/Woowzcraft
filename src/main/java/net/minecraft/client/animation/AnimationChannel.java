package net.minecraft.client.animation;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public record AnimationChannel(AnimationChannel.Target target, Keyframe... keyframes) {
   public interface Interpolation {
      Vector3f apply(Vector3f var1, float var2, Keyframe[] var3, int var4, int var5, float var6);
   }

   public static class Interpolations {
      public static final AnimationChannel.Interpolation LINEAR = ($$0, $$1, $$2, $$3, $$4, $$5) -> {
         Vector3fc $$6 = $$2[$$3].postTarget();
         Vector3fc $$7 = $$2[$$4].preTarget();
         return $$6.lerp($$7, $$1, $$0).mul($$5);
      };
      public static final AnimationChannel.Interpolation CATMULLROM = ($$0, $$1, $$2, $$3, $$4, $$5) -> {
         Vector3fc $$6 = $$2[Math.max(0, $$3 - 1)].postTarget();
         Vector3fc $$7 = $$2[$$3].postTarget();
         Vector3fc $$8 = $$2[$$4].postTarget();
         Vector3fc $$9 = $$2[Math.min($$2.length - 1, $$4 + 1)].postTarget();
         $$0.set(
            Mth.catmullrom($$1, $$6.x(), $$7.x(), $$8.x(), $$9.x()) * $$5,
            Mth.catmullrom($$1, $$6.y(), $$7.y(), $$8.y(), $$9.y()) * $$5,
            Mth.catmullrom($$1, $$6.z(), $$7.z(), $$8.z(), $$9.z()) * $$5
         );
         return $$0;
      };
   }

   public interface Target {
      void apply(ModelPart var1, Vector3f var2);
   }

   public static class Targets {
      public static final AnimationChannel.Target POSITION = ModelPart::offsetPos;
      public static final AnimationChannel.Target ROTATION = ModelPart::offsetRotation;
      public static final AnimationChannel.Target SCALE = ModelPart::offsetScale;
   }
}
