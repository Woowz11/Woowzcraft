package net.minecraft.client.renderer.texture.atlas;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceMetadata;
import net.minecraft.util.Mth;
import org.slf4j.Logger;

@FunctionalInterface
public interface SpriteResourceLoader {
   Logger LOGGER = LogUtils.getLogger();

   static SpriteResourceLoader create(Set<MetadataSectionType<?>> $$0) {
      return ($$1, $$2) -> {
         Optional<AnimationMetadataSection> $$4;
         List<MetadataSectionType.WithValue<?>> $$5;
         try {
            ResourceMetadata $$3 = $$2.metadata();
            $$4 = $$3.getSection(AnimationMetadataSection.TYPE);
            $$5 = $$3.getTypedSections($$0);
         } catch (Exception var10) {
            LOGGER.error("Unable to parse metadata from {}", $$1, var10);
            return null;
         }

         NativeImage $$10;
         try {
            InputStream $$9 = $$2.open();

            try {
               $$10 = NativeImage.read($$9);
            } catch (Throwable var11) {
               if ($$9 != null) {
                  try {
                     $$9.close();
                  } catch (Throwable var9) {
                     var11.addSuppressed(var9);
                  }
               }

               throw var11;
            }

            if ($$9 != null) {
               $$9.close();
            }
         } catch (IOException var12) {
            LOGGER.error("Using missing texture, unable to load {}", $$1, var12);
            return null;
         }

         FrameSize $$14;
         if ($$4.isPresent()) {
            $$14 = ((AnimationMetadataSection)$$4.get()).calculateFrameSize($$10.getWidth(), $$10.getHeight());
            if (!Mth.isMultipleOf($$10.getWidth(), $$14.width()) || !Mth.isMultipleOf($$10.getHeight(), $$14.height())) {
               LOGGER.error("Image {} size {},{} is not multiple of frame size {},{}", $$1, $$10.getWidth(), $$10.getHeight(), $$14.width(), $$14.height());
               $$10.close();
               return null;
            }
         } else {
            $$14 = new FrameSize($$10.getWidth(), $$10.getHeight());
         }

         return new SpriteContents($$1, $$14, $$10, $$4, $$5);
      };
   }

   @Nullable
   SpriteContents loadSprite(ResourceLocation var1, Resource var2);
}
