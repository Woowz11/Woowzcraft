package net.minecraft.client.renderer.texture;

import com.mojang.logging.LogUtils;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.Util;
import net.minecraft.client.renderer.texture.atlas.SpriteResourceLoader;
import net.minecraft.client.renderer.texture.atlas.SpriteSourceList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.Zone;
import org.slf4j.Logger;

public class SpriteLoader {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final ResourceLocation location;
   private final int maxSupportedTextureSize;
   private final int minWidth;
   private final int minHeight;

   public SpriteLoader(ResourceLocation $$0, int $$1, int $$2, int $$3) {
      this.location = $$0;
      this.maxSupportedTextureSize = $$1;
      this.minWidth = $$2;
      this.minHeight = $$3;
   }

   public static SpriteLoader create(TextureAtlas $$0) {
      return new SpriteLoader($$0.location(), $$0.maxSupportedTextureSize(), $$0.getWidth(), $$0.getHeight());
   }

   private SpriteLoader.Preparations stitch(List<SpriteContents> $$0, int $$1, Executor $$2) {
      SpriteLoader.Preparations var17;
      try (Zone $$3 = Profiler.get().zone((Supplier<String>)(() -> "stitch " + this.location))) {
         int $$4 = this.maxSupportedTextureSize;
         Stitcher<SpriteContents> $$5 = new Stitcher<>($$4, $$4, $$1);
         int $$6 = Integer.MAX_VALUE;
         int $$7 = 1 << $$1;

         for(SpriteContents $$8 : $$0) {
            $$6 = Math.min($$6, Math.min($$8.width(), $$8.height()));
            int $$9 = Math.min(Integer.lowestOneBit($$8.width()), Integer.lowestOneBit($$8.height()));
            if ($$9 < $$7) {
               LOGGER.warn("Texture {} with size {}x{} limits mip level from {} to {}", $$8.name(), $$8.width(), $$8.height(), Mth.log2($$7), Mth.log2($$9));
               $$7 = $$9;
            }

            $$5.registerSprite($$8);
         }

         int $$10 = Math.min($$6, $$7);
         int $$11 = Mth.log2($$10);
         int $$12;
         if ($$11 < $$1) {
            LOGGER.warn("{}: dropping miplevel from {} to {}, because of minimum power of two: {}", this.location, $$1, $$11, $$10);
            $$12 = $$11;
         } else {
            $$12 = $$1;
         }

         try {
            $$5.stitch();
         } catch (StitcherException var19) {
            CrashReport $$15 = CrashReport.forThrowable(var19, "Stitching");
            CrashReportCategory $$16 = $$15.addCategory("Stitcher");
            $$16.setDetail(
               "Sprites",
               var19.getAllSprites()
                  .stream()
                  .map($$0x -> String.format(Locale.ROOT, "%s[%dx%d]", $$0x.name(), $$0x.width(), $$0x.height()))
                  .collect(Collectors.joining(","))
            );
            $$16.setDetail("Max Texture Size", $$4);
            throw new ReportedException($$15);
         }

         int $$17 = Math.max($$5.getWidth(), this.minWidth);
         int $$18 = Math.max($$5.getHeight(), this.minHeight);
         Map<ResourceLocation, TextureAtlasSprite> $$19 = this.getStitchedSprites($$5, $$17, $$18);
         TextureAtlasSprite $$20 = (TextureAtlasSprite)$$19.get(MissingTextureAtlasSprite.getLocation());
         CompletableFuture<Void> $$21;
         if ($$12 > 0) {
            $$21 = CompletableFuture.runAsync(() -> $$19.values().forEach($$1xx -> $$1xx.contents().increaseMipLevel($$12)), $$2);
         } else {
            $$21 = CompletableFuture.completedFuture(null);
         }

         var17 = new SpriteLoader.Preparations($$17, $$18, $$12, $$20, $$19, $$21);
      }

      return var17;
   }

   private static CompletableFuture<List<SpriteContents>> runSpriteSuppliers(
      SpriteResourceLoader $$0, List<Function<SpriteResourceLoader, SpriteContents>> $$1, Executor $$2
   ) {
      List<CompletableFuture<SpriteContents>> $$3 = $$1.stream()
         .map($$2x -> CompletableFuture.supplyAsync(() -> (SpriteContents)$$2x.apply($$0), $$2))
         .toList();
      return Util.sequence($$3).thenApply($$0x -> $$0x.stream().filter(Objects::nonNull).toList());
   }

   public CompletableFuture<SpriteLoader.Preparations> loadAndStitch(
      ResourceManager $$0, ResourceLocation $$1, int $$2, Executor $$3, Set<MetadataSectionType<?>> $$4
   ) {
      SpriteResourceLoader $$5 = SpriteResourceLoader.create($$4);
      return CompletableFuture.supplyAsync(() -> SpriteSourceList.load($$0, $$1).list($$0), $$3)
         .thenCompose($$2x -> runSpriteSuppliers($$5, $$2x, $$3))
         .thenApply($$2x -> this.stitch($$2x, $$2, $$3));
   }

   private Map<ResourceLocation, TextureAtlasSprite> getStitchedSprites(Stitcher<SpriteContents> $$0, int $$1, int $$2) {
      Map<ResourceLocation, TextureAtlasSprite> $$3 = new HashMap();
      $$0.gatherSprites(($$3x, $$4, $$5) -> $$3.put($$3x.name(), new TextureAtlasSprite(this.location, $$3x, $$1, $$2, $$4, $$5)));
      return $$3;
   }

   public static record Preparations(
      int width,
      int height,
      int mipLevel,
      TextureAtlasSprite missing,
      Map<ResourceLocation, TextureAtlasSprite> regions,
      CompletableFuture<Void> readyForUpload
   ) {
      @Nullable
      public TextureAtlasSprite getSprite(ResourceLocation $$0) {
         return (TextureAtlasSprite)this.regions.get($$0);
      }
   }
}
