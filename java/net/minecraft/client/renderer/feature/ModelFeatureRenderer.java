package net.minecraft.client.renderer.feature;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.SheetedDecalTextureGenerator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.SharedConstants;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.OutlineBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.resources.model.ModelBakery;
import org.joml.Vector3f;

public class ModelFeatureRenderer {
   private final PoseStack poseStack = new PoseStack();

   public void render(SubmitNodeCollection $$0, MultiBufferSource.BufferSource $$1, OutlineBufferSource $$2, MultiBufferSource.BufferSource $$3) {
      ModelFeatureRenderer.Storage $$4 = $$0.getModelSubmits();
      this.renderBatch($$1, $$2, $$4.opaqueModelSubmits, $$3);
      $$4.translucentModelSubmits.sort(Comparator.comparingDouble($$0x -> (double)(-$$0x.position().lengthSquared())));
      this.renderTranslucents($$1, $$2, $$4.translucentModelSubmits, $$3);
   }

   private void renderTranslucents(
      MultiBufferSource.BufferSource $$0, OutlineBufferSource $$1, List<SubmitNodeStorage.TranslucentModelSubmit<?>> $$2, MultiBufferSource.BufferSource $$3
   ) {
      for(SubmitNodeStorage.TranslucentModelSubmit<?> $$4 : $$2) {
         this.renderModel($$4.modelSubmit(), $$4.renderType(), $$0.getBuffer($$4.renderType()), $$1, $$3);
      }
   }

   private void renderBatch(
      MultiBufferSource.BufferSource $$0,
      OutlineBufferSource $$1,
      Map<RenderType, List<SubmitNodeStorage.ModelSubmit<?>>> $$2,
      MultiBufferSource.BufferSource $$3
   ) {
      Iterable<Entry<RenderType, List<SubmitNodeStorage.ModelSubmit<?>>>> $$5;
      if (SharedConstants.DEBUG_SHUFFLE_MODELS) {
         List<Entry<RenderType, List<SubmitNodeStorage.ModelSubmit<?>>>> $$4 = new ArrayList($$2.entrySet());
         Collections.shuffle($$4);
         $$5 = $$4;
      } else {
         $$5 = $$2.entrySet();
      }

      for(Entry<RenderType, List<SubmitNodeStorage.ModelSubmit<?>>> $$7 : $$5) {
         VertexConsumer $$8 = $$0.getBuffer((RenderType)$$7.getKey());

         for(SubmitNodeStorage.ModelSubmit<?> $$9 : (List)$$7.getValue()) {
            this.renderModel($$9, (RenderType)$$7.getKey(), $$8, $$1, $$3);
         }
      }
   }

   private <S> void renderModel(
      SubmitNodeStorage.ModelSubmit<S> $$0, RenderType $$1, VertexConsumer $$2, OutlineBufferSource $$3, MultiBufferSource.BufferSource $$4
   ) {
      this.poseStack.pushPose();
      this.poseStack.last().set($$0.pose());
      Model<? super S> $$5 = $$0.model();
      VertexConsumer $$6 = $$0.sprite() == null ? $$2 : $$0.sprite().wrap($$2);
      $$5.setupAnim($$0.state());
      $$5.renderToBuffer(this.poseStack, $$6, $$0.lightCoords(), $$0.overlayCoords(), $$0.tintedColor());
      if ($$0.outlineColor() != 0 && ($$1.outline().isPresent() || $$1.isOutline())) {
         $$3.setColor($$0.outlineColor());
         VertexConsumer $$7 = $$3.getBuffer($$1);
         $$5.renderToBuffer(this.poseStack, $$0.sprite() == null ? $$7 : $$0.sprite().wrap($$7), $$0.lightCoords(), $$0.overlayCoords(), $$0.tintedColor());
      }

      if ($$0.crumblingOverlay() != null && $$1.affectsCrumbling()) {
         VertexConsumer $$8 = new SheetedDecalTextureGenerator(
            $$4.getBuffer((RenderType)ModelBakery.DESTROY_TYPES.get($$0.crumblingOverlay().progress())), $$0.crumblingOverlay().cameraPose(), 1.0F
         );
         $$5.renderToBuffer(this.poseStack, $$0.sprite() == null ? $$8 : $$0.sprite().wrap($$8), $$0.lightCoords(), $$0.overlayCoords(), $$0.tintedColor());
      }

      this.poseStack.popPose();
   }

   public static record CrumblingOverlay(int progress, PoseStack.Pose cameraPose) {
   }

   public static class Storage {
      final Map<RenderType, List<SubmitNodeStorage.ModelSubmit<?>>> opaqueModelSubmits = new HashMap();
      final List<SubmitNodeStorage.TranslucentModelSubmit<?>> translucentModelSubmits = new ArrayList();
      private final Set<RenderType> usedModelSubmitBuckets = new ObjectOpenHashSet<>();

      public void add(RenderType $$0, SubmitNodeStorage.ModelSubmit<?> $$1) {
         if ($$0.pipeline().getBlendFunction().isEmpty()) {
            ((List)this.opaqueModelSubmits.computeIfAbsent($$0, $$0x -> new ArrayList())).add($$1);
         } else {
            Vector3f $$2 = $$1.pose().pose().transformPosition(new Vector3f());
            this.translucentModelSubmits.add(new SubmitNodeStorage.TranslucentModelSubmit($$1, $$0, $$2));
         }
      }

      public void clear() {
         this.translucentModelSubmits.clear();

         for(Entry<RenderType, List<SubmitNodeStorage.ModelSubmit<?>>> $$0 : this.opaqueModelSubmits.entrySet()) {
            List<SubmitNodeStorage.ModelSubmit<?>> $$1 = (List)$$0.getValue();
            if (!$$1.isEmpty()) {
               this.usedModelSubmitBuckets.add((RenderType)$$0.getKey());
               $$1.clear();
            }
         }
      }

      public void endFrame() {
         this.opaqueModelSubmits.keySet().removeIf($$0 -> !this.usedModelSubmitBuckets.contains($$0));
         this.usedModelSubmitBuckets.clear();
      }
   }
}
