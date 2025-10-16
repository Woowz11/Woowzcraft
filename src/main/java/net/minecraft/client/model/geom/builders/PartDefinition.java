package net.minecraft.client.model.geom.builders;

import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;

public class PartDefinition {
   private final List<CubeDefinition> cubes;
   private final PartPose partPose;
   private final Map<String, PartDefinition> children = Maps.newHashMap();

   PartDefinition(List<CubeDefinition> $$0, PartPose $$1) {
      this.cubes = $$0;
      this.partPose = $$1;
   }

   public PartDefinition addOrReplaceChild(String $$0, CubeListBuilder $$1, PartPose $$2) {
      PartDefinition $$3 = new PartDefinition($$1.getCubes(), $$2);
      return this.addOrReplaceChild($$0, $$3);
   }

   public PartDefinition addOrReplaceChild(String $$0, PartDefinition $$1) {
      PartDefinition $$2 = (PartDefinition)this.children.put($$0, $$1);
      if ($$2 != null) {
         $$1.children.putAll($$2.children);
      }

      return $$1;
   }

   public PartDefinition clearRecursively() {
      for(String $$0 : this.children.keySet()) {
         this.clearChild($$0).clearRecursively();
      }

      return this;
   }

   public PartDefinition clearChild(String $$0) {
      PartDefinition $$1 = (PartDefinition)this.children.get($$0);
      if ($$1 == null) {
         throw new IllegalArgumentException("No child with name: " + $$0);
      } else {
         return this.addOrReplaceChild($$0, CubeListBuilder.create(), $$1.partPose);
      }
   }

   public void retainPartsAndChildren(Set<String> $$0) {
      for(Entry<String, PartDefinition> $$1 : this.children.entrySet()) {
         PartDefinition $$2 = (PartDefinition)$$1.getValue();
         if (!$$0.contains($$1.getKey())) {
            this.addOrReplaceChild((String)$$1.getKey(), CubeListBuilder.create(), $$2.partPose).retainPartsAndChildren($$0);
         }
      }
   }

   public void retainExactParts(Set<String> $$0) {
      for(Entry<String, PartDefinition> $$1 : this.children.entrySet()) {
         PartDefinition $$2 = (PartDefinition)$$1.getValue();
         if ($$0.contains($$1.getKey())) {
            $$2.clearRecursively();
         } else {
            this.addOrReplaceChild((String)$$1.getKey(), CubeListBuilder.create(), $$2.partPose).retainExactParts($$0);
         }
      }
   }

   public ModelPart bake(int $$0, int $$1) {
      Object2ObjectArrayMap<String, ModelPart> $$2 = (Object2ObjectArrayMap)this.children
         .entrySet()
         .stream()
         .collect(Collectors.toMap(Entry::getKey, $$2x -> ((PartDefinition)$$2x.getValue()).bake($$0, $$1), ($$0x, $$1x) -> $$0x, Object2ObjectArrayMap::new));
      List<ModelPart.Cube> $$3 = this.cubes.stream().map($$2x -> $$2x.bake($$0, $$1)).toList();
      ModelPart $$4 = new ModelPart($$3, $$2);
      $$4.setInitialPose(this.partPose);
      $$4.loadPose(this.partPose);
      return $$4;
   }

   public PartDefinition getChild(String $$0) {
      return (PartDefinition)this.children.get($$0);
   }

   public Set<Entry<String, PartDefinition>> getChildren() {
      return this.children.entrySet();
   }

   public PartDefinition transformed(UnaryOperator<PartPose> $$0) {
      PartDefinition $$1 = new PartDefinition(this.cubes, (PartPose)$$0.apply(this.partPose));
      $$1.children.putAll(this.children);
      return $$1;
   }
}
