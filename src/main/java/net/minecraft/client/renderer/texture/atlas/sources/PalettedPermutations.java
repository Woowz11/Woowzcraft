package net.minecraft.client.renderer.texture.atlas.sources;

import com.google.common.base.Suppliers;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.function.IntUnaryOperator;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.atlas.SpriteResourceLoader;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.ARGB;
import org.slf4j.Logger;

public record PalettedPermutations(List<ResourceLocation> textures, ResourceLocation paletteKey, Map<String, ResourceLocation> permutations, String separator)
   implements SpriteSource {
   static final Logger LOGGER = LogUtils.getLogger();
   public static final String DEFAULT_SEPARATOR = "_";
   public static final MapCodec<PalettedPermutations> MAP_CODEC = RecordCodecBuilder.mapCodec(
      $$0 -> $$0.group(
               Codec.list(ResourceLocation.CODEC).fieldOf("textures").forGetter(PalettedPermutations::textures),
               ResourceLocation.CODEC.fieldOf("palette_key").forGetter(PalettedPermutations::paletteKey),
               Codec.unboundedMap(Codec.STRING, ResourceLocation.CODEC).fieldOf("permutations").forGetter(PalettedPermutations::permutations),
               Codec.STRING.optionalFieldOf("separator", "_").forGetter(PalettedPermutations::separator)
            )
            .apply($$0, PalettedPermutations::new)
   );

   public PalettedPermutations(List<ResourceLocation> $$0, ResourceLocation $$1, Map<String, ResourceLocation> $$2) {
      this($$0, $$1, $$2, "_");
   }

   @Override
   public void run(ResourceManager $$0, SpriteSource.Output $$1) {
      Supplier<int[]> $$2 = Suppliers.memoize(() -> loadPaletteEntryFromImage($$0, this.paletteKey));
      Map<String, Supplier<IntUnaryOperator>> $$3 = new HashMap();
      this.permutations
         .forEach(($$3x, $$4x) -> $$3.put($$3x, Suppliers.memoize(() -> createPaletteMapping((int[])$$2.get(), loadPaletteEntryFromImage($$0, $$4x)))));

      for(ResourceLocation $$4 : this.textures) {
         ResourceLocation $$5 = TEXTURE_ID_CONVERTER.idToFile($$4);
         Optional<Resource> $$6 = $$0.getResource($$5);
         if ($$6.isEmpty()) {
            LOGGER.warn("Unable to find texture {}", $$5);
         } else {
            LazyLoadedImage $$7 = new LazyLoadedImage($$5, (Resource)$$6.get(), $$3.size());

            for(Entry<String, Supplier<IntUnaryOperator>> $$8 : $$3.entrySet()) {
               ResourceLocation $$9 = $$4.withSuffix(this.separator + (String)$$8.getKey());
               $$1.add($$9, new PalettedPermutations.PalettedSpriteSupplier($$7, (Supplier<IntUnaryOperator>)$$8.getValue(), $$9));
            }
         }
      }
   }

   private static IntUnaryOperator createPaletteMapping(int[] $$0, int[] $$1) {
      if ($$1.length != $$0.length) {
         LOGGER.warn("Palette mapping has different sizes: {} and {}", $$0.length, $$1.length);
         throw new IllegalArgumentException();
      } else {
         Int2IntMap $$2 = new Int2IntOpenHashMap($$1.length);

         for(int $$3 = 0; $$3 < $$0.length; ++$$3) {
            int $$4 = $$0[$$3];
            if (ARGB.alpha($$4) != 0) {
               $$2.put(ARGB.transparent($$4), $$1[$$3]);
            }
         }

         return $$1x -> {
            int $$2xx = ARGB.alpha($$1x);
            if ($$2xx == 0) {
               return $$1x;
            } else {
               int $$3xx = ARGB.transparent($$1x);
               int $$4xx = $$2.getOrDefault($$3xx, ARGB.opaque($$3xx));
               int $$5 = ARGB.alpha($$4xx);
               return ARGB.color($$2xx * $$5 / 255, $$4xx);
            }
         };
      }
   }

   private static int[] loadPaletteEntryFromImage(ResourceManager $$0, ResourceLocation $$1) {
      Optional<Resource> $$2 = $$0.getResource(TEXTURE_ID_CONVERTER.idToFile($$1));
      if ($$2.isEmpty()) {
         LOGGER.error("Failed to load palette image {}", $$1);
         throw new IllegalArgumentException();
      } else {
         try {
            InputStream $$3 = ((Resource)$$2.get()).open();

            int[] var5;
            try (NativeImage $$4 = NativeImage.read($$3)) {
               var5 = $$4.getPixels();
            } catch (Throwable var10) {
               if ($$3 != null) {
                  try {
                     $$3.close();
                  } catch (Throwable var7) {
                     var10.addSuppressed(var7);
                  }
               }

               throw var10;
            }

            if ($$3 != null) {
               $$3.close();
            }

            return var5;
         } catch (Exception var11) {
            LOGGER.error("Couldn't load texture {}", $$1, var11);
            throw new IllegalArgumentException();
         }
      }
   }

   @Override
   public MapCodec<PalettedPermutations> codec() {
      return MAP_CODEC;
   }

   static record PalettedSpriteSupplier(LazyLoadedImage baseImage, Supplier<IntUnaryOperator> palette, ResourceLocation permutationLocation)
      implements SpriteSource.SpriteSupplier {
      @Nullable
      public SpriteContents apply(SpriteResourceLoader $$0) {
         Object var3;
         try {
            NativeImage $$1 = this.baseImage.get().mappedCopy((IntUnaryOperator)this.palette.get());
            return new SpriteContents(this.permutationLocation, new FrameSize($$1.getWidth(), $$1.getHeight()), $$1);
         } catch (IllegalArgumentException | IOException var7) {
            PalettedPermutations.LOGGER.error("unable to apply palette to {}", this.permutationLocation, var7);
            var3 = null;
         } finally {
            this.baseImage.release();
         }

         return (SpriteContents)var3;
      }

      @Override
      public void discard() {
         this.baseImage.release();
      }
   }
}
