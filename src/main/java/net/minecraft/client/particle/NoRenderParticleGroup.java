package net.minecraft.client.particle;

import net.minecraft.client.Camera;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.state.ParticleGroupRenderState;

public class NoRenderParticleGroup extends ParticleGroup<NoRenderParticle> {
   private static final ParticleGroupRenderState EMPTY_RENDER_STATE = ($$0, $$1) -> {
   };

   public NoRenderParticleGroup(ParticleEngine $$0) {
      super($$0);
   }

   @Override
   public ParticleGroupRenderState extractRenderState(Frustum $$0, Camera $$1, float $$2) {
      return EMPTY_RENDER_STATE;
   }
}
