package net.minecraft.client;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Table;
import com.google.common.collect.ImmutableList.Builder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.Set;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.client.gui.screens.recipebook.SearchRecipeBookCategory;
import net.minecraft.stats.RecipeBook;
import net.minecraft.world.item.crafting.ExtendedRecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;

public class ClientRecipeBook extends RecipeBook {
   private final Map<RecipeDisplayId, RecipeDisplayEntry> known = new HashMap();
   private final Set<RecipeDisplayId> highlight = new HashSet();
   private Map<ExtendedRecipeBookCategory, List<RecipeCollection>> collectionsByTab = Map.of();
   private List<RecipeCollection> allCollections = List.of();

   public void add(RecipeDisplayEntry $$0) {
      this.known.put($$0.id(), $$0);
   }

   public void remove(RecipeDisplayId $$0) {
      this.known.remove($$0);
      this.highlight.remove($$0);
   }

   public void clear() {
      this.known.clear();
      this.highlight.clear();
   }

   public boolean willHighlight(RecipeDisplayId $$0) {
      return this.highlight.contains($$0);
   }

   public void removeHighlight(RecipeDisplayId $$0) {
      this.highlight.remove($$0);
   }

   public void addHighlight(RecipeDisplayId $$0) {
      this.highlight.add($$0);
   }

   public void rebuildCollections() {
      Map<RecipeBookCategory, List<List<RecipeDisplayEntry>>> $$0 = categorizeAndGroupRecipes(this.known.values());
      Map<ExtendedRecipeBookCategory, List<RecipeCollection>> $$1 = new HashMap();
      Builder<RecipeCollection> $$2 = ImmutableList.builder();
      $$0.forEach(($$2x, $$3x) -> $$1.put($$2x, (List)$$3x.stream().map(RecipeCollection::new).peek($$2::add).collect(ImmutableList.toImmutableList())));

      for(SearchRecipeBookCategory $$3 : SearchRecipeBookCategory.values()) {
         $$1.put(
            $$3,
            (List)$$3.includedCategories()
               .stream()
               .flatMap($$1x -> ((List)$$1.getOrDefault($$1x, List.of())).stream())
               .collect(ImmutableList.toImmutableList())
         );
      }

      this.collectionsByTab = Map.copyOf($$1);
      this.allCollections = $$2.build();
   }

   private static Map<RecipeBookCategory, List<List<RecipeDisplayEntry>>> categorizeAndGroupRecipes(Iterable<RecipeDisplayEntry> $$0) {
      Map<RecipeBookCategory, List<List<RecipeDisplayEntry>>> $$1 = new HashMap();
      Table<RecipeBookCategory, Integer, List<RecipeDisplayEntry>> $$2 = HashBasedTable.create();

      for(RecipeDisplayEntry $$3 : $$0) {
         RecipeBookCategory $$4 = $$3.category();
         OptionalInt $$5 = $$3.group();
         if ($$5.isEmpty()) {
            ((List)$$1.computeIfAbsent($$4, $$0x -> new ArrayList())).add(List.of($$3));
         } else {
            List<RecipeDisplayEntry> $$6 = (List)$$2.get($$4, $$5.getAsInt());
            if ($$6 == null) {
               $$6 = new ArrayList();
               $$2.put($$4, $$5.getAsInt(), $$6);
               ((List)$$1.computeIfAbsent($$4, $$0x -> new ArrayList())).add($$6);
            }

            $$6.add($$3);
         }
      }

      return $$1;
   }

   public List<RecipeCollection> getCollections() {
      return this.allCollections;
   }

   public List<RecipeCollection> getCollection(ExtendedRecipeBookCategory $$0) {
      return (List<RecipeCollection>)this.collectionsByTab.getOrDefault($$0, Collections.emptyList());
   }
}
