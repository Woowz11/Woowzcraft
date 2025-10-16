package net.minecraft.client.gui;

import com.ibm.icu.text.ArabicShaping;
import com.ibm.icu.text.ArabicShapingException;
import com.ibm.icu.text.Bidi;
import com.mojang.blaze3d.font.GlyphInfo;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.StringSplitter;
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.client.gui.font.glyphs.EffectGlyph;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.FormattedCharSink;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringDecomposer;
import org.joml.Matrix4f;

public class Font {
   private static final float EFFECT_DEPTH = 0.01F;
   private static final float OVER_EFFECT_DEPTH = 0.01F;
   private static final float UNDER_EFFECT_DEPTH = -0.01F;
   public static final float SHADOW_DEPTH = 0.03F;
   public static final int NO_SHADOW = 0;
   public final int lineHeight = 9;
   private final RandomSource random = RandomSource.create();
   final Font.Provider provider;
   private final StringSplitter splitter;

   public Font(Font.Provider $$0) {
      this.provider = $$0;
      this.splitter = new StringSplitter(($$0x, $$1) -> this.getGlyphSource($$1.getFont()).getGlyph($$0x).info().getAdvance($$1.isBold()));
   }

   private GlyphSource getGlyphSource(FontDescription $$0) {
      return this.provider.glyphs($$0);
   }

   public String bidirectionalShaping(String $$0) {
      try {
         Bidi $$1 = new Bidi(new ArabicShaping(8).shape($$0), 127);
         $$1.setReorderingMode(0);
         return $$1.writeReordered(2);
      } catch (ArabicShapingException var3) {
         return $$0;
      }
   }

   public void drawInBatch(String $$0, float $$1, float $$2, int $$3, boolean $$4, Matrix4f $$5, MultiBufferSource $$6, Font.DisplayMode $$7, int $$8, int $$9) {
      Font.PreparedText $$10 = this.prepareText($$0, $$1, $$2, $$3, $$4, $$8);
      $$10.visit(Font.GlyphVisitor.forMultiBufferSource($$6, $$5, $$7, $$9));
   }

   public void drawInBatch(
      Component $$0, float $$1, float $$2, int $$3, boolean $$4, Matrix4f $$5, MultiBufferSource $$6, Font.DisplayMode $$7, int $$8, int $$9
   ) {
      Font.PreparedText $$10 = this.prepareText($$0.getVisualOrderText(), $$1, $$2, $$3, $$4, $$8);
      $$10.visit(Font.GlyphVisitor.forMultiBufferSource($$6, $$5, $$7, $$9));
   }

   public void drawInBatch(
      FormattedCharSequence $$0, float $$1, float $$2, int $$3, boolean $$4, Matrix4f $$5, MultiBufferSource $$6, Font.DisplayMode $$7, int $$8, int $$9
   ) {
      Font.PreparedText $$10 = this.prepareText($$0, $$1, $$2, $$3, $$4, $$8);
      $$10.visit(Font.GlyphVisitor.forMultiBufferSource($$6, $$5, $$7, $$9));
   }

   public void drawInBatch8xOutline(FormattedCharSequence $$0, float $$1, float $$2, int $$3, int $$4, Matrix4f $$5, MultiBufferSource $$6, int $$7) {
      Font.PreparedTextBuilder $$8 = new Font.PreparedTextBuilder(0.0F, 0.0F, $$4, false);

      for(int $$9 = -1; $$9 <= 1; ++$$9) {
         for(int $$10 = -1; $$10 <= 1; ++$$10) {
            if ($$9 != 0 || $$10 != 0) {
               float[] $$11 = new float[]{$$1};
               int $$12 = $$9;
               int $$13 = $$10;
               $$0.accept(($$6x, $$7x, $$8x) -> {
                  boolean $$9 = $$7x.isBold();
                  BakedGlyph $$10 = this.getGlyph($$8x, $$7x);
                  $$8.x = $$11[0] + (float)$$12 * $$10.info().getShadowOffset();
                  $$8.y = $$2 + (float)$$13 * $$10.info().getShadowOffset();
                  $$11[0] += $$10.info().getAdvance($$9);
                  return $$8.accept($$6x, $$7x.withColor($$4), $$10);
               });
            }
         }
      }

      Font.GlyphVisitor $$14 = Font.GlyphVisitor.forMultiBufferSource($$6, $$5, Font.DisplayMode.NORMAL, $$7);

      for(TextRenderable $$15 : $$8.glyphs) {
         $$14.acceptGlyph($$15);
      }

      Font.PreparedTextBuilder $$16 = new Font.PreparedTextBuilder($$1, $$2, $$3, false);
      $$0.accept($$16);
      $$16.visit(Font.GlyphVisitor.forMultiBufferSource($$6, $$5, Font.DisplayMode.POLYGON_OFFSET, $$7));
   }

