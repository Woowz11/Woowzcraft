package net.minecraft.client.renderer.item.properties.conditional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public record HasComponent(DataComponentType<?> componentType, boolean ignoreDefault) implements ConditionalItemModelProperty {
   public static final MapCodec<HasComponent> MAP_CODEC = RecordCodecBuilder.mapCodec(
      $$0 -> $$0.group(
               BuiltInRegistries.DATA_COMPONENT_TYPE.byNameCodec().fieldOf("component").forGetter(HasComponent::componentType),
               Codec.BOOL.optionalFieldOf("ignore_default", Boolean.valueOf(false)).forGetter(HasComponent::ignoreDefault)
            )
            .apply($$0, HasComponent::new)
   );

   @Override
   public boolean get(ItemStack $$0, @Nullable ClientLevel $$1, @Nullable LivingEntity $$2, int $$3, ItemDisplayContext $$4) {
      return this.ignoreDefault ? $$0.hasNonDefault(this.componentType) : $$0.has(this.componentType);
   }

   @Override
   public MapCodec<HasComponent> type() {
      return MAP_CODEC;
   }
}
