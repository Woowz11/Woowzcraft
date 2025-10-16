package net.minecraft.client.renderer;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.resource.ResourceHandle;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;

public class LevelTargetBundle implements PostChain.TargetBundle {
   public static final ResourceLocation MAIN_TARGET_ID = PostChain.MAIN_TARGET_ID;
   public static final ResourceLocation TRANSLUCENT_TARGET_ID = ResourceLocation.withDefaultNamespace("translucent");
   public static final ResourceLocation ITEM_ENTITY_TARGET_ID = ResourceLocation.withDefaultNamespace("item_entity");
   public static final ResourceLocation PARTICLES_TARGET_ID = ResourceLocation.withDefaultNamespace("particles");
   public static final ResourceLocation WEATHER_TARGET_ID = ResourceLocation.withDefaultNamespace("weather");
   public static final ResourceLocation CLOUDS_TARGET_ID = ResourceLocation.withDefaultNamespace("clouds");
   public static final ResourceLocation ENTITY_OUTLINE_TARGET_ID = ResourceLocation.withDefaultNamespace("entity_outline");
   public static final Set<ResourceLocation> MAIN_TARGETS = Set.of(MAIN_TARGET_ID);
   public static final Set<ResourceLocation> OUTLINE_TARGETS = Set.of(MAIN_TARGET_ID, ENTITY_OUTLINE_TARGET_ID);
   public static final Set<ResourceLocation> SORTING_TARGETS = Set.of(
      MAIN_TARGET_ID, TRANSLUCENT_TARGET_ID, ITEM_ENTITY_TARGET_ID, PARTICLES_TARGET_ID, WEATHER_TARGET_ID, CLOUDS_TARGET_ID
   );
   public ResourceHandle<RenderTarget> main = ResourceHandle.invalid();
   @Nullable
   public ResourceHandle<RenderTarget> translucent;
   @Nullable
   public ResourceHandle<RenderTarget> itemEntity;
   @Nullable
   public ResourceHandle<RenderTarget> particles;
   @Nullable
   public ResourceHandle<RenderTarget> weather;
   @Nullable
   public ResourceHandle<RenderTarget> clouds;
   @Nullable
   public ResourceHandle<RenderTarget> entityOutline;

   @Override
   public void replace(ResourceLocation $$0, ResourceHandle<RenderTarget> $$1) {
      if ($$0.equals(MAIN_TARGET_ID)) {
         this.main = $$1;
      } else if ($$0.equals(TRANSLUCENT_TARGET_ID)) {
         this.translucent = $$1;
      } else if ($$0.equals(ITEM_ENTITY_TARGET_ID)) {
         this.itemEntity = $$1;
      } else if ($$0.equals(PARTICLES_TARGET_ID)) {
         this.particles = $$1;
      } else if ($$0.equals(WEATHER_TARGET_ID)) {
         this.weather = $$1;
      } else if ($$0.equals(CLOUDS_TARGET_ID)) {
         this.clouds = $$1;
      } else {
         if (!$$0.equals(ENTITY_OUTLINE_TARGET_ID)) {
            throw new IllegalArgumentException("No target with id " + $$0);
         }

         this.entityOutline = $$1;
      }
   }

   @Nullable
   @Override
   public ResourceHandle<RenderTarget> get(ResourceLocation $$0) {
      if ($$0.equals(MAIN_TARGET_ID)) {
         return this.main;
      } else if ($$0.equals(TRANSLUCENT_TARGET_ID)) {
         return this.translucent;
      } else if ($$0.equals(ITEM_ENTITY_TARGET_ID)) {
         return this.itemEntity;
      } else if ($$0.equals(PARTICLES_TARGET_ID)) {
         return this.particles;
      } else if ($$0.equals(WEATHER_TARGET_ID)) {
         return this.weather;
      } else if ($$0.equals(CLOUDS_TARGET_ID)) {
         return this.clouds;
      } else {
         return $$0.equals(ENTITY_OUTLINE_TARGET_ID) ? this.entityOutline : null;
      }
   }

   public void clear() {
      this.main = ResourceHandle.invalid();
      this.translucent = null;
      this.itemEntity = null;
      this.particles = null;
      this.weather = null;
      this.clouds = null;
      this.entityOutline = null;
   }
}
