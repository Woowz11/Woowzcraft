package net.minecraft.client.gui.font;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.mojang.blaze3d.font.GlyphInfo;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.function.Supplier;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GlyphSource;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import org.joml.Matrix4f;

public class PlayerGlyphProvider {
   private static final float WIDTH = 8.0F;
   private static final float HEIGHT = 8.0F;
   static final GlyphInfo GLYPH_INFO = GlyphInfo.simple(8.0F);
   final PlayerSkinRenderCache playerSkinRenderCache;
   private final LoadingCache<FontDescription.PlayerSprite, GlyphSource> wrapperCache = CacheBuilder.newBuilder()
      .expireAfterAccess(PlayerSkinRenderCache.CACHE_DURATION)
      .build(new CacheLoader<FontDescription.PlayerSprite, GlyphSource>() {
         public GlyphSource load(FontDescription.PlayerSprite $$0) {
            final Supplier<PlayerSkinRenderCache.RenderInfo> $$1 = PlayerGlyphProvider.this.playerSkinRenderCache.createLookup($$0.profile());
            final boolean $$2 = $$0.hat();
            return new SingleSpriteSource(new BakedGlyph(this) {
               @Override
               public GlyphInfo info() {
                  return PlayerGlyphProvider.GLYPH_INFO;
               }
   
               @Override
               public TextRenderable createGlyph(float $$0, float $$1x, int $$2x, int $$3, Style $$4, float $$5, float $$6) {
                  return new PlayerGlyphProvider.Instance($$1, $$2, $$0, $$1, $$2, $$3, $$6);
               }
            });
         }
      });

   public PlayerGlyphProvider(PlayerSkinRenderCache $$0) {
      this.playerSkinRenderCache = $$0;
   }

   public GlyphSource sourceForPlayer(FontDescription.PlayerSprite $$0) {
      return this.wrapperCache.getUnchecked($$0);
   }

   static record Instance(Supplier<PlayerSkinRenderCache.RenderInfo> skin, boolean hat, float x, float y, int color, int shadowColor, float shadowOffset)
      implements PlainTextRenderable {
      @Override
      public void renderSprite(Matrix4f $$0, VertexConsumer $$1, int $$2, float $$3, float $$4, float $$5, int $$6) {
         float $$7 = $$3 + this.left();
         float $$8 = $$3 + this.right();
         float $$9 = $$4 + this.top();
         float $$10 = $$4 + this.bottom();
         renderQuad($$0, $$1, $$2, $$7, $$8, $$9, $$10, $$5, $$6, 8.0F, 8.0F, 8, 8, 64, 64);
         if (this.hat) {
            renderQuad($$0, $$1, $$2, $$7, $$8, $$9, $$10, $$5, $$6, 40.0F, 8.0F, 8, 8, 64, 64);
         }
      }

      private static void renderQuad(
         Matrix4f $$0,
         VertexConsumer $$1,
         int $$2,
         float $$3,
         float $$4,
         float $$5,
         float $$6,
         float $$7,
         int $$8,
         float $$9,
         float $$10,
         int $$11,
         int $$12,
         int $$13,
         int $$14
      ) {
         float $$15 = ($$9 + 0.0F) / (float)$$13;
         float $$16 = ($$9 + (float)$$11) / (float)$$13;
         float $$17 = ($$10 + 0.0F) / (float)$$14;
         float $$18 = ($$10 + (float)$$12) / (float)$$14;
         $$1.addVertex($$0, $$3, $$5, $$7).setUv($$15, $$17).setColor($$8).setLight($$2);
         $$1.addVertex($$0, $$3, $$6, $$7).setUv($$15, $$18).setColor($$8).setLight($$2);
         $$1.addVertex($$0, $$4, $$6, $$7).setUv($$16, $$18).setColor($$8).setLight($$2);
         $$1.addVertex($$0, $$4, $$5, $$7).setUv($$16, $$17).setColor($$8).setLight($$2);
      }

      @Override
      public RenderType renderType(Font.DisplayMode $$0) {
         return ((PlayerSkinRenderCache.RenderInfo)this.skin.get()).glyphRenderTypes().select($$0);
      }

      @Override
      public RenderPipeline guiPipeline() {
         return ((PlayerSkinRenderCache.RenderInfo)this.skin.get()).glyphRenderTypes().guiPipeline();
      }

      @Override
      public GpuTextureView textureView() {
         return ((PlayerSkinRenderCache.RenderInfo)this.skin.get()).textureView();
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
