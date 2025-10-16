package net.minecraft.client.gui.font;

import com.mojang.blaze3d.font.GlyphInfo;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GlyphSource;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

public class AtlasGlyphProvider {
   private static final float WIDTH = 8.0F;
   private static final float HEIGHT = 8.0F;
   static final GlyphInfo GLYPH_INFO = GlyphInfo.simple(8.0F);
   final TextureAtlas atlas;
   final GlyphRenderTypes renderTypes;
   private final GlyphSource missingWrapper;
   private final Map<ResourceLocation, GlyphSource> wrapperCache = new HashMap();
   private final Function<ResourceLocation, GlyphSource> spriteResolver;

   public AtlasGlyphProvider(TextureAtlas $$0) {
      this.atlas = $$0;
      this.renderTypes = GlyphRenderTypes.createForColorTexture($$0.location());
      TextureAtlasSprite $$1 = $$0.missingSprite();
      this.missingWrapper = this.createSprite($$1);
      this.spriteResolver = $$2 -> {
         TextureAtlasSprite $$3 = $$0.getSprite($$2);
         return $$3 == $$1 ? this.missingWrapper : this.createSprite($$3);
      };
   }

   public GlyphSource sourceForSprite(ResourceLocation $$0) {
      return (GlyphSource)this.wrapperCache.computeIfAbsent($$0, this.spriteResolver);
   }

   private GlyphSource createSprite(final TextureAtlasSprite $$0) {
      return new SingleSpriteSource(
         new BakedGlyph() {
            @Override
            public GlyphInfo info() {
               return AtlasGlyphProvider.GLYPH_INFO;
            }
   
            @Override
            public TextRenderable createGlyph(float $$0x, float $$1, int $$2, int $$3, Style $$4, float $$5, float $$6) {
               return new AtlasGlyphProvider.Instance(
                  AtlasGlyphProvider.this.renderTypes, AtlasGlyphProvider.this.atlas.getTextureView(), $$0, $$0, $$1, $$2, $$3, $$6
               );
            }
         }
      );
   }

   static record Instance(
      GlyphRenderTypes renderTypes, GpuTextureView textureView, TextureAtlasSprite sprite, float x, float y, int color, int shadowColor, float shadowOffset
   ) implements PlainTextRenderable {
      @Override
      public void renderSprite(Matrix4f $$0, VertexConsumer $$1, int $$2, float $$3, float $$4, float $$5, int $$6) {
         float $$7 = $$3 + this.left();
         float $$8 = $$3 + this.right();
         float $$9 = $$4 + this.top();
         float $$10 = $$4 + this.bottom();
         $$1.addVertex($$0, $$7, $$9, $$5).setUv(this.sprite.getU0(), this.sprite.getV0()).setColor($$6).setLight($$2);
         $$1.addVertex($$0, $$7, $$10, $$5).setUv(this.sprite.getU0(), this.sprite.getV1()).setColor($$6).setLight($$2);
         $$1.addVertex($$0, $$8, $$10, $$5).setUv(this.sprite.getU1(), this.sprite.getV1()).setColor($$6).setLight($$2);
         $$1.addVertex($$0, $$8, $$9, $$5).setUv(this.sprite.getU1(), this.sprite.getV0()).setColor($$6).setLight($$2);
      }

      @Override
      public RenderType renderType(Font.DisplayMode $$0) {
         return this.renderTypes.select($$0);
      }

      @Override
      public RenderPipeline guiPipeline() {
         return this.renderTypes.guiPipeline();
      }

      @Override
      public float left() {
         return 0.0F;
      }

      @Override
      public float right() {
         return 8.0F;
      }

      @Override
      public float top() {
         return -1.0F;
      }

      @Override
      public float bottom() {
         return 7.0F;
      }
   }
}
