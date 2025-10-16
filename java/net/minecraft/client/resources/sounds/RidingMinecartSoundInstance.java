package net.minecraft.client.resources.sounds;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.NewMinecartBehavior;

public class RidingMinecartSoundInstance extends AbstractTickableSoundInstance {
   private static final float VOLUME_MIN = 0.0F;
   private static final float VOLUME_MAX = 0.75F;
   private final Player player;
   private final AbstractMinecart minecart;
   private final boolean underwaterSound;

   public RidingMinecartSoundInstance(Player $$0, AbstractMinecart $$1, boolean $$2) {
      super($$2 ? SoundEvents.MINECART_INSIDE_UNDERWATER : SoundEvents.MINECART_INSIDE, SoundSource.NEUTRAL, SoundInstance.createUnseededRandom());
      this.player = $$0;
      this.minecart = $$1;
      this.underwaterSound = $$2;
      this.attenuation = SoundInstance.Attenuation.NONE;
      this.looping = true;
      this.delay = 0;
      this.volume = 0.0F;
   }

   @Override
   public boolean canPlaySound() {
      return !this.minecart.isSilent();
   }

   @Override
   public boolean canStartSilent() {
      return true;
   }

   @Override
   public void tick() {
      if (this.minecart.isRemoved() || !this.player.isPassenger() || this.player.getVehicle() != this.minecart) {
         this.stop();
      } else if (this.underwaterSound != this.player.isUnderWater()) {
         this.volume = 0.0F;
      } else {
         float $$0 = (float)this.minecart.getDeltaMovement().horizontalDistance();
         boolean $$1 = !this.minecart.isOnRails() && this.minecart.getBehavior() instanceof NewMinecartBehavior;
         if ($$0 >= 0.01F && !$$1) {
            this.volume = Mth.clampedLerp(0.0F, 0.75F, $$0);
         } else {
            this.volume = 0.0F;
         }
      }
   }
}
