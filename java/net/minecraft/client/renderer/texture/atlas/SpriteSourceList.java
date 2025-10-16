package net.minecraft.client.renderer.texture.atlas;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import com.google.gson.JsonElement;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.JsonOps;
import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.StrictJsonParser;
import org.slf4j.Logger;

public class SpriteSourceList {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final FileToIdConverter ATLAS_INFO_CONVERTER = new FileToIdConverter("atlases", ".json");
   private final List<SpriteSource> sources;

   private SpriteSourceList(List<SpriteSource> $$0) {
      this.sources = $$0;
   }

   public List<Function<SpriteResourceLoader, SpriteContents>> list(ResourceManager $$0) {
      final Map<ResourceLocation, SpriteSource.SpriteSupplier> $$1 = new HashMap();
      SpriteSource.Output $$2 = new SpriteSource.Output(this) {
         @Override
         public void add(ResourceLocation $$0, SpriteSource.SpriteSupplier $$1x) {
            SpriteSource.SpriteSupplier $$2 = (SpriteSource.SpriteSupplier)$$1.put($$0, $$1);
            if ($$2 != null) {
               $$2.discard();
            }
         }

         @Override
         public void removeAll(Predicate<ResourceLocation> $$0) {
            Iterator<Entry<ResourceLocation, SpriteSource.SpriteSupplier>> $$1x = $$1.entrySet().iterator();

            while($$1x.hasNext()) {
               Entry<ResourceLocation, SpriteSource.SpriteSupplier> $$2 = (Entry)$$1x.next();
               if ($$0.test((ResourceLocation)$$2.getKey())) {
                  ((SpriteSource.SpriteSupplier)$$2.getValue()).discard();
                  $$1x.remove();
               }
            }
         }
      };
      this.sources.forEach($$2x -> $$2x.run($$0, $$2));
      Builder<Function<SpriteResourceLoader, SpriteContents>> $$3 = ImmutableList.builder();
      $$3.add((Function)$$0x -> MissingTextureAtlasSprite.create());
      $$3.addAll($$1.values());
      return $$3.build();
   }

   public static SpriteSourceList load(ResourceManager $$0, ResourceLocation $$1) {
      ResourceLocation $$2 = ATLAS_INFO_CONVERTER.idToFile($$1);
      List<SpriteSource> $$3 = new ArrayList();

      for(Resource $$4 : $$0.getResourceStack($$2)) {
         try {
            BufferedReader $$5 = $$4.openAsReader();

            try {
               Dynamic<JsonElement> $$6 = new Dynamic<>(JsonOps.INSTANCE, StrictJsonParser.parse($$5));
               $$3.addAll((Collection)SpriteSources.FILE_CODEC.parse($$6).getOrThrow());
            } catch (Throwable var10) {
               if ($$5 != null) {
                  try {
                     $$5.close();
                  } catch (Throwable var9) {
                     var10.addSuppressed(var9);
                  }
               }

               throw var10;
            }

            if ($$5 != null) {
               $$5.close();
            }
         } catch (Exception var11) {
            LOGGER.error("Failed to parse atlas definition {} in pack {}", $$2, $$4.sourcePackId(), var11);
         }
      }

      return new SpriteSourceList($$3);
   }
}
