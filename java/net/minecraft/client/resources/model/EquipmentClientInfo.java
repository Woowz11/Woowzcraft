package net.minecraft.client.resources.model;

import com.google.common.collect.ImmutableMap;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.function.UnaryOperator;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;

public record EquipmentClientInfo(Map<EquipmentClientInfo.LayerType, List<EquipmentClientInfo.Layer>> layers) {
   private static final Codec<List<EquipmentClientInfo.Layer>> LAYER_LIST_CODEC = ExtraCodecs.nonEmptyList(EquipmentClientInfo.Layer.CODEC.listOf());
   public static final Codec<EquipmentClientInfo> CODEC = RecordCodecBuilder.create(
      $$0 -> $$0.group(
               ExtraCodecs.nonEmptyMap(Codec.unboundedMap(EquipmentClientInfo.LayerType.CODEC, LAYER_LIST_CODEC))
                  .fieldOf("layers")
                  .forGetter(EquipmentClientInfo::layers)
            )
            .apply($$0, EquipmentClientInfo::new)
   );

   public static EquipmentClientInfo.Builder builder() {
      return new EquipmentClientInfo.Builder();
   }

   public List<EquipmentClientInfo.Layer> getLayers(EquipmentClientInfo.LayerType $$0) {
      return (List<EquipmentClientInfo.Layer>)this.layers.getOrDefault($$0, List.of());
   }

   public static class Builder {
      private final Map<EquipmentClientInfo.LayerType, List<EquipmentClientInfo.Layer>> layersByType = new EnumMap(EquipmentClientInfo.LayerType.class);

      Builder() {
      }

      public EquipmentClientInfo.Builder addHumanoidLayers(ResourceLocation $$0) {
         return this.addHumanoidLayers($$0, false);
      }

      public EquipmentClientInfo.Builder addHumanoidLayers(ResourceLocation $$0, boolean $$1) {
         this.addLayers(EquipmentClientInfo.LayerType.HUMANOID_LEGGINGS, EquipmentClientInfo.Layer.leatherDyeable($$0, $$1));
         this.addMainHumanoidLayer($$0, $$1);
         return this;
      }

      public EquipmentClientInfo.Builder addMainHumanoidLayer(ResourceLocation $$0, boolean $$1) {
         return this.addLayers(EquipmentClientInfo.LayerType.HUMANOID, EquipmentClientInfo.Layer.leatherDyeable($$0, $$1));
      }

      public EquipmentClientInfo.Builder addLayers(EquipmentClientInfo.LayerType $$0, EquipmentClientInfo.Layer... $$1) {
         Collections.addAll((Collection)this.layersByType.computeIfAbsent($$0, $$0x -> new ArrayList()), $$1);
         return this;
      }

      public EquipmentClientInfo build() {
         return new EquipmentClientInfo(
            (Map<EquipmentClientInfo.LayerType, List<EquipmentClientInfo.Layer>>)this.layersByType
               .entrySet()
               .stream()
               .collect(ImmutableMap.toImmutableMap(Entry::getKey, $$0 -> List.copyOf((Collection)$$0.getValue())))
         );
      }
   }

   public static record Dyeable(Optional<Integer> colorWhenUndyed) {
      public static final Codec<EquipmentClientInfo.Dyeable> CODEC = RecordCodecBuilder.create(
         $$0 -> $$0.group(ExtraCodecs.RGB_COLOR_CODEC.optionalFieldOf("color_when_undyed").forGetter(EquipmentClientInfo.Dyeable::colorWhenUndyed))
               .apply($$0, EquipmentClientInfo.Dyeable::new)
      );
   }

   public static record Layer(ResourceLocation textureId, Optional<EquipmentClientInfo.Dyeable> dyeable, boolean usePlayerTexture) {
      public static final Codec<EquipmentClientInfo.Layer> CODEC = RecordCodecBuilder.create(
         $$0 -> $$0.group(
                  ResourceLocation.CODEC.fieldOf("texture").forGetter(EquipmentClientInfo.Layer::textureId),
                  EquipmentClientInfo.Dyeable.CODEC.optionalFieldOf("dyeable").forGetter(EquipmentClientInfo.Layer::dyeable),
                  Codec.BOOL.optionalFieldOf("use_player_texture", Boolean.valueOf(false)).forGetter(EquipmentClientInfo.Layer::usePlayerTexture)
               )
               .apply($$0, EquipmentClientInfo.Layer::new)
      );

      public Layer(ResourceLocation $$0) {
         this($$0, Optional.empty(), false);
      }

      public static EquipmentClientInfo.Layer leatherDyeable(ResourceLocation $$0, boolean $$1) {
         return new EquipmentClientInfo.Layer($$0, $$1 ? Optional.of(new EquipmentClientInfo.Dyeable(Optional.of(-6265536))) : Optional.empty(), false);
      }

      public static EquipmentClientInfo.Layer onlyIfDyed(ResourceLocation $$0, boolean $$1) {
         return new EquipmentClientInfo.Layer($$0, $$1 ? Optional.of(new EquipmentClientInfo.Dyeable(Optional.empty())) : Optional.empty(), false);
      }

      public ResourceLocation getTextureLocation(EquipmentClientInfo.LayerType $$0) {
         return this.textureId.withPath((UnaryOperator<String>)($$1 -> "textures/entity/equipment/" + $$0.getSerializedName() + "/" + $$1 + ".png"));
      }
   }

   public static enum LayerType implements StringRepresentable {
      HUMANOID("humanoid"),
      HUMANOID_LEGGINGS("humanoid_leggings"),
      WINGS("wings"),
      WOLF_BODY("wolf_body"),
      HORSE_BODY("horse_body"),
      LLAMA_BODY("llama_body"),
      PIG_SADDLE("pig_saddle"),
      STRIDER_SADDLE("strider_saddle"),
      CAMEL_SADDLE("camel_saddle"),
      HORSE_SADDLE("horse_saddle"),
      DONKEY_SADDLE("donkey_saddle"),
      MULE_SADDLE("mule_saddle"),
      ZOMBIE_HORSE_SADDLE("zombie_horse_saddle"),
      SKELETON_HORSE_SADDLE("skeleton_horse_saddle"),
      HAPPY_GHAST_BODY("happy_ghast_body");

      public static final Codec<EquipmentClientInfo.LayerType> CODEC = StringRepresentable.fromEnum(EquipmentClientInfo.LayerType::values);
      private final String id;

      private LayerType(final String param3) {
         this.id = $$0;
      }

      @Override
      public String getSerializedName() {
         return this.id;
      }

      public String trimAssetPrefix() {
         return "trims/entity/" + this.id;
      }
   }
}
