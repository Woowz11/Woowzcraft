package net.minecraft.client.renderer.feature;

import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.OutlineBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.resources.model.AtlasManager;

public class FeatureRenderDispatcher implements AutoCloseable {
   private final SubmitNodeStorage submitNodeStorage;
   private final BlockRenderDispatcher blockRenderDispatcher;
   private final MultiBufferSource.BufferSource bufferSource;
   private final AtlasManager atlasManager;
   private final OutlineBufferSource outlineBufferSource;
   private final MultiBufferSource.BufferSource crumblingBufferSource;
   private final Font font;
   private final ShadowFeatureRenderer shadowFeatureRenderer = new ShadowFeatureRenderer();
   private final FlameFeatureRenderer flameFeatureRenderer = new FlameFeatureRenderer();
   private final ModelFeatureRenderer modelFeatureRenderer = new ModelFeatureRenderer();
   private final ModelPartFeatureRenderer modelPartFeatureRenderer = new ModelPartFeatureRenderer();
   private final NameTagFeatureRenderer nameTagFeatureRenderer = new NameTagFeatureRenderer();
   private final TextFeatureRenderer textFeatureRenderer = new TextFeatureRenderer();
   private final HitboxFeatureRenderer hitboxFeatureRenderer = new HitboxFeatureRenderer();
   private final LeashFeatureRenderer leashFeatureRenderer = new LeashFeatureRenderer();
   private final ItemFeatureRenderer itemFeatureRenderer = new ItemFeatureRenderer();
   private final CustomFeatureRenderer customFeatureRenderer = new CustomFeatureRenderer();
   private final BlockFeatureRenderer blockFeatureRenderer = new BlockFeatureRenderer();
   private final ParticleFeatureRenderer particleFeatureRenderer = new ParticleFeatureRenderer();

   public FeatureRenderDispatcher(
      SubmitNodeStorage $$0,
      BlockRenderDispatcher $$1,
      MultiBufferSource.BufferSource $$2,
      AtlasManager $$3,
      OutlineBufferSource $$4,
      MultiBufferSource.BufferSource $$5,
      Font $$6
   ) {
      this.submitNodeStorage = $$0;
      this.blockRenderDispatcher = $$1;
      this.bufferSource = $$2;
      this.atlasManager = $$3;
      this.outlineBufferSource = $$4;
      this.crumblingBufferSource = $$5;
      this.font = $$6;
   }

   public void renderAllFeatures() {
      for(SubmitNodeCollection $$0 : this.submitNodeStorage.getSubmitsPerOrder().values()) {
         this.shadowFeatureRenderer.render($$0, this.bufferSource);
         this.modelFeatureRenderer.render($$0, this.bufferSource, this.outlineBufferSource, this.crumblingBufferSource);
         this.modelPartFeatureRenderer.render($$0, this.bufferSource, this.outlineBufferSource, this.crumblingBufferSource);
         this.flameFeatureRenderer.render($$0, this.bufferSource, this.atlasManager);
         this.nameTagFeatureRenderer.render($$0, this.bufferSource, this.font);
         this.textFeatureRenderer.render($$0, this.bufferSource);
         this.hitboxFeatureRenderer.render($$0, this.bufferSource);
         this.leashFeatureRenderer.render($$0, this.bufferSource);
         this.itemFeatureRenderer.render($$0, this.bufferSource, this.outlineBufferSource);
         this.blockFeatureRenderer.render($$0, this.bufferSource, this.blockRenderDispatcher, this.outlineBufferSource);
         this.customFeatureRenderer.render($$0, this.bufferSource);
         this.particleFeatureRenderer.render($$0);
      }

      this.submitNodeStorage.clear();
   }

   public void endFrame() {
      this.particleFeatureRenderer.endFrame();
   }

   public SubmitNodeStorage getSubmitNodeStorage() {
      return this.submitNodeStorage;
   }

   public void close() {
      this.particleFeatureRenderer.close();
   }
}
