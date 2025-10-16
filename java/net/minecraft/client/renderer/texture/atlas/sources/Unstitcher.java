package net.minecraft.client.renderer.texture.atlas.sources;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.atlas.SpriteResourceLoader;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import org.slf4j.Logger;

public record Unstitcher(ResourceLocation resource, List<Unstitcher.Region> regions, double xDivisor, double yDivisor) implements SpriteSource {
   static final Logger LOGGER = LogUtils.getLogger();
   public static final MapCodec<Unstitcher> MAP_CODEC = RecordCodecBuilder.mapCodec(
      $$0 -> $$0.group(
               ResourceLocation.CODEC.fieldOf("resource").forGetter(Unstitcher::resource),
               ExtraCodecs.nonEmptyList(Unstitcher.Region.CODEC.listOf()).fieldOf("regions").forGetter(Unstitcher::regions),
               Codec.DOUBLE.optionalFieldOf("divisor_x", Double.valueOf(1.0)).forGetter(Unstitcher::xDivisor),
               Codec.DOUBLE.optionalFieldOf("divisor_y", Double.valueOf(1.0)).forGetter(Unstitcher::yDivisor)
            )
            .apply($$0, Unstitcher::new)
   );

   @Override
   public void run(ResourceManager $$0, SpriteSource.Output $$1) {
      ResourceLocation $$2 = TEXTURE_ID_CONVERTER.idToFile(this.resource);
      Optional<Resource> $$3 = $$0.getResource($$2);
      if ($$3.isPresent()) {
         LazyLoadedImage $$4 = new LazyLoadedImage($$2, (Resource)$$3.get(), this.regions.size());

         for(Unstitcher.Region $$5 : this.regions) {
            $$1.add($$5.sprite, new Unstitcher.RegionInstance($$4, $$5, this.xDivisor, this.yDivisor));
         }
      } else {
         LOGGER.warn("Missing sprite: {}", $$2);
      }
   }

   @Override
   public MapCodec<Unstitcher> codec() {
      return MAP_CODEC;
   }

   public static record Region(ResourceLocation sprite, double x, double y, double width, double height) {
      final ResourceLocation sprite;
      final double x;
      final double y;
      final double width;
      final double height;
      public static final Codec<Unstitcher.Region> CODEC = RecordCodecBuilder.create(
         $$0 -> $$0.group(
                  ResourceLocation.CODEC.fieldOf("sprite").forGetter(Unstitcher.Region::sprite),
                  Codec.DOUBLE.fieldOf("x").forGetter(Unstitcher.Region::x),
                  Codec.DOUBLE.fieldOf("y").forGetter(Unstitcher.Region::y),
                  Codec.DOUBLE.fieldOf("width").forGetter(Unstitcher.Region::width),
                  Codec.DOUBLE.fieldOf("height").forGetter(Unstitcher.Region::height)
               )
               .apply($$0, Unstitcher.Region::new)
      );
   }

   static class RegionInstance implements SpriteSource.SpriteSupplier {
      private final LazyLoadedImage image;
      private final Unstitcher.Region region;
      private final double xDivisor;
      private final double yDivisor;

      RegionInstance(LazyLoadedImage $$0, Unstitcher.Region $$1, double $$2, double $$3) {
         this.image = $$0;
         this.region = $$1;
         this.xDivisor = $$2;
         this.yDivisor = $$3;
      }

      public SpriteContents apply(SpriteResourceLoader $$0) {
         try {
            NativeImage $$1 = this.image.get();
            double $$2 = (double)$$1.getWidth() / this.xDivisor;
            double $$3 = (double)$$1.getHeight() / this.yDivisor;
            int $$4 = Mth.floor(this.region.x * $$2);
            int $$5 = Mth.floor(this.region.y * $$3);
            int $$6 = Mth.floor(this.region.width * $$2);
            int $$7 = Mth.floor(this.region.height * $$3);
            NativeImage $$8 = new NativeImage(NativeImage.Format.RGBA, $$6, $$7, false);
            $$1.copyRect($$8, $$4, $$5, 0, 0, $$6, $$7, false, false);
            return new SpriteContents(this.region.sprite, new FrameSize($$6, $$7), $$8);
         } catch (Exception var16) {
            Unstitcher.LOGGER.error("Failed to unstitch region {}", this.region.sprite, var16);
         } finally {
            this.image.release();
         }

         return MissingTextureAtlasSprite.create();
      }

      @Override
      public void discard() {
         this.image.release();
      }
   }
}