   BakedGlyph getGlyph(int $$0, Style $$1) {
      GlyphSource $$2 = this.getGlyphSource($$1.getFont());
      BakedGlyph $$3 = $$2.getGlyph($$0);
      if ($$1.isObfuscated() && $$0 != 32) {
         int $$4 = Mth.ceil($$3.info().getAdvance(false));
         $$3 = $$2.getRandomGlyph(this.random, $$4);
      }

      return $$3;
   }

   public Font.PreparedText prepareText(String $$0, float $$1, float $$2, int $$3, boolean $$4, int $$5) {
      if (this.isBidirectional()) {
         $$0 = this.bidirectionalShaping($$0);
      }

      Font.PreparedTextBuilder $$6 = new Font.PreparedTextBuilder($$1, $$2, $$3, $$5, $$4);
      StringDecomposer.iterateFormatted($$0, Style.EMPTY, $$6);
      return $$6;
   }

   public Font.PreparedText prepareText(FormattedCharSequence $$0, float $$1, float $$2, int $$3, boolean $$4, int $$5) {
      Font.PreparedTextBuilder $$6 = new Font.PreparedTextBuilder($$1, $$2, $$3, $$5, $$4);
      $$0.accept($$6);
      return $$6;
   }

   public int width(String $$0) {
      return Mth.ceil(this.splitter.stringWidth($$0));
   }

   public int width(FormattedText $$0) {
      return Mth.ceil(this.splitter.stringWidth($$0));
   }

   public int width(FormattedCharSequence $$0) {
      return Mth.ceil(this.splitter.stringWidth($$0));
   }

   public String plainSubstrByWidth(String $$0, int $$1, boolean $$2) {
      return $$2 ? this.splitter.plainTailByWidth($$0, $$1, Style.EMPTY) : this.splitter.plainHeadByWidth($$0, $$1, Style.EMPTY);
   }

   public String plainSubstrByWidth(String $$0, int $$1) {
      return this.splitter.plainHeadByWidth($$0, $$1, Style.EMPTY);
   }

   public FormattedText substrByWidth(FormattedText $$0, int $$1) {
      return this.splitter.headByWidth($$0, $$1, Style.EMPTY);
   }

   public int wordWrapHeight(String $$0, int $$1) {
      return 9 * this.splitter.splitLines($$0, $$1, Style.EMPTY).size();
   }

   public int wordWrapHeight(FormattedText $$0, int $$1) {
      return 9 * this.splitter.splitLines($$0, $$1, Style.EMPTY).size();
   }

   public List<FormattedCharSequence> split(FormattedText $$0, int $$1) {
      return Language.getInstance().getVisualOrder(this.splitter.splitLines($$0, $$1, Style.EMPTY));
   }

   public List<FormattedText> splitIgnoringLanguage(FormattedText $$0, int $$1) {
      return this.splitter.splitLines($$0, $$1, Style.EMPTY);
   }

   public boolean isBidirectional() {
      return Language.getInstance().isDefaultRightToLeft();
   }

   public StringSplitter getSplitter() {
      return this.splitter;
   }

   public static enum DisplayMode {
      NORMAL,
      SEE_THROUGH,
      POLYGON_OFFSET;
   }

   public interface GlyphVisitor {
      static Font.GlyphVisitor forMultiBufferSource(final MultiBufferSource $$0, final Matrix4f $$1, final Font.DisplayMode $$2, final int $$3) {
         return new Font.GlyphVisitor() {
            @Override
            public void acceptGlyph(TextRenderable $$0x) {
               this.render($$0);
            }

            @Override
            public void acceptEffect(TextRenderable $$0x) {
               this.render($$0);
            }

            private void render(TextRenderable $$0x) {
               VertexConsumer $$1x = $$0.getBuffer($$0.renderType($$2));
               $$0.render($$1, $$1x, $$3, false);
            }
         };
      }

      void acceptGlyph(TextRenderable var1);

      void acceptEffect(TextRenderable var1);
   }

   public interface PreparedText {
      void visit(Font.GlyphVisitor var1);

      @Nullable
      ScreenRectangle bounds();
   }

   class PreparedTextBuilder implements FormattedCharSink, Font.PreparedText {
      private final boolean drawShadow;
      private final int color;
      private final int backgroundColor;
      float x;
      float y;
      private float left = Float.MAX_VALUE;
      private float top = Float.MAX_VALUE;
      private float right = -Float.MAX_VALUE;
      private float bottom = -Float.MAX_VALUE;
      private float backgroundLeft = Float.MAX_VALUE;
      private float backgroundTop = Float.MAX_VALUE;
      private float backgroundRight = -Float.MAX_VALUE;
      private float backgroundBottom = -Float.MAX_VALUE;
      final List<TextRenderable> glyphs = new ArrayList();
      @Nullable
      private List<TextRenderable> effects;

      public PreparedTextBuilder(final float param2, final float param3, final int param4, final boolean param5) {
         this($$0, $$1, $$2, 0, $$3);
      }

      public PreparedTextBuilder(final float param2, final float param3, final int param4, final int param5, final boolean param6) {
         this.x = $$0;
         this.y = $$1;
         this.drawShadow = $$4;
         this.color = $$2;
         this.backgroundColor = $$3;
         this.markBackground($$0, $$1, 0.0F);
      }

