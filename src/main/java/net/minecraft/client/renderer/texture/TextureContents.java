package net.minecraft.client.renderer.texture;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import javax.annotation.Nullable;
import net.minecraft.client.resources.metadata.texture.TextureMetadataSection;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

public record TextureContents(NativeImage image, @Nullable TextureMetadataSection metadata) implements Closeable {
   public static TextureContents load(ResourceManager $$0, ResourceLocation $$1) throws IOException {
      Resource $$2 = $$0.getResourceOrThrow($$1);
      InputStream $$3 = $$2.open();

      NativeImage $$4;
      try {
         $$4 = NativeImage.read($$3);
      } catch (Throwable var8) {
         if ($$3 != null) {
            try {
               $$3.close();
            } catch (Throwable var7) {
               var8.addSuppressed(var7);
            }
         }

         throw var8;
      }

      if ($$3 != null) {
         $$3.close();
      }

      TextureMetadataSection $$6 = (TextureMetadataSection)$$2.metadata().getSection(TextureMetadataSection.TYPE).orElse(null);
      return new TextureContents($$4, $$6);
   }

   public static TextureContents createMissing() {
      return new TextureContents(MissingTextureAtlasSprite.generateMissingImage(), null);
   }

   public boolean blur() {
      return this.metadata != null ? this.metadata.blur() : false;
   }

   public boolean clamp() {
      return this.metadata != null ? this.metadata.clamp() : false;
   }

   public void close() {
      this.image.close();
   }
}
