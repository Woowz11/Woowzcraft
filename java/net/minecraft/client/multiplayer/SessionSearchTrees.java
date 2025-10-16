package net.minecraft.client.multiplayer;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.client.searchtree.FullTextSearchTree;
import net.minecraft.client.searchtree.IdSearchTree;
import net.minecraft.client.searchtree.SearchTree;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import net.minecraft.world.level.Level;

public class SessionSearchTrees {
   private static final SessionSearchTrees.Key RECIPE_COLLECTIONS = new SessionSearchTrees.Key();
   private static final SessionSearchTrees.Key CREATIVE_NAMES = new SessionSearchTrees.Key();
   private static final SessionSearchTrees.Key CREATIVE_TAGS = new SessionSearchTrees.Key();
   private CompletableFuture<SearchTree<ItemStack>> creativeByNameSearch = CompletableFuture.completedFuture(SearchTree.empty());
   private CompletableFuture<SearchTree<ItemStack>> creativeByTagSearch = CompletableFuture.completedFuture(SearchTree.empty());
   private CompletableFuture<SearchTree<RecipeCollection>> recipeSearch = CompletableFuture.completedFuture(SearchTree.empty());
   private final Map<SessionSearchTrees.Key, Runnable> reloaders = new IdentityHashMap();

   private void register(SessionSearchTrees.Key $$0, Runnable $$1) {
      $$1.run();
      this.reloaders.put($$0, $$1);
   }

   public void rebuildAfterLanguageChange() {
      for(Runnable $$0 : this.reloaders.values()) {
         $$0.run();
      }
   }

   private static Stream<String> getTooltipLines(Stream<ItemStack> $$0, Item.TooltipContext $$1, TooltipFlag $$2) {
      return $$0.flatMap($$2x -> $$2x.getTooltipLines($$1, null, $$2).stream())
         .map($$0x -> ChatFormatting.stripFormatting($$0x.getString()).trim())
         .filter($$0x -> !$$0x.isEmpty());
   }

   public void updateRecipes(ClientRecipeBook $$0, Level $$1) {
      this.register(
         RECIPE_COLLECTIONS,
         () -> {
            List<RecipeCollection> $$2 = $$0.getCollections();
            RegistryAccess $$3 = $$1.registryAccess();
            Registry<Item> $$4 = $$3.lookupOrThrow(Registries.ITEM);
            Item.TooltipContext $$5 = Item.TooltipContext.of($$3);
            ContextMap $$6 = SlotDisplayContext.fromLevel($$1);
            TooltipFlag $$7 = TooltipFlag.Default.NORMAL;
            CompletableFuture<?> $$8 = this.recipeSearch;
            this.recipeSearch = CompletableFuture.supplyAsync(
               () -> new FullTextSearchTree(
                     $$3xx -> getTooltipLines($$3xx.getRecipes().stream().flatMap($$1xxxx -> $$1xxxx.resultItems($$6).stream()), $$5, $$7),
                     $$2xx -> $$2xx.getRecipes().stream().flatMap($$1xxxx -> $$1xxxx.resultItems($$6).stream()).map($$1xxxx -> $$4.getKey($$1xxxx.getItem())),
                     $$2
                  ),
               Util.backgroundExecutor()
            );
            $$8.cancel(true);
         }
      );
   }

   public SearchTree<RecipeCollection> recipes() {
      return (SearchTree<RecipeCollection>)this.recipeSearch.join();
   }

   public void updateCreativeTags(List<ItemStack> $$0) {
      this.register(
         CREATIVE_TAGS,
         () -> {
            CompletableFuture<?> $$1 = this.creativeByTagSearch;
            this.creativeByTagSearch = CompletableFuture.supplyAsync(
               () -> new IdSearchTree($$0xxx -> $$0xxx.getTags().map(TagKey::location), $$0), Util.backgroundExecutor()
            );
            $$1.cancel(true);
         }
      );
   }

   public SearchTree<ItemStack> creativeTagSearch() {
      return (SearchTree<ItemStack>)this.creativeByTagSearch.join();
   }

   public void updateCreativeTooltips(HolderLookup.Provider $$0, List<ItemStack> $$1) {
      this.register(
         CREATIVE_NAMES,
         () -> {
            Item.TooltipContext $$2 = Item.TooltipContext.of($$0);
            TooltipFlag $$3 = TooltipFlag.Default.NORMAL.asCreative();
            CompletableFuture<?> $$4 = this.creativeByNameSearch;
            this.creativeByNameSearch = CompletableFuture.supplyAsync(
               () -> new FullTextSearchTree(
                     $$2xx -> getTooltipLines(Stream.of($$2xx), $$2, $$3),
                     $$0xxx -> $$0xxx.getItemHolder().unwrapKey().map(ResourceKey::location).stream(),
                     $$1
                  ),
               Util.backgroundExecutor()
            );
            $$4.cancel(true);
         }
      );
   }

   public SearchTree<ItemStack> creativeNameSearch() {
      return (SearchTree<ItemStack>)this.creativeByNameSearch.join();
   }

   static class Key {
   }
}
