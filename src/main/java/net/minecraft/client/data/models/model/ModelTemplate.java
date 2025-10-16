package net.minecraft.client.data.models.model;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Streams;
import com.google.gson.JsonObject;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class ModelTemplate {
   private final Optional<ResourceLocation> model;
   private final Set<TextureSlot> requiredSlots;
   private final Optional<String> suffix;

   public ModelTemplate(Optional<ResourceLocation> $$0, Optional<String> $$1, TextureSlot... $$2) {
      this.model = $$0;
      this.suffix = $$1;
      this.requiredSlots = ImmutableSet.copyOf($$2);
   }

   public ResourceLocation getDefaultModelLocation(Block $$0) {
      return ModelLocationUtils.getModelLocation($$0, (String)this.suffix.orElse(""));
   }

   public ResourceLocation create(Block $$0, TextureMapping $$1, BiConsumer<ResourceLocation, ModelInstance> $$2) {
      return this.create(ModelLocationUtils.getModelLocation($$0, (String)this.suffix.orElse("")), $$1, $$2);
   }

   public ResourceLocation createWithSuffix(Block $$0, String $$1, TextureMapping $$2, BiConsumer<ResourceLocation, ModelInstance> $$3) {
      return this.create(ModelLocationUtils.getModelLocation($$0, $$1 + (String)this.suffix.orElse("")), $$2, $$3);
   }

   public ResourceLocation createWithOverride(Block $$0, String $$1, TextureMapping $$2, BiConsumer<ResourceLocation, ModelInstance> $$3) {
      return this.create(ModelLocationUtils.getModelLocation($$0, $$1), $$2, $$3);
   }

   public ResourceLocation create(Item $$0, TextureMapping $$1, BiConsumer<ResourceLocation, ModelInstance> $$2) {
      return this.create(ModelLocationUtils.getModelLocation($$0, (String)this.suffix.orElse("")), $$1, $$2);
   }

   public ResourceLocation create(ResourceLocation $$0, TextureMapping $$1, BiConsumer<ResourceLocation, ModelInstance> $$2) {
      Map<TextureSlot, ResourceLocation> $$3 = this.createMap($$1);
      $$2.accept($$0, (ModelInstance)() -> {
         JsonObject $$1xx = new JsonObject();
         this.model.ifPresent($$1xx -> $$1x.addProperty("parent", $$1xx.toString()));
         if (!$$3.isEmpty()) {
            JsonObject $$2xx = new JsonObject();
            $$3.forEach(($$1xx, $$2xx) -> $$2x.addProperty($$1xx.getId(), $$2xx.toString()));
            $$1xx.add("textures", $$2xx);
         }

         return $$1xx;
      });
      return $$0;
   }

   private Map<TextureSlot, ResourceLocation> createMap(TextureMapping $$0) {
      return (Map<TextureSlot, ResourceLocation>)Streams.concat(this.requiredSlots.stream(), $$0.getForced())
         .collect(ImmutableMap.toImmutableMap(Function.identity(), $$0::get));
   }
}
