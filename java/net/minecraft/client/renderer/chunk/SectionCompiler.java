package net.minecraft.client.renderer.chunk;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.SectionBufferBuilderPack;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

public class SectionCompiler {
   private final BlockRenderDispatcher blockRenderer;
   private final BlockEntityRenderDispatcher blockEntityRenderer;

   public SectionCompiler(BlockRenderDispatcher $$0, BlockEntityRenderDispatcher $$1) {
      this.blockRenderer = $$0;
      this.blockEntityRenderer = $$1;
   }

   public SectionCompiler.Results compile(SectionPos $$0, RenderSectionRegion $$1, VertexSorting $$2, SectionBufferBuilderPack $$3) {
      SectionCompiler.Results $$4 = new SectionCompiler.Results();
      BlockPos $$5 = $$0.origin();
      BlockPos $$6 = $$5.offset(15, 15, 15);
      VisGraph $$7 = new VisGraph();
      PoseStack $$8 = new PoseStack();
      ModelBlockRenderer.enableCaching();
      Map<ChunkSectionLayer, BufferBuilder> $$9 = new EnumMap(ChunkSectionLayer.class);
      RandomSource $$10 = RandomSource.create();
      List<BlockModelPart> $$11 = new ObjectArrayList<>();

      for(BlockPos $$12 : BlockPos.betweenClosed($$5, $$6)) {
         BlockState $$13 = $$1.getBlockState($$12);
         if ($$13.isSolidRender()) {
            $$7.setOpaque($$12);
         }

         if ($$13.hasBlockEntity()) {
            BlockEntity $$14 = $$1.getBlockEntity($$12);
            if ($$14 != null) {
               this.handleBlockEntity($$4, $$14);
            }
         }

         FluidState $$15 = $$13.getFluidState();
         if (!$$15.isEmpty()) {
            ChunkSectionLayer $$16 = ItemBlockRenderTypes.getRenderLayer($$15);
            BufferBuilder $$17 = this.getOrBeginLayer($$9, $$3, $$16);
            this.blockRenderer.renderLiquid($$12, $$1, $$17, $$13, $$15);
         }

         if ($$13.getRenderShape() == RenderShape.MODEL) {
            ChunkSectionLayer $$18 = ItemBlockRenderTypes.getChunkRenderType($$13);
            BufferBuilder $$19 = this.getOrBeginLayer($$9, $$3, $$18);
            $$10.setSeed($$13.getSeed($$12));
            this.blockRenderer.getBlockModel($$13).collectParts($$10, $$11);
            $$8.pushPose();
            $$8.translate(
               (float)SectionPos.sectionRelative($$12.getX()), (float)SectionPos.sectionRelative($$12.getY()), (float)SectionPos.sectionRelative($$12.getZ())
            );
            this.blockRenderer.renderBatched($$13, $$12, $$1, $$8, $$19, true, $$11);
            $$8.popPose();
            $$11.clear();
         }
      }

      for(Entry<ChunkSectionLayer, BufferBuilder> $$20 : $$9.entrySet()) {
         ChunkSectionLayer $$21 = (ChunkSectionLayer)$$20.getKey();
         MeshData $$22 = ((BufferBuilder)$$20.getValue()).build();
         if ($$22 != null) {
            if ($$21 == ChunkSectionLayer.TRANSLUCENT) {
               $$4.transparencyState = $$22.sortQuads($$3.buffer($$21), $$2);
            }

            $$4.renderedLayers.put($$21, $$22);
         }
      }

      ModelBlockRenderer.clearCache();
      $$4.visibilitySet = $$7.resolve();
      return $$4;
   }

   private BufferBuilder getOrBeginLayer(Map<ChunkSectionLayer, BufferBuilder> $$0, SectionBufferBuilderPack $$1, ChunkSectionLayer $$2) {
      BufferBuilder $$3 = (BufferBuilder)$$0.get($$2);
      if ($$3 == null) {
         ByteBufferBuilder $$4 = $$1.buffer($$2);
         $$3 = new BufferBuilder($$4, VertexFormat.Mode.QUADS, DefaultVertexFormat.BLOCK);
         $$0.put($$2, $$3);
      }

      return $$3;
   }

   private <E extends BlockEntity> void handleBlockEntity(SectionCompiler.Results $$0, E $$1) {
      BlockEntityRenderer<E, ?> $$2 = this.blockEntityRenderer.getRenderer($$1);
      if ($$2 != null && !$$2.shouldRenderOffScreen()) {
         $$0.blockEntities.add($$1);
      }
   }

   public static final class Results {
      public final List<BlockEntity> blockEntities = new ArrayList();
      public final Map<ChunkSectionLayer, MeshData> renderedLayers = new EnumMap(ChunkSectionLayer.class);
      public VisibilitySet visibilitySet = new VisibilitySet();
      @Nullable
      public MeshData.SortState transparencyState;

      public void release() {
         this.renderedLayers.values().forEach(MeshData::close);
      }
   }
}
