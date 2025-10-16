package net.minecraft.client.gui.font;

import com.google.common.collect.Sets;
import com.mojang.blaze3d.font.GlyphBitmap;
import com.mojang.blaze3d.font.GlyphInfo;
import com.mojang.blaze3d.font.GlyphProvider;
import com.mojang.blaze3d.font.UnbakedGlyph;
import it.unimi.dsi.fastutil.ints.Int2ObjectFunction;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.IntFunction;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.client.gui.GlyphSource;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.client.gui.font.glyphs.EffectGlyph;
import net.minecraft.client.gui.font.glyphs.SpecialGlyphs;
import net.minecraft.network.chat.Style;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public class FontSet implements AutoCloseable {
   private static final float LARGE_FORWARD_ADVANCE = 32.0F;
   private static final BakedGlyph INVISIBLE_MISSING_GLYPH = new BakedGlyph() {
      @Override
      public GlyphInfo info() {
         return SpecialGlyphs.MISSING;
      }

      @Nullable
      @Override
      public TextRenderable createGlyph(float $$0, float $$1, int $$2, int $$3, Style $$4, float $$5, float $$6) {
         return null;
      }
   };
   final GlyphStitcher stitcher;
   final UnbakedGlyph.Stitcher wrappedStitcher = new UnbakedGlyph.Stitcher() {
      @Override
      public BakedGlyph stitch(GlyphInfo $$0, GlyphBitmap $$1) {
         return (BakedGlyph)Objects.requireNonNullElse(FontSet.this.stitcher.stitch($$0, $$1), FontSet.this.missingGlyph);
      }

      @Override
      public BakedGlyph getMissing() {
         return FontSet.this.missingGlyph;
      }
   };
   private List<GlyphProvider.Conditional> allProviders = List.of();
   private List<GlyphProvider> activeProviders = List.of();
   private final Int2ObjectMap<IntList> glyphsByWidth = new Int2ObjectOpenHashMap<>();
   private final CodepointMap<FontSet.SelectedGlyphs> glyphCache = new CodepointMap(
      $$0x -> new FontSet.SelectedGlyphs[$$0x], $$0x -> new FontSet.SelectedGlyphs[$$0x][]
   );
   private final IntFunction<FontSet.SelectedGlyphs> glyphGetter = this::computeGlyphInfo;
   BakedGlyph missingGlyph = INVISIBLE_MISSING_GLYPH;
   private final Supplier<BakedGlyph> missingGlyphGetter = () -> this.missingGlyph;
   private final FontSet.SelectedGlyphs missingSelectedGlyphs = new FontSet.SelectedGlyphs(this.missingGlyphGetter, this.missingGlyphGetter);
   @Nullable
   private EffectGlyph whiteGlyph;
   private final GlyphSource anyGlyphs = new FontSet.Source(false);
   private final GlyphSource nonFishyGlyphs = new FontSet.Source(true);

   public FontSet(GlyphStitcher $$0) {
      this.stitcher = $$0;
   }

   public void reload(List<GlyphProvider.Conditional> $$0, Set<FontOption> $$1) {
      this.allProviders = $$0;
      this.reload($$1);
   }

   public void reload(Set<FontOption> $$0) {
      this.activeProviders = List.of();
      this.resetTextures();
      this.activeProviders = this.selectProviders(this.allProviders, $$0);
   }

   private void resetTextures() {
      this.stitcher.reset();
      this.glyphCache.clear();
      this.glyphsByWidth.clear();
      this.missingGlyph = (BakedGlyph)Objects.requireNonNull(SpecialGlyphs.MISSING.bake(this.stitcher));
      this.whiteGlyph = SpecialGlyphs.WHITE.bake(this.stitcher);
   }

   private List<GlyphProvider> selectProviders(List<GlyphProvider.Conditional> $$0, Set<FontOption> $$1) {
      IntSet $$2 = new IntOpenHashSet();
      List<GlyphProvider> $$3 = new ArrayList();

      for(GlyphProvider.Conditional $$4 : $$0) {
         if ($$4.filter().apply($$1)) {
            $$3.add($$4.provider());
            $$2.addAll($$4.provider().getSupportedGlyphs());
         }
      }

      Set<GlyphProvider> $$5 = Sets.<GlyphProvider>newHashSet();
      $$2.forEach(
         $$2x -> {
            for(GlyphProvider $$3xx : $$3) {
               UnbakedGlyph $$4xx = $$3xx.getGlyph($$2x);
               if ($$4xx != null) {
                  $$5.add($$3xx);
                  if ($$4xx.info() != SpecialGlyphs.MISSING) {
                     this.glyphsByWidth
                        .computeIfAbsent(Mth.ceil($$4xx.info().getAdvance(false)), (Int2ObjectFunction<? extends IntList>)($$0xx -> new IntArrayList()))
                        .add($$2x);
                  }
                  break;
               }
            }
         }
      );
      return $$3.stream().filter($$5::contains).toList();
   }

   public void close() {
      this.stitcher.close();
   }

   private static boolean hasFishyAdvance(GlyphInfo $$0) {
      float $$1 = $$0.getAdvance(false);
      if (!($$1 < 0.0F) && !($$1 > 32.0F)) {
         float $$2 = $$0.getAdvance(true);
         return $$2 < 0.0F || $$2 > 32.0F;
      } else {
         return true;
      }
   }

   private FontSet.SelectedGlyphs computeGlyphInfo(int $$0) {
      FontSet.DelayedBake $$1 = null;

      for(GlyphProvider $$2 : this.activeProviders) {
         UnbakedGlyph $$3 = $$2.getGlyph($$0);
         if ($$3 != null) {
            if ($$1 == null) {
               $$1 = new FontSet.DelayedBake($$3);
            }

            if (!hasFishyAdvance($$3.info())) {
               if ($$1.unbaked == $$3) {
                  return new FontSet.SelectedGlyphs($$1, $$1);
               }

               return new FontSet.SelectedGlyphs($$1, new FontSet.DelayedBake($$3));
            }
         }
      }

      return $$1 != null ? new FontSet.SelectedGlyphs($$1, this.missingGlyphGetter) : this.missingSelectedGlyphs;
   }

   FontSet.SelectedGlyphs getGlyph(int $$0) {
      return (FontSet.SelectedGlyphs)this.glyphCache.computeIfAbsent($$0, this.glyphGetter);
   }

   public BakedGlyph getRandomGlyph(RandomSource $$0, int $$1) {
      IntList $$2 = this.glyphsByWidth.get($$1);
      return $$2 != null && !$$2.isEmpty() ? (BakedGlyph)this.getGlyph($$2.getInt($$0.nextInt($$2.size()))).nonFishy().get() : this.missingGlyph;
   }

   public EffectGlyph whiteGlyph() {
      return (EffectGlyph)Objects.requireNonNull(this.whiteGlyph);
   }

   public GlyphSource source(boolean $$0) {
      return $$0 ? this.nonFishyGlyphs : this.anyGlyphs;
   }

   class DelayedBake implements Supplier<BakedGlyph> {
      final UnbakedGlyph unbaked;
      @Nullable
      private BakedGlyph baked;

      DelayedBake(final UnbakedGlyph param2) {
         this.unbaked = $$0;
      }

      public BakedGlyph get() {
         if (this.baked == null) {
            this.baked = this.unbaked.bake(FontSet.this.wrappedStitcher);
         }

         return this.baked;
      }
   }

   static record SelectedGlyphs(Supplier<BakedGlyph> any, Supplier<BakedGlyph> nonFishy) {
      Supplier<BakedGlyph> select(boolean $$0) {
         return $$0 ? this.nonFishy : this.any;
      }
   }

   public class Source implements GlyphSource {
      private final boolean filterFishyGlyphs;

      public Source(final boolean param2) {
         this.filterFishyGlyphs = $$1;
      }

      @Override
      public BakedGlyph getGlyph(int $$0) {
         return (BakedGlyph)FontSet.this.getGlyph($$0).select(this.filterFishyGlyphs).get();
      }

      @Override
      public BakedGlyph getRandomGlyph(RandomSource $$0, int $$1) {
         return FontSet.this.getRandomGlyph($$0, $$1);
      }
   }
}
