package net.minecraft.client.particle;

import java.util.Optional;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.state.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.VibrationParticleOption;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

public class VibrationSignalParticle extends SingleQuadParticle {
   private final PositionSource target;
   private float rot;
   private float rotO;
   private float pitch;
   private float pitchO;

   VibrationSignalParticle(ClientLevel $$0, double $$1, double $$2, double $$3, PositionSource $$4, int $$5, TextureAtlasSprite $$6) {
      super($$0, $$1, $$2, $$3, 0.0, 0.0, 0.0, $$6);
      this.quadSize = 0.3F;
      this.target = $$4;
      this.lifetime = $$5;
      Optional<Vec3> $$7 = $$4.getPosition($$0);
      if ($$7.isPresent()) {
         Vec3 $$8 = (Vec3)$$7.get();
         double $$9 = $$1 - $$8.x();
         double $$10 = $$2 - $$8.y();
         double $$11 = $$3 - $$8.z();
         this.rotO = this.rot = (float)Mth.atan2($$9, $$11);
         this.pitchO = this.pitch = (float)Mth.atan2($$10, Math.sqrt($$9 * $$9 + $$11 * $$11));
      }
   }

   @Override
   public void extract(QuadParticleRenderState $$0, Camera $$1, float $$2) {
      float $$3 = Mth.sin(((float)this.age + $$2 - (float) (Math.PI * 2)) * 0.05F) * 2.0F;
      float $$4 = Mth.lerp($$2, this.rotO, this.rot);
      float $$5 = Mth.lerp($$2, this.pitchO, this.pitch) + (float) (Math.PI / 2);
      Quaternionf $$6 = new Quaternionf();
      $$6.rotationY($$4).rotateX(-$$5).rotateY($$3);
      this.extractRotatedQuad($$0, $$1, $$6, $$2);
      $$6.rotationY((float) -Math.PI + $$4).rotateX($$5).rotateY($$3);
      this.extractRotatedQuad($$0, $$1, $$6, $$2);
   }

   @Override
   public int getLightColor(float $$0) {
      return 240;
   }

   @Override
   public SingleQuadParticle.Layer getLayer() {
      return SingleQuadParticle.Layer.TRANSLUCENT;
   }

   @Override
   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (this.age++ >= this.lifetime) {
         this.remove();
      } else {
         Optional<Vec3> $$0 = this.target.getPosition(this.level);
         if ($$0.isEmpty()) {
            this.remove();
         } else {
            int $$1 = this.lifetime - this.age;
            double $$2 = 1.0 / (double)$$1;
            Vec3 $$3 = (Vec3)$$0.get();
            this.x = Mth.lerp($$2, this.x, $$3.x());
            this.y = Mth.lerp($$2, this.y, $$3.y());
            this.z = Mth.lerp($$2, this.z, $$3.z());
            double $$4 = this.x - $$3.x();
            double $$5 = this.y - $$3.y();
            double $$6 = this.z - $$3.z();
            this.rotO = this.rot;
            this.rot = (float)Mth.atan2($$4, $$6);
            this.pitchO = this.pitch;
            this.pitch = (float)Mth.atan2($$5, Math.sqrt($$4 * $$4 + $$6 * $$6));
         }
      }
   }

   public static class Provider implements ParticleProvider<VibrationParticleOption> {
      private final SpriteSet sprite;

      public Provider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         VibrationParticleOption $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         VibrationSignalParticle $$9 = new VibrationSignalParticle($$1, $$2, $$3, $$4, $$0.getDestination(), $$0.getArrivalInTicks(), this.sprite.get($$8));
         $$9.setAlpha(1.0F);
         return $$9;
      }
   }
}
