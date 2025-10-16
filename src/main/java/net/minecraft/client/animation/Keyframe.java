package net.minecraft.client.animation;

import org.joml.Vector3fc;

public record Keyframe(float timestamp, Vector3fc preTarget, Vector3fc postTarget, AnimationChannel.Interpolation interpolation) {
   public Keyframe(float $$0, Vector3fc $$1, AnimationChannel.Interpolation $$2) {
      this($$0, $$1, $$1, $$2);
   }
}
