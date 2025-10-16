package net.minecraft.client.sounds;

import javax.annotation.Nullable;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.SoundEvent;

public record MusicInfo(@Nullable Music music, float volume) {
   public MusicInfo(Music $$0) {
      this($$0, 1.0F);
   }

   public boolean canReplace(SoundInstance $$0) {
      if (this.music == null) {
         return false;
      } else {
         return this.music.replaceCurrentMusic() && !((SoundEvent)this.music.event().value()).location().equals($$0.getLocation());
      }
   }
}
