package net.minecraft.client.resources.model;

import com.google.common.collect.Sets;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

public class ModelGroupCollector {
   static final int SINGLETON_MODEL_GROUP = -1;
   private static final int INVISIBLE_MODEL_GROUP = 0;

   public static Object2IntMap<BlockState> build(BlockColors $$0, BlockStateModelLoader.LoadedModels $$1) {
      Map<Block, List<Property<?>>> $$2 = new HashMap();
      Map<ModelGroupCollector.GroupKey, Set<BlockState>> $$3 = new HashMap();
      $$1.models().forEach(($$3x, $$4x) -> {
         List<Property<?>> $$5xx = (List)$$2.computeIfAbsent($$3x.getBlock(), $$1xx -> List.copyOf($$0.getColoringProperties($$1xx)));
         ModelGroupCollector.GroupKey $$6xx = ModelGroupCollector.GroupKey.create($$3x, $$4x, $$5xx);
         ((Set)$$3.computeIfAbsent($$6xx, $$0xx -> Sets.newIdentityHashSet())).add($$3x);
      });
      int $$4 = 1;
      Object2IntMap<BlockState> $$5 = new Object2IntOpenHashMap<>();
      $$5.defaultReturnValue(-1);

      for(Set<BlockState> $$6 : $$3.values()) {
         Iterator<BlockState> $$7 = $$6.iterator();

         while($$7.hasNext()) {
            BlockState $$8 = (BlockState)$$7.next();
            if ($$8.getRenderShape() != RenderShape.MODEL) {
               $$7.remove();
               $$5.put($$8, 0);
            }
         }

         if ($$6.size() > 1) {
            int $$9 = $$4++;
            $$6.forEach($$2x -> $$5.put($$2x, $$9));
         }
      }

      return $$5;
   }

   static record GroupKey(Object equalityGroup, List<Object> coloringValues) {
      public static ModelGroupCollector.GroupKey create(BlockState $$0, BlockStateModel.UnbakedRoot $$1, List<Property<?>> $$2) {
         List<Object> $$3 = getColoringValues($$0, $$2);
         Object $$4 = $$1.visualEqualityGroup($$0);
         return new ModelGroupCollector.GroupKey($$4, $$3);
      }

      private static List<Object> getColoringValues(BlockState $$0, List<Property<?>> $$1) {
         Object[] $$2 = new Object[$$1.size()];

         for(int $$3 = 0; $$3 < $$1.size(); ++$$3) {
            $$2[$$3] = $$0.getValue((Property)$$1.get($$3));
         }

         return List.of($$2);
      }
   }
}
