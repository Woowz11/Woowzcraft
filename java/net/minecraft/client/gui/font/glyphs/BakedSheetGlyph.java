package net.minecraft.client.gui.font.glyphs;

import com.mojang.blaze3d.font.GlyphInfo;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.GlyphRenderTypes;
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Style;
import org.joml.Matrix4f;

public class BakedSheetGlyph implements BakedGlyph, EffectGlyph {
   public static final float Z_FIGHTER = 0.001F;
   private final GlyphInfo info;
   final GlyphRenderTypes renderTypes;
   final GpuTextureView textureView;
   private final float u0;
   private final float u1;
   private final float v0;
   private final float v1;
   private final float left;
   private final float right;
   private final float up;
   private final float down;

   public BakedSheetGlyph(
      GlyphInfo $$0, GlyphRenderTypes $$1, GpuTextureView $$2, float $$3, float $$4, float $$5, float $$6, float $$7, float $$8, float $$9, float $$10
   ) {
      this.info = $$0;
      this.renderTypes = $$1;
      this.textureView = $$2;
      this.u0 = $$3;
      this.u1 = $$4;
      this.v0 = $$5;
      this.v1 = $$6;
      this.left = $$7;
      this.right = $$8;
      this.up = $$9;
      this.down = $$10;
   }

   float left(BakedSheetGlyph.GlyphInstance $$0) {
      return $$0.x + this.left + ($$0.style.isItalic() ? Math.min(this.shearTop(), this.shearBottom()) : 0.0F) - extraThickness($$0.style.isBold());
   }

   float top(BakedSheetGlyph.GlyphInstance $$0) {
      return $$0.y + this.up - extraThickness($$0.style.isBold());
   }

   float right(BakedSheetGlyph.GlyphInstance $$0) {
      return $$0.x
         + this.right
         + ($$0.hasShadow() ? $$0.shadowOffset : 0.0F)
         + ($$0.style.isItalic() ? Math.max(this.shearTop(), this.shearBottom()) : 0.0F)
         + extraThickness($$0.style.isBold());
   }

   float bottom(BakedSheetGlyph.GlyphInstance $$0) {
      return $$0.y + this.down + ($$0.hasShadow() ? $$0.shadowOffset : 0.0F) + extraThickness($$0.style.isBold());
   }

   void renderChar(BakedSheetGlyph.GlyphInstance $$0, Matrix4f $$1, VertexConsumer $$2, int $$3, boolean $$4) {
      Style $$5 = $$0.style();
      boolean $$6 = $$5.isItalic();
      float $$7 = $$0.x();
      float $$8 = $$0.y();
      int $$9 = $$0.color();
      boolean $$10 = $$5.isBold();
      float $$11 = $$4 ? 0.0F : 0.001F;
      float $$13;
      if ($$0.hasShadow()) {
         int $$12 = $$0.shadowColor();
         this.render($$6, $$7 + $$0.shadowOffset(), $$8 + $$0.shadowOffset(), 0.0F, $$1, $$2, $$12, $$10, $$3);
         if ($$10) {
            this.render($$6, $$7 + $$0.boldOffset() + $$0.shadowOffset(), $$8 + $$0.shadowOffset(), $$11, $$1, $$2, $$12, true, $$3);
         }

         $$13 = $$4 ? 0.0F : 0.03F;
      } else {
         $$13 = 0.0F;
      }

      this.render($$6, $$7, $$8, $$13, $$1, $$2, $$9, $$10, $$3);
      if ($$10) {
         this.render($$6, $$7 + $$0.boldOffset(), $$8, $$13 + $$11, $$1, $$2, $$9, true, $$3);
      }
   }

   private void render(boolean $$0, float $$1, float $$2, float $$3, Matrix4f $$4, VertexConsumer $$5, int $$6, boolean $$7, int $$8) {
      float $$9 = $$1 + this.left;
      float $$10 = $$1 + this.right;
      float $$11 = $$2 + this.up;
      float $$12 = $$2 + this.down;
      float $$13 = $$0 ? this.shearTop() : 0.0F;
      float $$14 = $$0 ? this.shearBottom() : 0.0F;
      float $$15 = extraThickness($$7);
      $$5.addVertex($$4, $$9 + $$13 - $$15, $$11 - $$15, $$3).setColor($$6).setUv(this.u0, this.v0).setLight($$8);
      $$5.addVertex($$4, $$9 + $$14 - $$15, $$12 + $$15, $$3).setColor($$6).setUv(this.u0, this.v1).setLight($$8);
      $$5.addVertex($$4, $$10 + $$14 + $$15, $$12 + $$15, $$3).setColor($$6).setUv(this.u1, this.v1).setLight($$8);
      $$5.addVertex($$4, $$10 + $$13 + $$15, $$11 - $$15, $$3).setColor($$6).setUv(this.u1, this.v0).setLight($$8);
   }

