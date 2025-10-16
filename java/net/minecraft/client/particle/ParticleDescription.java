package net.minecraft.client.particle;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Streams;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;

public class ParticleDescription {
   private final List<ResourceLocation> textures;

   private ParticleDescription(List<ResourceLocation> $$0) {
      this.textures = $$0;
   }

   public List<ResourceLocation> getTextures() {
      return this.textures;
   }

   public static ParticleDescription fromJson(JsonObject $$0) {
      JsonArray $$1 = GsonHelper.getAsJsonArray($$0, "textures", null);
      if ($$1 == null) {
         return new ParticleDescription(List.of());
      } else {
         List<ResourceLocation> $$2 = (List)Streams.stream($$1)
            .map($$0x -> GsonHelper.convertToString($$0x, "texture"))
            .map(ResourceLocation::parse)
            .collect(ImmutableList.toImmutableList());
         return new ParticleDescription($$2);
      }
   }
}
