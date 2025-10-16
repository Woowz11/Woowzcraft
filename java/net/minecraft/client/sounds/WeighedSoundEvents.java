package net.minecraft.client.sounds;

import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;

public class WeighedSoundEvents implements Weighted<Sound> {
   private final List<Weighted<Sound>> list = Lists.<Weighted<Sound>>newArrayList();
   @Nullable
   private final Component subtitle;

   public WeighedSoundEvents(ResourceLocation $$0, @Nullable String $$1) {
      if (SharedConstants.DEBUG_SUBTITLES) {
         MutableComponent $$2 = Component.literal($$0.getPath());
         if ("FOR THE DEBUG!".equals($$1)) {
            $$2 = $$2.append(Component.literal(" missing").withStyle(ChatFormatting.RED));
         }

         this.subtitle = $$2;
      } else {
         this.subtitle = $$1 == null ? null : Component.translatable($$1);
      }
   }

   @Override
   public int getWeight() {
      int $$0 = 0;

      for(Weighted<Sound> $$1 : this.list) {
         $$0 += $$1.getWeight();
      }

      return $$0;
   }

   public Sound getSound(RandomSource $$0) {
      int $$1 = this.getWeight();
      if (!this.list.isEmpty() && $$1 != 0) {
         int $$2 = $$0.nextInt($$1);

         for(Weighted<Sound> $$3 : this.list) {
            $$2 -= $$3.getWeight();
            if ($$2 < 0) {
               return $$3.getSound($$0);
            }
         }

         return SoundManager.EMPTY_SOUND;
      } else {
         return SoundManager.EMPTY_SOUND;
      }
   }

   public void addSound(Weighted<Sound> $$0) {
      this.list.add($$0);
   }

   @Nullable
   public Component getSubtitle() {
      return this.subtitle;
   }

   @Override
   public void preloadIfRequired(SoundEngine $$0) {
      for(Weighted<Sound> $$1 : this.list) {
         $$1.preloadIfRequired($$0);
      }
   }
}
