package net.minecraft.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.GuardianParticleModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ElderGuardianRenderer;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

public class ElderGuardianParticle extends Particle {
   protected final GuardianParticleModel model;
   protected final RenderType renderType = RenderType.entityTranslucent(ElderGuardianRenderer.GUARDIAN_ELDER_LOCATION);

   ElderGuardianParticle(ClientLevel $$0, double $$1, double $$2, double $$3) {
      super($$0, $$1, $$2, $$3);
      this.model = new GuardianParticleModel(Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.ELDER_GUARDIAN));
      this.gravity = 0.0F;
      this.lifetime = 30;
   }

   @Override
   public ParticleRenderType getGroup() {
      return ParticleRenderType.ELDER_GUARDIANS;
   }

   public static class Provider implements ParticleProvider<SimpleParticleType> {
      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         return new ElderGuardianParticle($$1, $$2, $$3, $$4);
      }
   }
}
