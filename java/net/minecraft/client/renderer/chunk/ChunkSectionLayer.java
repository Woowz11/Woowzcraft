package net.minecraft.client.renderer.chunk;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureManager;

public enum ChunkSectionLayer {
   SOLID(RenderPipelines.SOLID, 4194304, true, false),
   CUTOUT_MIPPED(RenderPipelines.CUTOUT_MIPPED, 4194304, true, false),
   CUTOUT(RenderPipelines.CUTOUT, 786432, false, false),
   TRANSLUCENT(RenderPipelines.TRANSLUCENT, 786432, true, true),
   TRIPWIRE(RenderPipelines.TRIPWIRE, 1536, true, true);

   private final RenderPipeline pipeline;
   private final int bufferSize;
   private final boolean useMipmaps;
   private final boolean sortOnUpload;
   private final String label;

   private ChunkSectionLayer(final RenderPipeline param3, final int param4, final boolean param5, final boolean param6) {
      this.pipeline = $$0;
      this.bufferSize = $$1;
      this.useMipmaps = $$2;
      this.sortOnUpload = $$3;
      this.label = this.toString().toLowerCase(Locale.ROOT);
   }

   public RenderPipeline pipeline() {
      return this.pipeline;
   }

   public int bufferSize() {
      return this.bufferSize;
   }

   public String label() {
      return this.label;
   }

   public boolean sortOnUpload() {
      return this.sortOnUpload;
   }

   public GpuTextureView textureView() {
      TextureManager $$0 = Minecraft.getInstance().getTextureManager();
      AbstractTexture $$1 = $$0.getTexture(TextureAtlas.LOCATION_BLOCKS);
      $$1.setUseMipmaps(this.useMipmaps);
      return $$1.getTextureView();
   }
}
