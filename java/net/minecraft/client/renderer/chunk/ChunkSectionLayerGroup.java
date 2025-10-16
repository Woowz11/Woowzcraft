package net.minecraft.client.renderer.chunk;

import com.mojang.blaze3d.pipeline.RenderTarget;
import java.util.Locale;
import net.minecraft.client.Minecraft;

public enum ChunkSectionLayerGroup {
   OPAQUE(ChunkSectionLayer.SOLID, ChunkSectionLayer.CUTOUT_MIPPED, ChunkSectionLayer.CUTOUT),
   TRANSLUCENT(ChunkSectionLayer.TRANSLUCENT),
   TRIPWIRE(ChunkSectionLayer.TRIPWIRE);

   private final String label;
   private final ChunkSectionLayer[] layers;

   private ChunkSectionLayerGroup(final ChunkSectionLayer... param3) {
      this.layers = $$0;
      this.label = this.toString().toLowerCase(Locale.ROOT);
   }

   public String label() {
      return this.label;
   }

   public ChunkSectionLayer[] layers() {
      return this.layers;
   }

   public RenderTarget outputTarget() {
      Minecraft $$0 = Minecraft.getInstance();

      RenderTarget $$1 = switch(this.ordinal()) {
         case 1 -> $$0.levelRenderer.getTranslucentTarget();
         case 2 -> $$0.levelRenderer.getWeatherTarget();
         default -> $$0.getMainRenderTarget();
      };
      return $$1 != null ? $$1 : $$0.getMainRenderTarget();
   }
}
