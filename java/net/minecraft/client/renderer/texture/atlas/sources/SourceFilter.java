package net.minecraft.client.renderer.texture.atlas.sources;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.ResourceLocationPattern;

public record SourceFilter(ResourceLocationPattern filter) implements SpriteSource {
   public static final MapCodec<SourceFilter> MAP_CODEC = RecordCodecBuilder.mapCodec(
      $$0 -> $$0.group(ResourceLocationPattern.CODEC.fieldOf("pattern").forGetter(SourceFilter::filter)).apply($$0, SourceFilter::new)
   );

   @Override
   public void run(ResourceManager $$0, SpriteSource.Output $$1) {
      $$1.removeAll(this.filter.locationPredicate());
   }

   @Override
   public MapCodec<SourceFilter> codec() {
      return MAP_CODEC;
   }
}
