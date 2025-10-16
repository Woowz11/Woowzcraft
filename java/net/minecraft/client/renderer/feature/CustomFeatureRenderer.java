package net.minecraft.client.renderer.feature;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeStorage;

public class CustomFeatureRenderer {
   public void render(SubmitNodeCollection $$0, MultiBufferSource.BufferSource $$1) {
      CustomFeatureRenderer.Storage $$2 = $$0.getCustomGeometrySubmits();

      for(Entry<RenderType, List<SubmitNodeStorage.CustomGeometrySubmit>> $$3 : $$2.customGeometrySubmits.entrySet()) {
         VertexConsumer $$4 = $$1.getBuffer((RenderType)$$3.getKey());

         for(SubmitNodeStorage.CustomGeometrySubmit $$5 : (List)$$3.getValue()) {
            $$5.customGeometryRenderer().render($$5.pose(), $$4);
         }
      }
   }

   public static class Storage {
      final Map<RenderType, List<SubmitNodeStorage.CustomGeometrySubmit>> customGeometrySubmits = new HashMap();
      private final Set<RenderType> customGeometrySubmitsUsage = new ObjectOpenHashSet<>();

      public void add(PoseStack $$0, RenderType $$1, SubmitNodeCollector.CustomGeometryRenderer $$2) {
         List<SubmitNodeStorage.CustomGeometrySubmit> $$3 = (List)this.customGeometrySubmits.computeIfAbsent($$1, $$0x -> new ArrayList());
         $$3.add(new SubmitNodeStorage.CustomGeometrySubmit($$0.last().copy(), $$2));
      }

      public void clear() {
         for(Entry<RenderType, List<SubmitNodeStorage.CustomGeometrySubmit>> $$0 : this.customGeometrySubmits.entrySet()) {
            if (!((List)$$0.getValue()).isEmpty()) {
               this.customGeometrySubmitsUsage.add((RenderType)$$0.getKey());
               ((List)$$0.getValue()).clear();
            }
         }
      }

      public void endFrame() {
         this.customGeometrySubmits.keySet().removeIf($$0 -> !this.customGeometrySubmitsUsage.contains($$0));
         this.customGeometrySubmitsUsage.clear();
      }
   }
}
