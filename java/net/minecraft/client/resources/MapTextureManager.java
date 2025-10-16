package net.minecraft.client.resources;

import com.mojang.blaze3d.platform.NativeImage;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

public class MapTextureManager implements AutoCloseable {
   private final Int2ObjectMap<MapTextureManager.MapInstance> maps = new Int2ObjectOpenHashMap<>();
   final TextureManager textureManager;

   public MapTextureManager(TextureManager $$0) {
      this.textureManager = $$0;
   }

   public void update(MapId $$0, MapItemSavedData $$1) {
      this.getOrCreateMapInstance($$0, $$1).forceUpload();
   }

   public ResourceLocation prepareMapTexture(MapId $$0, MapItemSavedData $$1) {
      MapTextureManager.MapInstance $$2 = this.getOrCreateMapInstance($$0, $$1);
      $$2.updateTextureIfNeeded();
      return $$2.location;
   }

   public void resetData() {
      for(MapTextureManager.MapInstance $$0 : this.maps.values()) {
         $$0.close();
      }

      this.maps.clear();
   }

   private MapTextureManager.MapInstance getOrCreateMapInstance(MapId $$0, MapItemSavedData $$1) {
      return this.maps.compute($$0.id(), ($$1x, $$2) -> {
         if ($$2 == null) {
            return new MapTextureManager.MapInstance(this, $$1x, $$1);
         } else {
            $$2.replaceMapData($$1);
            return $$2;
         }
      });
   }

   public void close() {
      this.resetData();
   }

   class MapInstance implements AutoCloseable {
      private MapItemSavedData data;
      private final DynamicTexture texture;
      private boolean requiresUpload = true;
      final ResourceLocation location;

      MapInstance(final MapTextureManager param1, final int param2, final MapItemSavedData param3) {
         this.data = $$1;
         this.texture = new DynamicTexture(() -> "Map " + $$0, 128, 128, true);
         this.location = ResourceLocation.withDefaultNamespace("map/" + $$0);
         var1.textureManager.register(this.location, this.texture);
      }

      void replaceMapData(MapItemSavedData $$0) {
         boolean $$1 = this.data != $$0;
         this.data = $$0;
         this.requiresUpload |= $$1;
      }

      public void forceUpload() {
         this.requiresUpload = true;
      }

      void updateTextureIfNeeded() {
         if (this.requiresUpload) {
            NativeImage $$0 = this.texture.getPixels();
            if ($$0 != null) {
               for(int $$1 = 0; $$1 < 128; ++$$1) {
                  for(int $$2 = 0; $$2 < 128; ++$$2) {
                     int $$3 = $$2 + $$1 * 128;
                     $$0.setPixel($$2, $$1, MapColor.getColorFromPackedId(this.data.colors[$$3]));
                  }
               }
            }

            this.texture.upload();
            this.requiresUpload = false;
         }
      }

      public void close() {
         this.texture.close();
      }
   }
}
