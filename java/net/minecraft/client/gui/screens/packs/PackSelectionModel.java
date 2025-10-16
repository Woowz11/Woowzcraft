package net.minecraft.client.gui.screens.packs;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackCompatibility;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.PackSource;

public class PackSelectionModel {
   private final PackRepository repository;
   final List<Pack> selected;
   final List<Pack> unselected;
   final Function<Pack, ResourceLocation> iconGetter;
   final Consumer<PackSelectionModel.EntryBase> onListChanged;
   private final Consumer<PackRepository> output;

   public PackSelectionModel(
      Consumer<PackSelectionModel.EntryBase> $$0, Function<Pack, ResourceLocation> $$1, PackRepository $$2, Consumer<PackRepository> $$3
   ) {
      this.onListChanged = $$0;
      this.iconGetter = $$1;
      this.repository = $$2;
      this.selected = Lists.<Pack>newArrayList($$2.getSelectedPacks());
      Collections.reverse(this.selected);
      this.unselected = Lists.<Pack>newArrayList($$2.getAvailablePacks());
      this.unselected.removeAll(this.selected);
      this.output = $$3;
   }

   public Stream<PackSelectionModel.Entry> getUnselected() {
      return this.unselected.stream().map($$0 -> new PackSelectionModel.UnselectedPackEntry($$0));
   }

   public Stream<PackSelectionModel.Entry> getSelected() {
      return this.selected.stream().map($$0 -> new PackSelectionModel.SelectedPackEntry($$0));
   }

   void updateRepoSelectedList() {
      this.repository.setSelected((Collection<String>)Lists.reverse(this.selected).stream().map(Pack::getId).collect(ImmutableList.toImmutableList()));
   }

   public void commit() {
      this.updateRepoSelectedList();
      this.output.accept(this.repository);
   }

   public void findNewPacks() {
      this.repository.reload();
      this.selected.retainAll(this.repository.getAvailablePacks());
      this.unselected.clear();
      this.unselected.addAll(this.repository.getAvailablePacks());
      this.unselected.removeAll(this.selected);
   }

   public interface Entry {
      ResourceLocation getIconTexture();

      PackCompatibility getCompatibility();

      String getId();

      Component getTitle();

      Component getDescription();

      PackSource getPackSource();

      default Component getExtendedDescription() {
         return this.getPackSource().decorate(this.getDescription());
      }

      boolean isFixedPosition();

      boolean isRequired();

      void select();

      void unselect();

      void moveUp();

      void moveDown();

      boolean isSelected();

      default boolean canSelect() {
         return !this.isSelected();
      }

      default boolean canUnselect() {
         return this.isSelected() && !this.isRequired();
      }

      boolean canMoveUp();

      boolean canMoveDown();
   }

   public abstract class EntryBase implements PackSelectionModel.Entry {
      private final Pack pack;

      public EntryBase(final Pack param2) {
         this.pack = $$1;
      }

      protected abstract List<Pack> getSelfList();

      protected abstract List<Pack> getOtherList();

      @Override
      public ResourceLocation getIconTexture() {
         return (ResourceLocation)PackSelectionModel.this.iconGetter.apply(this.pack);
      }

      @Override
      public PackCompatibility getCompatibility() {
         return this.pack.getCompatibility();
      }

      @Override
      public String getId() {
         return this.pack.getId();
      }

      @Override
      public Component getTitle() {
         return this.pack.getTitle();
      }

      @Override
      public Component getDescription() {
         return this.pack.getDescription();
      }

      @Override
      public PackSource getPackSource() {
         return this.pack.getPackSource();
      }

      @Override
      public boolean isFixedPosition() {
         return this.pack.isFixedPosition();
      }

      @Override
      public boolean isRequired() {
         return this.pack.isRequired();
      }

      protected void toggleSelection() {
         this.getSelfList().remove(this.pack);
         this.pack.getDefaultPosition().insert(this.getOtherList(), this.pack, Pack::selectionConfig, true);
         PackSelectionModel.this.onListChanged.accept(this);
         PackSelectionModel.this.updateRepoSelectedList();
         this.updateHighContrastOptionInstance();
      }

      private void updateHighContrastOptionInstance() {
         if (this.pack.getId().equals("high_contrast")) {
            OptionInstance<Boolean> $$0 = Minecraft.getInstance().options.highContrast();
            $$0.set(!$$0.get());
         }
      }

      protected void move(int $$0) {
         List<Pack> $$1 = this.getSelfList();
         int $$2 = $$1.indexOf(this.pack);
         $$1.remove($$2);
         $$1.add($$2 + $$0, this.pack);
         PackSelectionModel.this.onListChanged.accept(this);
      }

      @Override
      public boolean canMoveUp() {
         List<Pack> $$0 = this.getSelfList();
         int $$1 = $$0.indexOf(this.pack);
         return $$1 > 0 && !((Pack)$$0.get($$1 - 1)).isFixedPosition();
      }

      @Override
      public void moveUp() {
         this.move(-1);
      }

      @Override
      public boolean canMoveDown() {
         List<Pack> $$0 = this.getSelfList();
         int $$1 = $$0.indexOf(this.pack);
         return $$1 >= 0 && $$1 < $$0.size() - 1 && !((Pack)$$0.get($$1 + 1)).isFixedPosition();
      }

      @Override
      public void moveDown() {
         this.move(1);
      }
   }

   class SelectedPackEntry extends PackSelectionModel.EntryBase {
      public SelectedPackEntry(final Pack param2) {
         super($$0);
      }

      @Override
      protected List<Pack> getSelfList() {
         return PackSelectionModel.this.selected;
      }

      @Override
      protected List<Pack> getOtherList() {
         return PackSelectionModel.this.unselected;
      }

      @Override
      public boolean isSelected() {
         return true;
      }

      @Override
      public void select() {
      }

      @Override
      public void unselect() {
         this.toggleSelection();
      }
   }

   class UnselectedPackEntry extends PackSelectionModel.EntryBase {
      public UnselectedPackEntry(final Pack param2) {
         super($$0);
      }

      @Override
      protected List<Pack> getSelfList() {
         return PackSelectionModel.this.unselected;
      }

      @Override
      protected List<Pack> getOtherList() {
         return PackSelectionModel.this.selected;
      }

      @Override
      public boolean isSelected() {
         return false;
      }

      @Override
      public void select() {
         this.toggleSelection();
      }

      @Override
      public void unselect() {
      }
   }
}
