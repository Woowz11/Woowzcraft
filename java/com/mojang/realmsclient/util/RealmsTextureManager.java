package com.mojang.realmsclient.util;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Base64;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;

public class RealmsTextureManager {
   private static final Map<String, RealmsTextureManager.RealmsTexture> TEXTURES = Maps.newHashMap();
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final ResourceLocation TEMPLATE_ICON_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/presets/isles.png");

   public static ResourceLocation worldTemplate(String $$0, @Nullable String $$1) {
      return $$1 == null ? TEMPLATE_ICON_LOCATION : getTexture($$0, $$1);
   }

   private static ResourceLocation getTexture(String $$0, String $$1) {
      RealmsTextureManager.RealmsTexture $$2 = (RealmsTextureManager.RealmsTexture)TEXTURES.get($$0);
      if ($$2 != null && $$2.image().equals($$1)) {
         return $$2.textureId;
      } else {
         NativeImage $$3 = loadImage($$1);
         if ($$3 == null) {
            ResourceLocation $$4 = MissingTextureAtlasSprite.getLocation();
            TEXTURES.put($$0, new RealmsTextureManager.RealmsTexture($$1, $$4));
            return $$4;
         } else {
            ResourceLocation $$5 = ResourceLocation.fromNamespaceAndPath("realms", "dynamic/" + $$0);
            Minecraft.getInstance().getTextureManager().register($$5, new DynamicTexture($$5::toString, $$3));
            TEXTURES.put($$0, new RealmsTextureManager.RealmsTexture($$1, $$5));
            return $$5;
         }
      }
   }

   @Nullable
   private static NativeImage loadImage(String $$0) {
      byte[] $$1 = Base64.getDecoder().decode($$0);
      ByteBuffer $$2 = MemoryUtil.memAlloc($$1.length);

      try {
         return NativeImage.read($$2.put($$1).flip());
      } catch (IOException var7) {
         LOGGER.warn("Failed to load world image: {}", $$0, var7);
      } finally {
         MemoryUtil.memFree($$2);
      }

      return null;
   }

   public static record RealmsTexture(String image, ResourceLocation textureId) {
      final ResourceLocation textureId;
   }
}
