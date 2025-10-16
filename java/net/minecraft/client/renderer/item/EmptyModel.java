package net.minecraft.client.renderer.item;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class EmptyModel implements ItemModel {
   public static final ItemModel INSTANCE = new EmptyModel();

   @Override
   public void update(
      ItemStackRenderState $$0, ItemStack $$1, ItemModelResolver $$2, ItemDisplayContext $$3, @Nullable ClientLevel $$4, @Nullable ItemOwner $$5, int $$6
   ) {
      $$0.appendModelIdentityElement(this);
   }

   public static record Unbaked() implements ItemModel.Unbaked {
      public static final MapCodec<EmptyModel.Unbaked> MAP_CODEC = MapCodec.unit(EmptyModel.Unbaked::new);

      @Override
      public void resolveDependencies(ResolvableModel.Resolver $$0) {
      }

      @Override
      public ItemModel bake(ItemModel.BakingContext $$0) {
         return EmptyModel.INSTANCE;
      }

      @Override
      public MapCodec<EmptyModel.Unbaked> type() {
         return MAP_CODEC;
      }
   }
}