      private void markSize(float $$0, float $$1, float $$2, float $$3) {
         this.left = Math.min(this.left, $$0);
         this.top = Math.min(this.top, $$1);
         this.right = Math.max(this.right, $$2);
         this.bottom = Math.max(this.bottom, $$3);
      }

      private void markBackground(float $$0, float $$1, float $$2) {
         if (ARGB.alpha(this.backgroundColor) != 0) {
            this.backgroundLeft = Math.min(this.backgroundLeft, $$0 - 1.0F);
            this.backgroundTop = Math.min(this.backgroundTop, $$1 - 1.0F);
            this.backgroundRight = Math.max(this.backgroundRight, $$0 + $$2);
            this.backgroundBottom = Math.max(this.backgroundBottom, $$1 + 9.0F);
            this.markSize(this.backgroundLeft, this.backgroundTop, this.backgroundRight, this.backgroundBottom);
         }
      }

      private void addGlyph(TextRenderable $$0) {
         this.glyphs.add($$0);
         this.markSize($$0.left(), $$0.top(), $$0.right(), $$0.bottom());
      }

      private void addEffect(TextRenderable $$0) {
         if (this.effects == null) {
            this.effects = new ArrayList();
         }

         this.effects.add($$0);
         this.markSize($$0.left(), $$0.top(), $$0.right(), $$0.bottom());
      }

      @Override
      public boolean accept(int $$0, Style $$1, int $$2) {
         BakedGlyph $$3 = Font.this.getGlyph($$2, $$1);
         return this.accept($$0, $$1, $$3);
      }

      public boolean accept(int $$0, Style $$1, BakedGlyph $$2) {
         GlyphInfo $$3 = $$2.info();
         boolean $$4 = $$1.isBold();
         TextColor $$5 = $$1.getColor();
         int $$6 = this.getTextColor($$5);
         int $$7 = this.getShadowColor($$1, $$6);
         float $$8 = $$3.getAdvance($$4);
         float $$9 = $$0 == 0 ? this.x - 1.0F : this.x;
         float $$10 = $$3.getShadowOffset();
         float $$11 = $$4 ? $$3.getBoldOffset() : 0.0F;
         TextRenderable $$12 = $$2.createGlyph(this.x, this.y, $$6, $$7, $$1, $$11, $$10);
         if ($$12 != null) {
            this.addGlyph($$12);
         }

         this.markBackground(this.x, this.y, $$8);
         if ($$1.isStrikethrough()) {
            this.addEffect(Font.this.provider.effect().createEffect($$9, this.y + 4.5F - 1.0F, this.x + $$8, this.y + 4.5F, 0.01F, $$6, $$7, $$10));
         }

         if ($$1.isUnderlined()) {
            this.addEffect(Font.this.provider.effect().createEffect($$9, this.y + 9.0F - 1.0F, this.x + $$8, this.y + 9.0F, 0.01F, $$6, $$7, $$10));
         }

         this.x += $$8;
         return true;
      }

      @Override
      public void visit(Font.GlyphVisitor $$0) {
         if (ARGB.alpha(this.backgroundColor) != 0) {
            $$0.acceptEffect(
               Font.this.provider
                  .effect()
                  .createEffect(this.backgroundLeft, this.backgroundTop, this.backgroundRight, this.backgroundBottom, -0.01F, this.backgroundColor, 0, 0.0F)
            );
         }

         for(TextRenderable $$1 : this.glyphs) {
            $$0.acceptGlyph($$1);
         }

         if (this.effects != null) {
            for(TextRenderable $$2 : this.effects) {
               $$0.acceptEffect($$2);
            }
         }
      }

      private int getTextColor(@Nullable TextColor $$0) {
         if ($$0 != null) {
            int $$1 = ARGB.alpha(this.color);
            int $$2 = $$0.getValue();
            return ARGB.color($$1, $$2);
         } else {
            return this.color;
         }
      }

      private int getShadowColor(Style $$0, int $$1) {
         Integer $$2 = $$0.getShadowColor();
         if ($$2 != null) {
            float $$3 = ARGB.alphaFloat($$1);
            float $$4 = ARGB.alphaFloat($$2);
            return $$3 != 1.0F ? ARGB.color(ARGB.as8BitChannel($$3 * $$4), $$2) : $$2;
         } else {
            return this.drawShadow ? ARGB.scaleRGB($$1, 0.25F) : 0;
         }
      }

      @Nullable
      @Override
      public ScreenRectangle bounds() {
         if (!(this.left >= this.right) && !(this.top >= this.bottom)) {
            int $$0 = Mth.floor(this.left);
            int $$1 = Mth.floor(this.top);
            int $$2 = Mth.ceil(this.right);
            int $$3 = Mth.ceil(this.bottom);
            return new ScreenRectangle($$0, $$1, $$2 - $$0, $$3 - $$1);
         } else {
            return null;
         }
      }
   }

   public interface Provider {
      GlyphSource glyphs(FontDescription var1);

      EffectGlyph effect();
   }
}
