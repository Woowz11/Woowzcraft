package net.minecraft.client.renderer.item;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class CompositeModel implements ItemModel {
   private final List<ItemModel> models;

   public CompositeModel(List<ItemModel> $$0) {
      this.models = $$0;
   }

   @Override
   public void update(
      ItemStackRenderState $$0, ItemStack $$1, ItemModelResolver $$2, ItemDisplayContext $$3, @Nullable ClientLevel $$4, @Nullable ItemOwner $$5, int $$6
   ) {
      $$0.appendModelIdentityElement(this);
      $$0.ensureCapacity(this.models.size());

      for(ItemModel $$7 : this.models) {
         $$7.update($$0, $$1, $$2, $$3, $$4, $$5, $$6);
      }
   }

   public static record Unbaked(List<ItemModel.Unbaked> models) implements ItemModel.Unbaked {
      public static final MapCodec<CompositeModel.Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(
         $$0 -> $$0.group(ItemModels.CODEC.listOf().fieldOf("models").forGetter(CompositeModel.Unbaked::models)).apply($$0, CompositeModel.Unbaked::new)
      );

      @Override
      public MapCodec<CompositeModel.Unbaked> type() {
         return MAP_CODEC;
      }

      @Override
      public void resolveDependencies(ResolvableModel.Resolver $$0) {
         for(ItemModel.Unbaked $$1 : this.models) {
            $$1.resolveDependencies($$0);
         }
      }

      @Override
      public ItemModel bake(ItemModel.BakingContext $$0) {
         return new CompositeModel(this.models.stream().map($$1 -> $$1.bake($$0)).toList());
      }
   }
}
