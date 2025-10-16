package net.minecraft.client.gui.screens.recipebook;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;

public class RecipeCollection {
   public static final RecipeCollection EMPTY = new RecipeCollection(List.of());
   private final List<RecipeDisplayEntry> entries;
   private final Set<RecipeDisplayId> craftable = new HashSet();
   private final Set<RecipeDisplayId> selected = new HashSet();

   public RecipeCollection(List<RecipeDisplayEntry> $$0) {
      this.entries = $$0;
   }

   public void selectRecipes(StackedItemContents $$0, Predicate<RecipeDisplay> $$1) {
      for(RecipeDisplayEntry $$2 : this.entries) {
         boolean $$3 = $$1.test($$2.display());
         if ($$3) {
            this.selected.add($$2.id());
         } else {
            this.selected.remove($$2.id());
         }

         if ($$3 && $$2.canCraft($$0)) {
            this.craftable.add($$2.id());
         } else {
            this.craftable.remove($$2.id());
         }
      }
   }

   public boolean isCraftable(RecipeDisplayId $$0) {
      return this.craftable.contains($$0);
   }

   public boolean hasCraftable() {
      return !this.craftable.isEmpty();
   }

   public boolean hasAnySelected() {
      return !this.selected.isEmpty();
   }

   public List<RecipeDisplayEntry> getRecipes() {
      return this.entries;
   }

   public List<RecipeDisplayEntry> getSelectedRecipes(RecipeCollection.CraftableStatus $$0) {
      Predicate<RecipeDisplayId> $$1 = switch($$0.ordinal()) {
         case 0 -> this.selected::contains;
         case 1 -> this.craftable::contains;
         case 2 -> $$0x -> this.selected.contains($$0x) && !this.craftable.contains($$0x);
         default -> throw new MatchException(null, null);
      };
      List<RecipeDisplayEntry> $$2 = new ArrayList();

      for(RecipeDisplayEntry $$3 : this.entries) {
         if ($$1.test($$3.id())) {
            $$2.add($$3);
         }
      }

      return $$2;
   }

   public static enum CraftableStatus {
      ANY,
      CRAFTABLE,
      NOT_CRAFTABLE;
   }
}