   private static float extraThickness(boolean $$0) {
      return $$0 ? 0.1F : 0.0F;
   }

   private float shearBottom() {
      return 1.0F - 0.25F * this.down;
   }

   private float shearTop() {
      return 1.0F - 0.25F * this.up;
   }

   void renderEffect(BakedSheetGlyph.EffectInstance $$0, Matrix4f $$1, VertexConsumer $$2, int $$3, boolean $$4) {
      float $$5 = $$4 ? 0.0F : $$0.depth;
      if ($$0.hasShadow()) {
         this.buildEffect($$0, $$0.shadowOffset(), $$5, $$0.shadowColor(), $$2, $$3, $$1);
         $$5 += $$4 ? 0.0F : 0.03F;
      }

      this.buildEffect($$0, 0.0F, $$5, $$0.color, $$2, $$3, $$1);
   }

   private void buildEffect(BakedSheetGlyph.EffectInstance $$0, float $$1, float $$2, int $$3, VertexConsumer $$4, int $$5, Matrix4f $$6) {
      $$4.addVertex($$6, $$0.x0 + $$1, $$0.y1 + $$1, $$2).setColor($$3).setUv(this.u0, this.v0).setLight($$5);
      $$4.addVertex($$6, $$0.x1 + $$1, $$0.y1 + $$1, $$2).setColor($$3).setUv(this.u0, this.v1).setLight($$5);
      $$4.addVertex($$6, $$0.x1 + $$1, $$0.y0 + $$1, $$2).setColor($$3).setUv(this.u1, this.v1).setLight($$5);
      $$4.addVertex($$6, $$0.x0 + $$1, $$0.y0 + $$1, $$2).setColor($$3).setUv(this.u1, this.v0).setLight($$5);
   }

   @Override
   public GlyphInfo info() {
      return this.info;
   }

   @Override
   public TextRenderable createGlyph(float $$0, float $$1, int $$2, int $$3, Style $$4, float $$5, float $$6) {
      return new BakedSheetGlyph.GlyphInstance($$0, $$1, $$2, $$3, this, $$4, $$5, $$6);
   }

   @Override
   public TextRenderable createEffect(float $$0, float $$1, float $$2, float $$3, float $$4, int $$5, int $$6, float $$7) {
      return new BakedSheetGlyph.EffectInstance(this, $$0, $$1, $$2, $$3, $$4, $$5, $$6, $$7);
   }

   static record EffectInstance(BakedSheetGlyph glyph, float x0, float y0, float x1, float y1, float depth, int color, int shadowColor, float shadowOffset)
      implements TextRenderable {
      final float x0;
      final float y0;
      final float x1;
      final float y1;
      final float depth;
      final int color;

      @Override
      public float left() {
         return this.x0;
      }

      @Override
      public float top() {
         return this.y0;
      }

      @Override
      public float right() {
         return this.x1 + (this.hasShadow() ? this.shadowOffset : 0.0F);
      }

      @Override
      public float bottom() {
         return this.y1 + (this.hasShadow() ? this.shadowOffset : 0.0F);
      }

      boolean hasShadow() {
         return this.shadowColor() != 0;
      }

      @Override
      public void render(Matrix4f $$0, VertexConsumer $$1, int $$2, boolean $$3) {
         this.glyph.renderEffect(this, $$0, $$1, $$2, false);
      }

      @Override
      public RenderType renderType(Font.DisplayMode $$0) {
         return this.glyph.renderTypes.select($$0);
      }

      @Override
      public GpuTextureView textureView() {
         return this.glyph.textureView;
      }

      @Override
      public RenderPipeline guiPipeline() {
         return this.glyph.renderTypes.guiPipeline();
      }
   }

   static record GlyphInstance(float x, float y, int color, int shadowColor, BakedSheetGlyph glyph, Style style, float boldOffset, float shadowOffset)
      implements TextRenderable {
      final float x;
      final float y;
      final Style style;
      final float shadowOffset;

      @Override
      public float left() {
         return this.glyph.left(this);
      }

      @Override
      public float top() {
         return this.glyph.top(this);
      }

      @Override
      public float right() {
         return this.glyph.right(this);
      }

      @Override
      public float bottom() {
         return this.glyph.bottom(this);
      }

      boolean hasShadow() {
         return this.shadowColor() != 0;
      }

      @Override
      public void render(Matrix4f $$0, VertexConsumer $$1, int $$2, boolean $$3) {
         this.glyph.renderChar(this, $$0, $$1, $$2, $$3);
      }

      @Override
      public RenderType renderType(Font.DisplayMode $$0) {
         return this.glyph.renderTypes.select($$0);
      }

      @Override
      public GpuTextureView textureView() {
         return this.glyph.textureView;
      }

      @Override
      public RenderPipeline guiPipeline() {
         return this.glyph.renderTypes.guiPipeline();
      }
   }
}
