package net.minecraft.client.data.models.blockstates;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.renderer.block.model.BlockModelDefinition;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.block.model.VariantMutator;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.Property;

public class MultiVariantGenerator implements BlockModelDefinitionGenerator {
   private final Block block;
   private final List<MultiVariantGenerator.Entry> entries;
   private final Set<Property<?>> seenProperties;

   MultiVariantGenerator(Block $$0, List<MultiVariantGenerator.Entry> $$1, Set<Property<?>> $$2) {
      this.block = $$0;
      this.entries = $$1;
      this.seenProperties = $$2;
   }

   static Set<Property<?>> validateAndExpandProperties(Set<Property<?>> $$0, Block $$1, PropertyDispatch<?> $$2) {
      List<Property<?>> $$3 = $$2.getDefinedProperties();
      $$3.forEach($$2x -> {
         if ($$1.getStateDefinition().getProperty($$2x.getName()) != $$2x) {
            throw new IllegalStateException("Property " + $$2x + " is not defined for block " + $$1);
         } else if ($$0.contains($$2x)) {
            throw new IllegalStateException("Values of property " + $$2x + " already defined for block " + $$1);
         }
      });
      Set<Property<?>> $$4 = new HashSet($$0);
      $$4.addAll($$3);
      return $$4;
   }

   public MultiVariantGenerator with(PropertyDispatch<VariantMutator> $$0) {
      Set<Property<?>> $$1 = validateAndExpandProperties(this.seenProperties, this.block, $$0);
      List<MultiVariantGenerator.Entry> $$2 = this.entries.stream().flatMap($$1x -> $$1x.apply($$0)).toList();
      return new MultiVariantGenerator(this.block, $$2, $$1);
   }

   public MultiVariantGenerator with(VariantMutator $$0) {
      List<MultiVariantGenerator.Entry> $$1 = this.entries.stream().flatMap($$1x -> $$1x.apply($$0)).toList();
      return new MultiVariantGenerator(this.block, $$1, this.seenProperties);
   }

   @Override
   public BlockModelDefinition create() {
      Map<String, BlockStateModel.Unbaked> $$0 = new HashMap();

      for(MultiVariantGenerator.Entry $$1 : this.entries) {
         $$0.put($$1.properties.getKey(), $$1.variant.toUnbaked());
      }

      return new BlockModelDefinition(Optional.of(new BlockModelDefinition.SimpleModelSelectors($$0)), Optional.empty());
   }

   @Override
   public Block block() {
      return this.block;
   }

   public static MultiVariantGenerator.Empty dispatch(Block $$0) {
      return new MultiVariantGenerator.Empty($$0);
   }

   public static MultiVariantGenerator dispatch(Block $$0, MultiVariant $$1) {
      return new MultiVariantGenerator($$0, List.of(new MultiVariantGenerator.Entry(PropertyValueList.EMPTY, $$1)), Set.of());
   }

   public static class Empty {
      private final Block block;

      public Empty(Block $$0) {
         this.block = $$0;
      }

      public MultiVariantGenerator with(PropertyDispatch<MultiVariant> $$0) {
         Set<Property<?>> $$1 = MultiVariantGenerator.validateAndExpandProperties(Set.of(), this.block, $$0);
         List<MultiVariantGenerator.Entry> $$2 = $$0.getEntries()
            .entrySet()
            .stream()
            .map($$0x -> new MultiVariantGenerator.Entry((PropertyValueList)$$0x.getKey(), (MultiVariant)$$0x.getValue()))
            .toList();
         return new MultiVariantGenerator(this.block, $$2, $$1);
      }
   }

   static record Entry(PropertyValueList properties, MultiVariant variant) {
      final PropertyValueList properties;
      final MultiVariant variant;

      public Stream<MultiVariantGenerator.Entry> apply(PropertyDispatch<VariantMutator> $$0) {
         return $$0.getEntries().entrySet().stream().map($$0x -> {
            PropertyValueList $$1 = this.properties.extend((PropertyValueList)$$0x.getKey());
            MultiVariant $$2 = this.variant.with((VariantMutator)$$0x.getValue());
            return new MultiVariantGenerator.Entry($$1, $$2);
         });
      }

      public Stream<MultiVariantGenerator.Entry> apply(VariantMutator $$0) {
         return Stream.of(new MultiVariantGenerator.Entry(this.properties, this.variant.with($$0)));
      }
   }
}
