package net.minecraft.client.particle;

import com.google.common.collect.EvictingQueue;
import java.util.Iterator;
import java.util.Queue;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.ParticleGroupRenderState;
import net.minecraft.core.particles.ParticleLimit;

public abstract class ParticleGroup<P extends Particle> {
   private static final int MAX_PARTICLES = 16384;
   protected final ParticleEngine engine;
   protected final Queue<P> particles = EvictingQueue.create(16384);

   public ParticleGroup(ParticleEngine $$0) {
      this.engine = $$0;
   }

   public boolean isEmpty() {
      return this.particles.isEmpty();
   }

   public void tickParticles() {
      if (!this.particles.isEmpty()) {
         Iterator<P> $$0 = this.particles.iterator();

         while($$0.hasNext()) {
            P $$1 = (P)$$0.next();
            this.tickParticle($$1);
            if (!$$1.isAlive()) {
               $$1.getParticleLimit().ifPresent($$0x -> this.engine.updateCount($$0x, -1));
               $$0.remove();
            }
         }
      }
   }

   private void tickParticle(Particle $$0) {
      try {
         $$0.tick();
      } catch (Throwable var5) {
         CrashReport $$2 = CrashReport.forThrowable(var5, "Ticking Particle");
         CrashReportCategory $$3 = $$2.addCategory("Particle being ticked");
         $$3.setDetail("Particle", $$0::toString);
         $$3.setDetail("Particle Type", $$0.getGroup()::toString);
         throw new ReportedException($$2);
      }
   }

   public void add(Particle $$0) {
      this.particles.add($$0);
   }

   public int size() {
      return this.particles.size();
   }

   public abstract ParticleGroupRenderState extractRenderState(Frustum var1, Camera var2, float var3);

   public Queue<P> getAll() {
      return this.particles;
   }
}
