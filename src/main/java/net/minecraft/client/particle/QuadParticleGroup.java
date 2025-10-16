package net.minecraft.client.particle;

import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.ParticleGroupRenderState;
import net.minecraft.client.renderer.state.QuadParticleRenderState;

public class QuadParticleGroup extends ParticleGroup<SingleQuadParticle> {
   private final ParticleRenderType particleType;
   final QuadParticleRenderState particleTypeRenderState = new QuadParticleRenderState();

   public QuadParticleGroup(ParticleEngine $$0, ParticleRenderType $$1) {
      super($$0);
      this.particleType = $$1;
   }

   @Override
   public ParticleGroupRenderState extractRenderState(Frustum $$0, Camera $$1, float $$2) {
      for(SingleQuadParticle $$3 : this.particles) {
         if ($$0.pointInFrustum($$3.x, $$3.y, $$3.z)) {
            try {
               $$3.extract(this.particleTypeRenderState, $$1, $$2);
            } catch (Throwable var9) {
               CrashReport $$5 = CrashReport.forThrowable(var9, "Rendering Particle");
               CrashReportCategory $$6 = $$5.addCategory("Particle being rendered");
               $$6.setDetail("Particle", $$3::toString);
               $$6.setDetail("Particle Type", this.particleType::toString);
               throw new ReportedException($$5);
            }
         }
      }

      return this.particleTypeRenderState;
   }
}
