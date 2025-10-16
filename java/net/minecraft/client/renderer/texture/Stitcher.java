package net.minecraft.client.renderer.texture;

import com.google.common.collect.ImmutableList;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class Stitcher<T extends Stitcher.Entry> {
   private static final Comparator<Stitcher.Holder<?>> HOLDER_COMPARATOR = Comparator.comparing($$0 -> -$$0.height)
      .thenComparing($$0 -> -$$0.width)
      .thenComparing($$0 -> $$0.entry.name());
   private final int mipLevel;
   private final List<Stitcher.Holder<T>> texturesToBeStitched = new ArrayList();
   private final List<Stitcher.Region<T>> storage = new ArrayList();
   private int storageX;
   private int storageY;
   private final int maxWidth;
   private final int maxHeight;

   public Stitcher(int $$0, int $$1, int $$2) {
      this.mipLevel = $$2;
      this.maxWidth = $$0;
      this.maxHeight = $$1;
   }

   public int getWidth() {
      return this.storageX;
   }

   public int getHeight() {
      return this.storageY;
   }

   public void registerSprite(T $$0) {
      Stitcher.Holder<T> $$1 = new Stitcher.Holder<>($$0, this.mipLevel);
      this.texturesToBeStitched.add($$1);
   }

   public void stitch() {
      List<Stitcher.Holder<T>> $$0 = new ArrayList(this.texturesToBeStitched);
      $$0.sort(HOLDER_COMPARATOR);

      for(Stitcher.Holder<T> $$1 : $$0) {
         if (!this.addToStorage($$1)) {
            throw new StitcherException($$1.entry, (Collection<Stitcher.Entry>)$$0.stream().map($$0x -> $$0x.entry).collect(ImmutableList.toImmutableList()));
         }
      }
   }

   public void gatherSprites(Stitcher.SpriteLoader<T> $$0) {
      for(Stitcher.Region<T> $$1 : this.storage) {
         $$1.walk($$0);
      }
   }

   static int smallestFittingMinTexel(int $$0, int $$1) {
      return ($$0 >> $$1) + (($$0 & (1 << $$1) - 1) == 0 ? 0 : 1) << $$1;
   }

   private boolean addToStorage(Stitcher.Holder<T> $$0) {
      for(Stitcher.Region<T> $$1 : this.storage) {
         if ($$1.add($$0)) {
            return true;
         }
      }

      return this.expand($$0);
   }

   private boolean expand(Stitcher.Holder<T> $$0) {
      int $$1 = Mth.smallestEncompassingPowerOfTwo(this.storageX);
      int $$2 = Mth.smallestEncompassingPowerOfTwo(this.storageY);
      int $$3 = Mth.smallestEncompassingPowerOfTwo(this.storageX + $$0.width);
      int $$4 = Mth.smallestEncompassingPowerOfTwo(this.storageY + $$0.height);
      boolean $$5 = $$3 <= this.maxWidth;
      boolean $$6 = $$4 <= this.maxHeight;
      if (!$$5 && !$$6) {
         return false;
      } else {
         boolean $$7 = $$5 && $$1 != $$3;
         boolean $$8 = $$6 && $$2 != $$4;
         boolean $$9;
         if ($$7 ^ $$8) {
            $$9 = $$7;
         } else {
            $$9 = $$5 && $$1 <= $$2;
         }

         Stitcher.Region<T> $$11;
         if ($$9) {
            if (this.storageY == 0) {
               this.storageY = $$4;
            }

            $$11 = new Stitcher.Region<>(this.storageX, 0, $$3 - this.storageX, this.storageY);
            this.storageX = $$3;
         } else {
            $$11 = new Stitcher.Region<>(0, this.storageY, this.storageX, $$4 - this.storageY);
            this.storageY = $$4;
         }

         $$11.add($$0);
         this.storage.add($$11);
         return true;
      }
   }

   public interface Entry {
      int width();

      int height();

      ResourceLocation name();
   }

   static record Holder<T extends Stitcher.Entry>(T entry, int width, int height) {
      final T entry;
      final int width;
      final int height;

      public Holder(T $$0, int $$1) {
         this($$0, Stitcher.smallestFittingMinTexel($$0.width(), $$1), Stitcher.smallestFittingMinTexel($$0.height(), $$1));
      }
   }

   public static class Region<T extends Stitcher.Entry> {
      private final int originX;
      private final int originY;
      private final int width;
      private final int height;
      @Nullable
      private List<Stitcher.Region<T>> subSlots;
      @Nullable
      private Stitcher.Holder<T> holder;

      public Region(int $$0, int $$1, int $$2, int $$3) {
         this.originX = $$0;
         this.originY = $$1;
         this.width = $$2;
         this.height = $$3;
      }

      public int getX() {
         return this.originX;
      }

      public int getY() {
         return this.originY;
      }

      public boolean add(Stitcher.Holder<T> $$0) {
         if (this.holder != null) {
            return false;
         } else {
            int $$1 = $$0.width;
            int $$2 = $$0.height;
            if ($$1 <= this.width && $$2 <= this.height) {
               if ($$1 == this.width && $$2 == this.height) {
                  this.holder = $$0;
                  return true;
               } else {
                  if (this.subSlots == null) {
                     this.subSlots = new ArrayList(1);
                     this.subSlots.add(new Stitcher.Region(this.originX, this.originY, $$1, $$2));
                     int $$3 = this.width - $$1;
                     int $$4 = this.height - $$2;
                     if ($$4 > 0 && $$3 > 0) {
                        int $$5 = Math.max(this.height, $$3);
                        int $$6 = Math.max(this.width, $$4);
                        if ($$5 >= $$6) {
                           this.subSlots.add(new Stitcher.Region(this.originX, this.originY + $$2, $$1, $$4));
                           this.subSlots.add(new Stitcher.Region(this.originX + $$1, this.originY, $$3, this.height));
                        } else {
                           this.subSlots.add(new Stitcher.Region(this.originX + $$1, this.originY, $$3, $$2));
                           this.subSlots.add(new Stitcher.Region(this.originX, this.originY + $$2, this.width, $$4));
                        }
                     } else if ($$3 == 0) {
                        this.subSlots.add(new Stitcher.Region(this.originX, this.originY + $$2, $$1, $$4));
                     } else if ($$4 == 0) {
                        this.subSlots.add(new Stitcher.Region(this.originX + $$1, this.originY, $$3, $$2));
                     }
                  }

                  for(Stitcher.Region<T> $$7 : this.subSlots) {
                     if ($$7.add($$0)) {
                        return true;
                     }
                  }

                  return false;
               }
            } else {
               return false;
            }
         }
      }

      public void walk(Stitcher.SpriteLoader<T> $$0) {
         if (this.holder != null) {
            $$0.load(this.holder.entry, this.getX(), this.getY());
         } else if (this.subSlots != null) {
            for(Stitcher.Region<T> $$1 : this.subSlots) {
               $$1.walk($$0);
            }
         }
      }

      public String toString() {
         return "Slot{originX="
            + this.originX
            + ", originY="
            + this.originY
            + ", width="
            + this.width
            + ", height="
            + this.height
            + ", texture="
            + this.holder
            + ", subSlots="
            + this.subSlots
            + "}";
      }
   }

   public interface SpriteLoader<T extends Stitcher.Entry> {
      void load(T var1, int var2, int var3);
   }
}
