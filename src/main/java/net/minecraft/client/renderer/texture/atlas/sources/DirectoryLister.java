package net.minecraft.client.renderer.texture.atlas.sources;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

public record DirectoryLister(String sourcePath, String idPrefix) implements SpriteSource {
   public static final MapCodec<DirectoryLister> MAP_CODEC = RecordCodecBuilder.mapCodec(
      $$0 -> $$0.group(
               Codec.STRING.fieldOf("source").forGetter(DirectoryLister::sourcePath), Codec.STRING.fieldOf("prefix").forGetter(DirectoryLister::idPrefix)
            )
            .apply($$0, DirectoryLister::new)
   );

   @Override
   public void run(ResourceManager $$0, SpriteSource.Output $$1) {
      FileToIdConverter $$2 = new FileToIdConverter("textures/" + this.sourcePath, ".png");
      $$2.listMatchingResources($$0).forEach(($$2x, $$3) -> {
         ResourceLocation $$4 = $$2.fileToId($$2x).withPrefix(this.idPrefix);
         $$1.add($$4, $$3);
      });
   }

   @Override
   public MapCodec<DirectoryLister> codec() {
      return MAP_CODEC;
   }
}
