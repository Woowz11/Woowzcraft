package net.minecraft.client.renderer;

import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import java.util.SequencedMap;
import net.minecraft.Util;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.resources.model.ModelBakery;

public class RenderBuffers {
   private final SectionBufferBuilderPack fixedBufferPack = new SectionBufferBuilderPack();
   private final SectionBufferBuilderPool sectionBufferPool;
   private final MultiBufferSource.BufferSource bufferSource;
   private final MultiBufferSource.BufferSource crumblingBufferSource;
   private final OutlineBufferSource outlineBufferSource;

   public RenderBuffers(int $$0) {
      this.sectionBufferPool = SectionBufferBuilderPool.allocate($$0);
      SequencedMap<RenderType, ByteBufferBuilder> $$1 = Util.make(new Object2ObjectLinkedOpenHashMap<RenderType, ByteBufferBuilder>(), $$0x -> {
         $$0x.put(Sheets.solidBlockSheet(), this.fixedBufferPack.buffer(ChunkSectionLayer.SOLID));
         $$0x.put(Sheets.cutoutBlockSheet(), this.fixedBufferPack.buffer(ChunkSectionLayer.CUTOUT));
         $$0x.put(Sheets.bannerSheet(), this.fixedBufferPack.buffer(ChunkSectionLayer.CUTOUT_MIPPED));
         $$0x.put(Sheets.translucentItemSheet(), this.fixedBufferPack.buffer(ChunkSectionLayer.TRANSLUCENT));
         put($$0x, Sheets.shieldSheet());
         put($$0x, Sheets.bedSheet());
         put($$0x, Sheets.shulkerBoxSheet());
         put($$0x, Sheets.signSheet());
         put($$0x, Sheets.hangingSignSheet());
         $$0x.put(Sheets.chestSheet(), new ByteBufferBuilder(786432));
         put($$0x, RenderType.armorEntityGlint());
         put($$0x, RenderType.glint());
         put($$0x, RenderType.glintTranslucent());
         put($$0x, RenderType.entityGlint());
         put($$0x, RenderType.waterMask());
      });
      this.bufferSource = MultiBufferSource.immediateWithBuffers($$1, new ByteBufferBuilder(786432));
      this.outlineBufferSource = new OutlineBufferSource();
      SequencedMap<RenderType, ByteBufferBuilder> $$2 = Util.make(
         new Object2ObjectLinkedOpenHashMap<RenderType, ByteBufferBuilder>(), $$0x -> ModelBakery.DESTROY_TYPES.forEach($$1x -> put($$0x, $$1x))
      );
      this.crumblingBufferSource = MultiBufferSource.immediateWithBuffers($$2, new ByteBufferBuilder(0));
   }

   private static void put(Object2ObjectLinkedOpenHashMap<RenderType, ByteBufferBuilder> $$0, RenderType $$1) {
      $$0.put($$1, new ByteBufferBuilder($$1.bufferSize()));
   }

   public SectionBufferBuilderPack fixedBufferPack() {
      return this.fixedBufferPack;
   }

   public SectionBufferBuilderPool sectionBufferPool() {
      return this.sectionBufferPool;
   }

   public MultiBufferSource.BufferSource bufferSource() {
      return this.bufferSource;
   }

   public MultiBufferSource.BufferSource crumblingBufferSource() {
      return this.crumblingBufferSource;
   }

   public OutlineBufferSource outlineBufferSource() {
      return this.outlineBufferSource;
   }
}
