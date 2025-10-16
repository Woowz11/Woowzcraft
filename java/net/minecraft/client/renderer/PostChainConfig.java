package net.minecraft.client.renderer;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import java.lang.runtime.SwitchBootstraps;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;

public record PostChainConfig(Map<ResourceLocation, PostChainConfig.InternalTarget> internalTargets, List<PostChainConfig.Pass> passes) {
   public static final Codec<PostChainConfig> CODEC = RecordCodecBuilder.create(
      $$0 -> $$0.group(
               Codec.unboundedMap(ResourceLocation.CODEC, PostChainConfig.InternalTarget.CODEC)
                  .optionalFieldOf("targets", Map.of())
                  .forGetter(PostChainConfig::internalTargets),
               PostChainConfig.Pass.CODEC.listOf().optionalFieldOf("passes", List.of()).forGetter(PostChainConfig::passes)
            )
            .apply($$0, PostChainConfig::new)
   );

   public sealed interface Input permits PostChainConfig.TextureInput, PostChainConfig.TargetInput {
      Codec<PostChainConfig.Input> CODEC = Codec.xor(PostChainConfig.TextureInput.CODEC, PostChainConfig.TargetInput.CODEC)
         .xmap($$0 -> $$0.map(Function.identity(), Function.identity()), $$0 -> {
            Objects.requireNonNull($$0);
            int $$2 = 0;
            Either var10000;
            switch(SwitchBootstraps.typeSwitch<"typeSwitch",PostChainConfig.TextureInput,PostChainConfig.TargetInput>($$0, $$2)) {
               case 0:
                  PostChainConfig.TextureInput $$3 = (PostChainConfig.TextureInput)$$0;
                  var10000 = Either.left($$3);
                  break;
               case 1:
                  PostChainConfig.TargetInput $$4 = (PostChainConfig.TargetInput)$$0;
                  var10000 = Either.right($$4);
                  break;
               default:
                  throw new MatchException(null, null);
            }
   
            return var10000;
         });

      String samplerName();

      Set<ResourceLocation> referencedTargets();
   }

   public static record InternalTarget(Optional<Integer> width, Optional<Integer> height, boolean persistent, int clearColor) {
      public static final Codec<PostChainConfig.InternalTarget> CODEC = RecordCodecBuilder.create(
         $$0 -> $$0.group(
                  ExtraCodecs.POSITIVE_INT.optionalFieldOf("width").forGetter(PostChainConfig.InternalTarget::width),
                  ExtraCodecs.POSITIVE_INT.optionalFieldOf("height").forGetter(PostChainConfig.InternalTarget::height),
                  Codec.BOOL.optionalFieldOf("persistent", Boolean.valueOf(false)).forGetter(PostChainConfig.InternalTarget::persistent),
                  ExtraCodecs.ARGB_COLOR_CODEC.optionalFieldOf("clear_color", 0).forGetter(PostChainConfig.InternalTarget::clearColor)
               )
               .apply($$0, PostChainConfig.InternalTarget::new)
      );
   }

   public static record Pass(
      ResourceLocation vertexShaderId,
      ResourceLocation fragmentShaderId,
      List<PostChainConfig.Input> inputs,
      ResourceLocation outputTarget,
      Map<String, List<UniformValue>> uniforms
   ) {
      private static final Codec<List<PostChainConfig.Input>> INPUTS_CODEC = PostChainConfig.Input.CODEC.listOf().validate($$0 -> {
         Set<String> $$1 = new ObjectArraySet($$0.size());

         for(PostChainConfig.Input $$2 : $$0) {
            if (!$$1.add($$2.samplerName())) {
               return DataResult.error(() -> "Encountered repeated sampler name: " + $$2.samplerName());
            }
         }

         return DataResult.success($$0);
      });
      private static final Codec<Map<String, List<UniformValue>>> UNIFORM_BLOCKS_CODEC = Codec.unboundedMap(Codec.STRING, UniformValue.CODEC.listOf());
      public static final Codec<PostChainConfig.Pass> CODEC = RecordCodecBuilder.create(
         $$0 -> $$0.group(
                  ResourceLocation.CODEC.fieldOf("vertex_shader").forGetter(PostChainConfig.Pass::vertexShaderId),
                  ResourceLocation.CODEC.fieldOf("fragment_shader").forGetter(PostChainConfig.Pass::fragmentShaderId),
                  INPUTS_CODEC.optionalFieldOf("inputs", List.of()).forGetter(PostChainConfig.Pass::inputs),
                  ResourceLocation.CODEC.fieldOf("output").forGetter(PostChainConfig.Pass::outputTarget),
                  UNIFORM_BLOCKS_CODEC.optionalFieldOf("uniforms", Map.of()).forGetter(PostChainConfig.Pass::uniforms)
               )
               .apply($$0, PostChainConfig.Pass::new)
      );

      public Stream<ResourceLocation> referencedTargets() {
         Stream<ResourceLocation> $$0 = this.inputs.stream().flatMap($$0x -> $$0x.referencedTargets().stream());
         return Stream.concat($$0, Stream.of(this.outputTarget));
      }
   }

   public static record TargetInput(String samplerName, ResourceLocation targetId, boolean useDepthBuffer, boolean bilinear) implements PostChainConfig.Input {
      public static final Codec<PostChainConfig.TargetInput> CODEC = RecordCodecBuilder.create(
         $$0 -> $$0.group(
                  Codec.STRING.fieldOf("sampler_name").forGetter(PostChainConfig.TargetInput::samplerName),
                  ResourceLocation.CODEC.fieldOf("target").forGetter(PostChainConfig.TargetInput::targetId),
                  Codec.BOOL.optionalFieldOf("use_depth_buffer", Boolean.valueOf(false)).forGetter(PostChainConfig.TargetInput::useDepthBuffer),
                  Codec.BOOL.optionalFieldOf("bilinear", Boolean.valueOf(false)).forGetter(PostChainConfig.TargetInput::bilinear)
               )
               .apply($$0, PostChainConfig.TargetInput::new)
      );

      @Override
      public Set<ResourceLocation> referencedTargets() {
         return Set.of(this.targetId);
      }
   }

   public static record TextureInput(String samplerName, ResourceLocation location, int width, int height, boolean bilinear) implements PostChainConfig.Input {
      public static final Codec<PostChainConfig.TextureInput> CODEC = RecordCodecBuilder.create(
         $$0 -> $$0.group(
                  Codec.STRING.fieldOf("sampler_name").forGetter(PostChainConfig.TextureInput::samplerName),
                  ResourceLocation.CODEC.fieldOf("location").forGetter(PostChainConfig.TextureInput::location),
                  ExtraCodecs.POSITIVE_INT.fieldOf("width").forGetter(PostChainConfig.TextureInput::width),
                  ExtraCodecs.POSITIVE_INT.fieldOf("height").forGetter(PostChainConfig.TextureInput::height),
                  Codec.BOOL.optionalFieldOf("bilinear", Boolean.valueOf(false)).forGetter(PostChainConfig.TextureInput::bilinear)
               )
               .apply($$0, PostChainConfig.TextureInput::new)
      );

      @Override
      public Set<ResourceLocation> referencedTargets() {
         return Set.of();
      }
   }
}
