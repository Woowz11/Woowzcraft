package net.minecraft.client.resources.model;

import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Comparator;
import java.util.Objects;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.resources.ResourceLocation;

public class Material {
   public static final Comparator<Material> COMPARATOR = Comparator.comparing(Material::atlasLocation).thenComparing(Material::texture);
   private final ResourceLocation atlasLocation;
   private final ResourceLocation texture;
   @Nullable
   private RenderType renderType;

   public Material(ResourceLocation $$0, ResourceLocation $$1) {
      this.atlasLocation = $$0;
      this.texture = $$1;
   }

   public ResourceLocation atlasLocation() {
      return this.atlasLocation;
   }

   public ResourceLocation texture() {
      return this.texture;
   }

   public RenderType renderType(Function<ResourceLocation, RenderType> $$0) {
      if (this.renderType == null) {
         this.renderType = (RenderType)$$0.apply(this.atlasLocation);
      }

      return this.renderType;
   }

   public VertexConsumer buffer(MaterialSet $$0, MultiBufferSource $$1, Function<ResourceLocation, RenderType> $$2) {
      return $$0.get(this).wrap($$1.getBuffer(this.renderType($$2)));
   }

   public VertexConsumer buffer(MaterialSet $$0, MultiBufferSource $$1, Function<ResourceLocation, RenderType> $$2, boolean $$3, boolean $$4) {
      return $$0.get(this).wrap(ItemRenderer.getFoilBuffer($$1, this.renderType($$2), $$3, $$4));
   }

   public boolean equals(Object $$0) {
      if (this == $$0) {
         return true;
      } else if ($$0 != null && this.getClass() == $$0.getClass()) {
         Material $$1 = (Material)$$0;
         return this.atlasLocation.equals($$1.atlasLocation) && this.texture.equals($$1.texture);
      } else {
         return false;
      }
   }

   public int hashCode() {
      return Objects.hash(new Object[]{this.atlasLocation, this.texture});
   }

   public String toString() {
      return "Material{atlasLocation=" + this.atlasLocation + ", texture=" + this.texture + "}";
   }
}
