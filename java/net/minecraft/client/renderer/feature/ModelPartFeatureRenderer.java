package net.minecraft.client.renderer.feature;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.SheetedDecalTextureGenerator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.OutlineBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.ModelBakery;

public class ModelPartFeatureRenderer {
   private final PoseStack poseStack = new PoseStack();

   public void render(SubmitNodeCollection $$0, MultiBufferSource.BufferSource $$1, OutlineBufferSource $$2, MultiBufferSource.BufferSource $$3) {
      ModelPartFeatureRenderer.Storage $$4 = $$0.getModelPartSubmits();

      for(Entry<RenderType, List<SubmitNodeStorage.ModelPartSubmit>> $$5 : $$4.modelPartSubmits.entrySet()) {
         RenderType $$6 = (RenderType)$$5.getKey();
         List<SubmitNodeStorage.ModelPartSubmit> $$7 = (List)$$5.getValue();
         VertexConsumer $$8 = $$1.getBuffer($$6);

         for(SubmitNodeStorage.ModelPartSubmit $$9 : $$7) {
            VertexConsumer $$10;
            if ($$9.sprite() != null) {
               if ($$9.hasFoil()) {
                  $$10 = $$9.sprite().wrap(ItemRenderer.getFoilBuffer($$1, $$6, $$9.sheeted(), true));
               } else {
                  $$10 = $$9.sprite().wrap($$8);
               }
            } else if ($$9.hasFoil()) {
               $$10 = ItemRenderer.getFoilBuffer($$1, $$6, $$9.sheeted(), true);
            } else {
               $$10 = $$8;
            }

            this.poseStack.last().set($$9.pose());
            $$9.modelPart().render(this.poseStack, $$10, $$9.lightCoords(), $$9.overlayCoords(), $$9.tintedColor());
            if ($$9.outlineColor() != 0 && ($$6.outline().isPresent() || $$6.isOutline())) {
               $$2.setColor($$9.outlineColor());
               VertexConsumer $$14 = $$2.getBuffer($$6);
               $$9.modelPart()
                  .render(this.poseStack, $$9.sprite() == null ? $$14 : $$9.sprite().wrap($$14), $$9.lightCoords(), $$9.overlayCoords(), $$9.tintedColor());
            }

            if ($$9.crumblingOverlay() != null) {
               VertexConsumer $$15 = new SheetedDecalTextureGenerator(
                  $$3.getBuffer((RenderType)ModelBakery.DESTROY_TYPES.get($$9.crumblingOverlay().progress())), $$9.crumblingOverlay().cameraPose(), 1.0F
               );
               $$9.modelPart().render(this.poseStack, $$15, $$9.lightCoords(), $$9.overlayCoords(), $$9.tintedColor());
            }
         }
      }
   }

   public static class Storage {
      final Map<RenderType, List<SubmitNodeStorage.ModelPartSubmit>> modelPartSubmits = new HashMap();
      private final Set<RenderType> modelPartSubmitsUsage = new ObjectOpenHashSet<>();

      public void add(RenderType $$0, SubmitNodeStorage.ModelPartSubmit $$1) {
         ((List)this.modelPartSubmits.computeIfAbsent($$0, $$0x -> new ArrayList())).add($$1);
      }

      public void clear() {
         for(Entry<RenderType, List<SubmitNodeStorage.ModelPartSubmit>> $$0 : this.modelPartSubmits.entrySet()) {
            if (!((List)$$0.getValue()).isEmpty()) {
               this.modelPartSubmitsUsage.add((RenderType)$$0.getKey());
               ((List)$$0.getValue()).clear();
            }
         }
      }

      public void endFrame() {
         this.modelPartSubmits.keySet().removeIf($$0 -> !this.modelPartSubmitsUsage.contains($$0));
         this.modelPartSubmitsUsage.clear();
      }
   }
}
