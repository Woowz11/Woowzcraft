package net.minecraft.client.resources.sounds;

import net.minecraft.client.Camera;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

public class DirectionalSoundInstance extends AbstractTickableSoundInstance {
   private final Camera camera;
   private final float xAngle;
   private final float yAngle;

   public DirectionalSoundInstance(SoundEvent $$0, SoundSource $$1, RandomSource $$2, Camera $$3, float $$4, float $$5) {
      super($$0, $$1, $$2);
      this.camera = $$3;
      this.xAngle = $$4;
      this.yAngle = $$5;
      this.setPosition();
   }

   private void setPosition() {
      Vec3 $$0 = Vec3.directionFromRotation(this.xAngle, this.yAngle).scale(10.0);
      this.x = this.camera.getPosition().x + $$0.x;
      this.y = this.camera.getPosition().y + $$0.y;
      this.z = this.camera.getPosition().z + $$0.z;
      this.attenuation = SoundInstance.Attenuation.NONE;
   }

   @Override
   public void tick() {
      this.setPosition();
   }
}
