package net.minecraft.client.gui.components;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.audio.ListenerTransform;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEventListener;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class SubtitleOverlay implements SoundEventListener {
   private static final long DISPLAY_TIME = 3000L;
   private final Minecraft minecraft;
   private final List<SubtitleOverlay.Subtitle> subtitles = Lists.<SubtitleOverlay.Subtitle>newArrayList();
   private boolean isListening;
   private final List<SubtitleOverlay.Subtitle> audibleSubtitles = new ArrayList();

   public SubtitleOverlay(Minecraft $$0) {
      this.minecraft = $$0;
   }

   public void render(GuiGraphics $$0) {
      SoundManager $$1 = this.minecraft.getSoundManager();
      if (!this.isListening && this.minecraft.options.showSubtitles().get()) {
         $$1.addListener(this);
         this.isListening = true;
      } else if (this.isListening && !this.minecraft.options.showSubtitles().get()) {
         $$1.removeListener(this);
         this.isListening = false;
      }

      if (this.isListening) {
         ListenerTransform $$2 = $$1.getListenerTransform();
         Vec3 $$3 = $$2.position();
         Vec3 $$4 = $$2.forward();
         Vec3 $$5 = $$2.right();
         this.audibleSubtitles.clear();

         for(SubtitleOverlay.Subtitle $$6 : this.subtitles) {
            if ($$6.isAudibleFrom($$3)) {
               this.audibleSubtitles.add($$6);
            }
         }

         if (!this.audibleSubtitles.isEmpty()) {
            int $$7 = 0;
            int $$8 = 0;
            double $$9 = this.minecraft.options.notificationDisplayTime().get();
            Iterator<SubtitleOverlay.Subtitle> $$10 = this.audibleSubtitles.iterator();

            while($$10.hasNext()) {
               SubtitleOverlay.Subtitle $$11 = (SubtitleOverlay.Subtitle)$$10.next();
               $$11.purgeOldInstances(3000.0 * $$9);
               if (!$$11.isStillActive()) {
                  $$10.remove();
               } else {
                  $$8 = Math.max($$8, this.minecraft.font.width($$11.getText()));
               }
            }

            $$8 += this.minecraft.font.width("<") + this.minecraft.font.width(" ") + this.minecraft.font.width(">") + this.minecraft.font.width(" ");
            if (!this.audibleSubtitles.isEmpty()) {
               $$0.nextStratum();
            }

            for(SubtitleOverlay.Subtitle $$12 : this.audibleSubtitles) {
               int $$13 = 255;
               Component $$14 = $$12.getText();
               SubtitleOverlay.SoundPlayedAt $$15 = $$12.getClosest($$3);
               if ($$15 != null) {
                  Vec3 $$16 = $$15.location.subtract($$3).normalize();
                  double $$17 = $$5.dot($$16);
                  double $$18 = $$4.dot($$16);
                  boolean $$19 = $$18 > 0.5;
                  int $$20 = $$8 / 2;
                  int $$21 = 9;
                  int $$22 = $$21 / 2;
                  float $$23 = 1.0F;
                  int $$24 = this.minecraft.font.width($$14);
                  int $$25 = Mth.floor(Mth.clampedLerp(255.0F, 75.0F, (float)(Util.getMillis() - $$15.time) / (float)(3000.0 * $$9)));
                  $$0.pose().pushMatrix();
                  $$0.pose().translate((float)$$0.guiWidth() - (float)$$20 * 1.0F - 2.0F, (float)($$0.guiHeight() - 35) - (float)($$7 * ($$21 + 1)) * 1.0F);
                  $$0.pose().scale(1.0F, 1.0F);
                  $$0.fill(-$$20 - 1, -$$22 - 1, $$20 + 1, $$22 + 1, this.minecraft.options.getBackgroundColor(0.8F));
                  int $$26 = ARGB.color(255, $$25, $$25, $$25);
                  if (!$$19) {
                     if ($$17 > 0.0) {
                        $$0.drawString(this.minecraft.font, ">", $$20 - this.minecraft.font.width(">"), -$$22, $$26);
                     } else if ($$17 < 0.0) {
                        $$0.drawString(this.minecraft.font, "<", -$$20, -$$22, $$26);
                     }
                  }

                  $$0.drawString(this.minecraft.font, $$14, -$$24 / 2, -$$22, $$26);
                  $$0.pose().popMatrix();
                  ++$$7;
               }
            }
         }
      }
   }

   @Override
   public void onPlaySound(SoundInstance $$0, WeighedSoundEvents $$1, float $$2) {
      if ($$1.getSubtitle() != null) {
         Component $$3 = $$1.getSubtitle();
         if (!this.subtitles.isEmpty()) {
            for(SubtitleOverlay.Subtitle $$4 : this.subtitles) {
               if ($$4.getText().equals($$3)) {
                  $$4.refresh(new Vec3($$0.getX(), $$0.getY(), $$0.getZ()));
                  return;
               }
            }
         }

         this.subtitles.add(new SubtitleOverlay.Subtitle($$3, $$2, new Vec3($$0.getX(), $$0.getY(), $$0.getZ())));
      }
   }

   static record SoundPlayedAt(Vec3 location, long time) {
      final Vec3 location;
      final long time;
   }

   static class Subtitle {
      private final Component text;
      private final float range;
      private final List<SubtitleOverlay.SoundPlayedAt> playedAt = new ArrayList();

      public Subtitle(Component $$0, float $$1, Vec3 $$2) {
         this.text = $$0;
         this.range = $$1;
         this.playedAt.add(new SubtitleOverlay.SoundPlayedAt($$2, Util.getMillis()));
      }

      public Component getText() {
         return this.text;
      }

      @Nullable
      public SubtitleOverlay.SoundPlayedAt getClosest(Vec3 $$0) {
         if (this.playedAt.isEmpty()) {
            return null;
         } else {
            return this.playedAt.size() == 1
               ? (SubtitleOverlay.SoundPlayedAt)this.playedAt.getFirst()
               : (SubtitleOverlay.SoundPlayedAt)this.playedAt.stream().min(Comparator.comparingDouble($$1 -> $$1.location().distanceTo($$0))).orElse(null);
         }
      }

      public void refresh(Vec3 $$0) {
         this.playedAt.removeIf($$1 -> $$0.equals($$1.location()));
         this.playedAt.add(new SubtitleOverlay.SoundPlayedAt($$0, Util.getMillis()));
      }

      public boolean isAudibleFrom(Vec3 $$0) {
         if (Float.isInfinite(this.range)) {
            return true;
         } else if (this.playedAt.isEmpty()) {
            return false;
         } else {
            SubtitleOverlay.SoundPlayedAt $$1 = this.getClosest($$0);
            return $$1 == null ? false : $$0.closerThan($$1.location, (double)this.range);
         }
      }

      public void purgeOldInstances(double $$0) {
         long $$1 = Util.getMillis();
         this.playedAt.removeIf($$2 -> (double)($$1 - $$2.time()) > $$0);
      }

      public boolean isStillActive() {
         return !this.playedAt.isEmpty();
      }
   }
}
