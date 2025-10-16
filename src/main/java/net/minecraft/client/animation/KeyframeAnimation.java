package net.minecraft.client.animation;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.AnimationState;
import org.joml.Vector3f;

public class KeyframeAnimation {
   private final AnimationDefinition definition;
   private final List<KeyframeAnimation.Entry> entries;

   private KeyframeAnimation(AnimationDefinition $$0, List<KeyframeAnimation.Entry> $$1) {
      this.definition = $$0;
      this.entries = $$1;
   }

   static KeyframeAnimation bake(ModelPart $$0, AnimationDefinition $$1) {
      List<KeyframeAnimation.Entry> $$2 = new ArrayList();
      Function<String, ModelPart> $$3 = $$0.createPartLookup();

      for(java.util.Map.Entry<String, List<AnimationChannel>> $$4 : $$1.boneAnimations().entrySet()) {
         String $$5 = (String)$$4.getKey();
         List<AnimationChannel> $$6 = (List)$$4.getValue();
         ModelPart $$7 = (ModelPart)$$3.apply($$5);
         if ($$7 == null) {
            throw new IllegalArgumentException("Cannot animate " + $$5 + ", which does not exist in model");
         }

         for(AnimationChannel $$8 : $$6) {
            $$2.add(new KeyframeAnimation.Entry($$7, $$8.target(), $$8.keyframes()));
         }
      }

      return new KeyframeAnimation($$1, List.copyOf($$2));
   }

   public void applyStatic() {
      this.apply(0L, 1.0F);
   }

   public void applyWalk(float $$0, float $$1, float $$2, float $$3) {
      long $$4 = (long)($$0 * 50.0F * $$2);
      float $$5 = Math.min($$1 * $$3, 1.0F);
      this.apply($$4, $$5);
   }

   public void apply(AnimationState $$0, float $$1) {
      this.apply($$0, $$1, 1.0F);
   }

   public void apply(AnimationState $$0, float $$1, float $$2) {
      $$0.ifStarted($$2x -> this.apply((long)((float)$$2x.getTimeInMillis($$1) * $$2), 1.0F));
   }

   public void apply(long $$0, float $$1) {
      float $$2 = this.getElapsedSeconds($$0);
      Vector3f $$3 = new Vector3f();

      for(KeyframeAnimation.Entry $$4 : this.entries) {
         $$4.apply($$2, $$1, $$3);
      }
   }

   private float getElapsedSeconds(long $$0) {
      float $$1 = (float)$$0 / 1000.0F;
      return this.definition.looping() ? $$1 % this.definition.lengthInSeconds() : $$1;
   }

   static record Entry(ModelPart part, AnimationChannel.Target target, Keyframe[] keyframes) {
      public void apply(float $$0, float $$1, Vector3f $$2) {
         int $$3 = Math.max(0, Mth.binarySearch(0, this.keyframes.length, $$1x -> $$0 <= this.keyframes[$$1x].timestamp()) - 1);
         int $$4 = Math.min(this.keyframes.length - 1, $$3 + 1);
         Keyframe $$5 = this.keyframes[$$3];
         Keyframe $$6 = this.keyframes[$$4];
         float $$7 = $$0 - $$5.timestamp();
         float $$8;
         if ($$4 != $$3) {
            $$8 = Mth.clamp($$7 / ($$6.timestamp() - $$5.timestamp()), 0.0F, 1.0F);
         } else {
            $$8 = 0.0F;
         }

         $$6.interpolation().apply($$2, $$8, this.keyframes, $$3, $$4, $$1);
         this.target.apply(this.part, $$2);
      }
   }
}
