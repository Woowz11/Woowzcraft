package net.minecraft.client.renderer.entity.state;

import javax.annotation.Nullable;

public record ServerHitboxesRenderState(
   boolean missing,
   double serverEntityX,
   double serverEntityY,
   double serverEntityZ,
   double deltaMovementX,
   double deltaMovementY,
   double deltaMovementZ,
   float eyeHeight,
   @Nullable HitboxesRenderState hitboxes
) {
   public ServerHitboxesRenderState(boolean $$0) {
      this($$0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0F, null);
   }
}
