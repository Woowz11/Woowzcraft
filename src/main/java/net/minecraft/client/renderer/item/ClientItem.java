package net.minecraft.client.renderer.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import javax.annotation.Nullable;
import net.minecraft.util.RegistryContextSwapper;

public record ClientItem(ItemModel.Unbaked model, ClientItem.Properties properties, @Nullable RegistryContextSwapper registrySwapper) {
   public static final Codec<ClientItem> CODEC = RecordCodecBuilder.create(
      $$0 -> $$0.group(ItemModels.CODEC.fieldOf("model").forGetter(ClientItem::model), ClientItem.Properties.MAP_CODEC.forGetter(ClientItem::properties))
            .apply($$0, ClientItem::new)
   );

   public ClientItem(ItemModel.Unbaked $$0, ClientItem.Properties $$1) {
      this($$0, $$1, null);
   }

   public ClientItem withRegistrySwapper(RegistryContextSwapper $$0) {
      return new ClientItem(this.model, this.properties, $$0);
   }

   public static record Properties(boolean handAnimationOnSwap, boolean oversizedInGui) {
      public static final ClientItem.Properties DEFAULT = new ClientItem.Properties(true, false);
      public static final MapCodec<ClientItem.Properties> MAP_CODEC = RecordCodecBuilder.mapCodec(
         $$0 -> $$0.group(
                  Codec.BOOL.optionalFieldOf("hand_animation_on_swap", Boolean.valueOf(true)).forGetter(ClientItem.Properties::handAnimationOnSwap),
                  Codec.BOOL.optionalFieldOf("oversized_in_gui", Boolean.valueOf(false)).forGetter(ClientItem.Properties::oversizedInGui)
               )
               .apply($$0, ClientItem.Properties::new)
      );
   }
}
