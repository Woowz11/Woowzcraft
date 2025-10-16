package net.minecraft.client.model.geom;

import net.minecraft.resources.ResourceLocation;

public record ModelLayerLocation(ResourceLocation model, String layer) {
   public String toString() {
      return this.model + "#" + this.layer;
   }
}
