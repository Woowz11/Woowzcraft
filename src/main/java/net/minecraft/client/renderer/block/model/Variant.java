package net.minecraft.client.renderer.block.model;

import com.mojang.math.Quadrant;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.resources.ResourceLocation;

public record Variant(ResourceLocation modelLocation, Variant.SimpleModelState modelState) implements BlockModelPart.Unbaked {
   public static final MapCodec<Variant> MAP_CODEC = RecordCodecBuilder.mapCodec(
      $$0 -> $$0.group(
               ResourceLocation.CODEC.fieldOf("model").forGetter(Variant::modelLocation), Variant.SimpleModelState.MAP_CODEC.forGetter(Variant::modelState)
            )
            .apply($$0, Variant::new)
   );
   public static final Codec<Variant> CODEC = MAP_CODEC.codec();

   public Variant(ResourceLocation $$0) {
      this($$0, Variant.SimpleModelState.DEFAULT);
   }

   public Variant withXRot(Quadrant $$0) {
      return this.withState(this.modelState.withX($$0));
   }

   public Variant withYRot(Quadrant $$0) {
      return this.withState(this.modelState.withY($$0));
   }

   public Variant withUvLock(boolean $$0) {
      return this.withState(this.modelState.withUvLock($$0));
   }

   public Variant withModel(ResourceLocation $$0) {
      return new Variant($$0, this.modelState);
   }

   public Variant withState(Variant.SimpleModelState $$0) {
      return new Variant(this.modelLocation, $$0);
   }

   public Variant with(VariantMutator $$0) {
      return (Variant)$$0.apply(this);
   }

   @Override
   public BlockModelPart bake(ModelBaker $$0) {
      return SimpleModelWrapper.bake($$0, this.modelLocation, this.modelState.asModelState());
   }

   @Override
   public void resolveDependencies(ResolvableModel.Resolver $$0) {
      $$0.markDependency(this.modelLocation);
   }

   public static record SimpleModelState(Quadrant x, Quadrant y, boolean uvLock) {
      public static final MapCodec<Variant.SimpleModelState> MAP_CODEC = RecordCodecBuilder.mapCodec(
         $$0 -> $$0.group(
                  Quadrant.CODEC.optionalFieldOf("x", Quadrant.R0).forGetter(Variant.SimpleModelState::x),
                  Quadrant.CODEC.optionalFieldOf("y", Quadrant.R0).forGetter(Variant.SimpleModelState::y),
                  Codec.BOOL.optionalFieldOf("uvlock", Boolean.valueOf(false)).forGetter(Variant.SimpleModelState::uvLock)
               )
               .apply($$0, Variant.SimpleModelState::new)
      );
      public static final Variant.SimpleModelState DEFAULT = new Variant.SimpleModelState(Quadrant.R0, Quadrant.R0, false);

      public ModelState asModelState() {
         BlockModelRotation $$0 = BlockModelRotation.by(this.x, this.y);
         return (ModelState)(this.uvLock ? $$0.withUvLock() : $$0);
      }

      public Variant.SimpleModelState withX(Quadrant $$0) {
         return new Variant.SimpleModelState($$0, this.y, this.uvLock);
      }

      public Variant.SimpleModelState withY(Quadrant $$0) {
         return new Variant.SimpleModelState(this.x, $$0, this.uvLock);
      }

      public Variant.SimpleModelState withUvLock(boolean $$0) {
         return new Variant.SimpleModelState(this.x, this.y, $$0);
      }
   }
}
