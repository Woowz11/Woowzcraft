package net.minecraft.client.animation;

import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.model.geom.ModelPart;

public record AnimationDefinition(float lengthInSeconds, boolean looping, Map<String, List<AnimationChannel>> boneAnimations) {
   public KeyframeAnimation bake(ModelPart $$0) {
      return KeyframeAnimation.bake($$0, this);
   }

   public static class Builder {
      private final float length;
      private final Map<String, List<AnimationChannel>> animationByBone = Maps.newHashMap();
      private boolean looping;

      public static AnimationDefinition.Builder withLength(float $$0) {
         return new AnimationDefinition.Builder($$0);
      }

      private Builder(float $$0) {
         this.length = $$0;
      }

      public AnimationDefinition.Builder looping() {
         this.looping = true;
         return this;
      }

      public AnimationDefinition.Builder addAnimation(String $$0, AnimationChannel $$1) {
         ((List)this.animationByBone.computeIfAbsent($$0, $$0x -> new ArrayList())).add($$1);
         return this;
      }

      public AnimationDefinition build() {
         return new AnimationDefinition(this.length, this.looping, this.animationByBone);
      }
   }
}
