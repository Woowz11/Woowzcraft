package net.minecraft.client.resources.metadata.animation;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import java.util.Optional;
import net.minecraft.util.ExtraCodecs;

public record AnimationFrame(int index, Optional<Integer> time) {
   public static final Codec<AnimationFrame> FULL_CODEC = RecordCodecBuilder.create(
      $$0 -> $$0.group(
               ExtraCodecs.NON_NEGATIVE_INT.fieldOf("index").forGetter(AnimationFrame::index),
               ExtraCodecs.POSITIVE_INT.optionalFieldOf("time").forGetter(AnimationFrame::time)
            )
            .apply($$0, AnimationFrame::new)
   );
   public static final Codec<AnimationFrame> CODEC = Codec.either(ExtraCodecs.NON_NEGATIVE_INT, FULL_CODEC)
      .xmap($$0 -> $$0.map(AnimationFrame::new, $$0x -> $$0x), $$0 -> $$0.time.isPresent() ? Either.right($$0) : Either.left($$0.index));

   public AnimationFrame(int $$0) {
      this($$0, Optional.empty());
   }

   public int timeOr(int $$0) {
      return this.time.orElse($$0);
   }
}
