package net.minecraft.client.gui.render;

import com.mojang.blaze3d.textures.GpuTextureView;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;

public record TextureSetup(@Nullable GpuTextureView texure0, @Nullable GpuTextureView texure1, @Nullable GpuTextureView texure2) {
   private static final TextureSetup NO_TEXTURE_SETUP = new TextureSetup(null, null, null);
   private static int sortKeySeed;

   public static TextureSetup singleTexture(GpuTextureView $$0) {
      return new TextureSetup($$0, null, null);
   }

   public static TextureSetup singleTextureWithLightmap(GpuTextureView $$0) {
      return new TextureSetup($$0, null, Minecraft.getInstance().gameRenderer.lightTexture().getTextureView());
   }

   public static TextureSetup doubleTexture(GpuTextureView $$0, GpuTextureView $$1) {
      return new TextureSetup($$0, $$1, null);
   }

   public static TextureSetup noTexture() {
      return NO_TEXTURE_SETUP;
   }

   public int getSortKey() {
      return SharedConstants.DEBUG_SHUFFLE_UI_RENDERING_ORDER ? this.hashCode() * (sortKeySeed + 1) : this.hashCode();
   }

   public static void updateSortKeySeed() {
      sortKeySeed = Math.round(100000.0F * (float)Math.random());
   }
}
