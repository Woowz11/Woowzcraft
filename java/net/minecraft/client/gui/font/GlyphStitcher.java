package net.minecraft.client.gui.font;

import com.mojang.blaze3d.font.GlyphBitmap;
import com.mojang.blaze3d.font.GlyphInfo;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.gui.font.glyphs.BakedSheetGlyph;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;

public class GlyphStitcher implements AutoCloseable {
   private final TextureManager textureManager;
   private final ResourceLocation texturePrefix;
   private final List<FontTexture> textures = new ArrayList();

   public GlyphStitcher(TextureManager $$0, ResourceLocation $$1) {
      this.textureManager = $$0;
      this.texturePrefix = $$1;
   }

   public void reset() {
      int $$0 = this.textures.size();
      this.textures.clear();

      for(int $$1 = 0; $$1 < $$0; ++$$1) {
         this.textureManager.release(this.textureName($$1));
      }
   }

   public void close() {
      this.reset();
   }

   @Nullable
   public BakedSheetGlyph stitch(GlyphInfo $$0, GlyphBitmap $$1) {
      for(FontTexture $$2 : this.textures) {
         BakedSheetGlyph $$3 = $$2.add($$0, $$1);
         if ($$3 != null) {
            return $$3;
         }
      }

      int $$4 = this.textures.size();
      ResourceLocation $$5 = this.textureName($$4);
      boolean $$6 = $$1.isColored();
      GlyphRenderTypes $$7 = $$6 ? GlyphRenderTypes.createForColorTexture($$5) : GlyphRenderTypes.createForIntensityTexture($$5);
      FontTexture $$8 = new FontTexture($$5::toString, $$7, $$6);
      this.textures.add($$8);
      this.textureManager.register($$5, $$8);
      return $$8.add($$0, $$1);
   }

   private ResourceLocation textureName(int $$0) {
      return this.texturePrefix.withSuffix("/" + $$0);
   }
}
