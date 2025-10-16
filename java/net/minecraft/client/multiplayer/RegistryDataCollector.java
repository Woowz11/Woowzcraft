package net.minecraft.client.multiplayer;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.CrashReportDetail;
import net.minecraft.ReportedException;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.RegistrySynchronization;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.tags.TagLoader;
import net.minecraft.tags.TagNetworkSerialization;

public class RegistryDataCollector {
   @Nullable
   private RegistryDataCollector.ContentsCollector contentsCollector;
   @Nullable
   private RegistryDataCollector.TagCollector tagCollector;

   public void appendContents(ResourceKey<? extends Registry<?>> $$0, List<RegistrySynchronization.PackedRegistryEntry> $$1) {
      if (this.contentsCollector == null) {
         this.contentsCollector = new RegistryDataCollector.ContentsCollector();
      }

      this.contentsCollector.append($$0, $$1);
   }

   public void appendTags(Map<ResourceKey<? extends Registry<?>>, TagNetworkSerialization.NetworkPayload> $$0) {
      if (this.tagCollector == null) {
         this.tagCollector = new RegistryDataCollector.TagCollector();
      }

      $$0.forEach(this.tagCollector::append);
   }

   private static <T> Registry.PendingTags<T> resolveRegistryTags(
      RegistryAccess.Frozen $$0, ResourceKey<? extends Registry<? extends T>> $$1, TagNetworkSerialization.NetworkPayload $$2
   ) {
      Registry<T> $$3 = $$0.lookupOrThrow($$1);
      return $$3.prepareTagReload($$2.resolve($$3));
   }

   private RegistryAccess loadNewElementsAndTags(ResourceProvider $$0, RegistryDataCollector.ContentsCollector $$1, boolean $$2) {
      LayeredRegistryAccess<ClientRegistryLayer> $$3 = ClientRegistryLayer.createRegistryAccess();
      RegistryAccess.Frozen $$4 = $$3.getAccessForLoading(ClientRegistryLayer.REMOTE);
      Map<ResourceKey<? extends Registry<?>>, RegistryDataLoader.NetworkedRegistryData> $$5 = new HashMap();
      $$1.elements.forEach(($$1x, $$2x) -> $$5.put($$1x, new RegistryDataLoader.NetworkedRegistryData($$2x, TagNetworkSerialization.NetworkPayload.EMPTY)));
      List<Registry.PendingTags<?>> $$6 = new ArrayList();
      if (this.tagCollector != null) {
         this.tagCollector.forEach(($$4x, $$5x) -> {
            if (!$$5x.isEmpty()) {
               if (RegistrySynchronization.isNetworkable($$4x)) {
                  $$5.compute($$4x, ($$1xx, $$2xx) -> {
                     List<RegistrySynchronization.PackedRegistryEntry> $$3xxx = $$2xx != null ? $$2xx.elements() : List.of();
                     return new RegistryDataLoader.NetworkedRegistryData($$3xxx, $$5x);
                  });
               } else if (!$$2) {
                  $$6.add(resolveRegistryTags($$4, $$4x, $$5x));
               }
            }
         });
      }

      List<HolderLookup.RegistryLookup<?>> $$7 = TagLoader.buildUpdatedLookups($$4, $$6);

      RegistryAccess.Frozen $$8;
      try {
         $$8 = RegistryDataLoader.load($$5, $$0, $$7, RegistryDataLoader.SYNCHRONIZED_REGISTRIES).freeze();
      } catch (Exception var13) {
         CrashReport $$10 = CrashReport.forThrowable(var13, "Network Registry Load");
         addCrashDetails($$10, $$5, $$6);
         throw new ReportedException($$10);
      }

      RegistryAccess $$12 = $$3.replaceFrom(ClientRegistryLayer.REMOTE, $$8).compositeAccess();
      $$6.forEach(Registry.PendingTags::apply);
      return $$12;
   }

   private static void addCrashDetails(
      CrashReport $$0, Map<ResourceKey<? extends Registry<?>>, RegistryDataLoader.NetworkedRegistryData> $$1, List<Registry.PendingTags<?>> $$2
   ) {
      CrashReportCategory $$3 = $$0.addCategory("Received Elements and Tags");
      $$3.setDetail(
         "Dynamic Registries",
         (CrashReportDetail<String>)(() -> (String)$$1.entrySet()
               .stream()
               .sorted(Comparator.comparing($$0xx -> ((ResourceKey)$$0xx.getKey()).location()))
               .map(
                  $$0xx -> String.format(
                        Locale.ROOT,
                        "\n\t\t%s: elements=%d tags=%d",
                        ((ResourceKey)$$0xx.getKey()).location(),
                        ((RegistryDataLoader.NetworkedRegistryData)$$0xx.getValue()).elements().size(),
                        ((RegistryDataLoader.NetworkedRegistryData)$$0xx.getValue()).tags().size()
                     )
               )
               .collect(Collectors.joining()))
      );
      $$3.setDetail(
         "Static Registries",
         (CrashReportDetail<String>)(() -> (String)$$2.stream()
               .sorted(Comparator.comparing($$0xx -> $$0xx.key().location()))
               .map($$0xx -> String.format(Locale.ROOT, "\n\t\t%s: tags=%d", $$0xx.key().location(), $$0xx.size()))
               .collect(Collectors.joining()))
      );
   }

   private void loadOnlyTags(RegistryDataCollector.TagCollector $$0, RegistryAccess.Frozen $$1, boolean $$2) {
      $$0.forEach(($$2x, $$3) -> {
         if ($$2 || RegistrySynchronization.isNetworkable($$2x)) {
            resolveRegistryTags($$1, $$2x, $$3).apply();
         }
      });
   }

   public RegistryAccess.Frozen collectGameRegistries(ResourceProvider $$0, RegistryAccess.Frozen $$1, boolean $$2) {
      RegistryAccess $$3;
      if (this.contentsCollector != null) {
         $$3 = this.loadNewElementsAndTags($$0, this.contentsCollector, $$2);
      } else {
         if (this.tagCollector != null) {
            this.loadOnlyTags(this.tagCollector, $$1, !$$2);
         }

         $$3 = $$1;
      }

      return $$3.freeze();
   }

   static class ContentsCollector {
      final Map<ResourceKey<? extends Registry<?>>, List<RegistrySynchronization.PackedRegistryEntry>> elements = new HashMap();

      public void append(ResourceKey<? extends Registry<?>> $$0, List<RegistrySynchronization.PackedRegistryEntry> $$1) {
         ((List)this.elements.computeIfAbsent($$0, $$0x -> new ArrayList())).addAll($$1);
      }
   }

   static class TagCollector {
      private final Map<ResourceKey<? extends Registry<?>>, TagNetworkSerialization.NetworkPayload> tags = new HashMap();

      public void append(ResourceKey<? extends Registry<?>> $$0, TagNetworkSerialization.NetworkPayload $$1) {
         this.tags.put($$0, $$1);
      }

      public void forEach(BiConsumer<? super ResourceKey<? extends Registry<?>>, ? super TagNetworkSerialization.NetworkPayload> $$0) {
         this.tags.forEach($$0);
      }
   }
}
