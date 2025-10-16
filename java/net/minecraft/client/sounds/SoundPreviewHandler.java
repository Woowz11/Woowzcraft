package net.minecraft.client.sounds;

import javax.annotation.Nullable;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

public final class SoundPreviewHandler {
   @Nullable
   private static SoundInstance activePreview;
   @Nullable
   private static SoundSource previousCategory;

   public static void preview(SoundManager $$0, SoundSource $$1, float $$2) {
      stopOtherCategoryPreview($$0, $$1);
      if (canPlaySound($$0)) {
         SoundEvent $$3 = switch($$1) {
            case RECORDS -> (SoundEvent)SoundEvents.NOTE_BLOCK_GUITAR.value();
            case WEATHER -> SoundEvents.LIGHTNING_BOLT_THUNDER;
            case BLOCKS -> SoundEvents.GRASS_PLACE;
            case HOSTILE -> SoundEvents.ZOMBIE_AMBIENT;
            case NEUTRAL -> SoundEvents.COW_AMBIENT;
            case PLAYERS -> (SoundEvent)SoundEvents.GENERIC_EAT.value();
            case AMBIENT -> (SoundEvent)SoundEvents.AMBIENT_CAVE.value();
            case UI -> (SoundEvent)SoundEvents.UI_BUTTON_CLICK.value();
            default -> SoundEvents.EMPTY;
         };
         if ($$3 != SoundEvents.EMPTY) {
            activePreview = SimpleSoundInstance.forUI($$3, 1.0F, $$2);
            $$0.play(activePreview);
         }
      }
   }

   private static void stopOtherCategoryPreview(SoundManager $$0, SoundSource $$1) {
      if (previousCategory != $$1) {
         previousCategory = $$1;
         if (activePreview != null) {
            $$0.stop(activePreview);
         }
      }
   }

   private static boolean canPlaySound(SoundManager $$0) {
      return activePreview == null || !$$0.isActive(activePreview);
   }
}
