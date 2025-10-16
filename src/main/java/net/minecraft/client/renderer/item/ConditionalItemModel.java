package net.minecraft.client.renderer.item;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.CacheSlot;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperties;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.client.renderer.item.properties.conditional.ItemModelPropertyTest;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.util.RegistryContextSwapper;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class ConditionalItemModel implements ItemModel {
   private final ItemModelPropertyTest property;
   private final ItemModel onTrue;
   private final ItemModel onFalse;

   public ConditionalItemModel(ItemModelPropertyTest $$0, ItemModel $$1, ItemModel $$2) {
      this.property = $$0;
      this.onTrue = $$1;
      this.onFalse = $$2;
   }

   @Override
   public void update(
      ItemStackRenderState $$0, ItemStack $$1, ItemModelResolver $$2, ItemDisplayContext $$3, @Nullable ClientLevel $$4, @Nullable ItemOwner $$5, int $$6
   ) {
      $$0.appendModelIdentityElement(this);
      (this.property.get($$1, $$4, $$5 == null ? null : $$5.asLivingEntity(), $$6, $$3) ? this.onTrue : this.onFalse)
         .update($$0, $$1, $$2, $$3, $$4, $$5, $$6);
   }

   public static record Unbaked(ConditionalItemModelProperty property, ItemModel.Unbaked onTrue, ItemModel.Unbaked onFalse) implements ItemModel.Unbaked {
      public static final MapCodec<ConditionalItemModel.Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(
         $$0 -> $$0.group(
                  ConditionalItemModelProperties.MAP_CODEC.forGetter(ConditionalItemModel.Unbaked::property),
                  ItemModels.CODEC.fieldOf("on_true").forGetter(ConditionalItemModel.Unbaked::onTrue),
                  ItemModels.CODEC.fieldOf("on_false").forGetter(ConditionalItemModel.Unbaked::onFalse)
               )
               .apply($$0, ConditionalItemModel.Unbaked::new)
      );

      @Override
      public MapCodec<ConditionalItemModel.Unbaked> type() {
         return MAP_CODEC;
      }

      @Override
      public ItemModel bake(ItemModel.BakingContext $$0) {
         return new ConditionalItemModel(this.adaptProperty(this.property, $$0.contextSwapper()), this.onTrue.bake($$0), this.onFalse.bake($$0));
      }

      private ItemModelPropertyTest adaptProperty(ConditionalItemModelProperty $$0, @Nullable RegistryContextSwapper $$1) {
         if ($$1 == null) {
            return $$0;
         } else {
            CacheSlot<ClientLevel, ItemModelPropertyTest> $$2 = new CacheSlot<>($$2x -> swapContext($$0, $$1, $$2x));
            return ($$2x, $$3, $$4, $$5, $$6) -> {
               ItemModelPropertyTest $$7 = (ItemModelPropertyTest)($$3 == null ? $$0 : $$2.compute($$3));
               return $$7.get($$2x, $$3, $$4, $$5, $$6);
            };
         }
      }

      private static <T extends ConditionalItemModelProperty> T swapContext(T $$0, RegistryContextSwapper $$1, ClientLevel $$2) {
         return (T)$$1.swapTo($$0.type().codec(), $$0, $$2.registryAccess()).result().orElse($$0);
      }

      @Override
      public void resolveDependencies(ResolvableModel.Resolver $$0) {
         this.onTrue.resolveDependencies($$0);
         this.onFalse.resolveDependencies($$0);
      }
   }
}
