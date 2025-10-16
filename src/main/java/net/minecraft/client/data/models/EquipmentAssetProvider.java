package net.minecraft.client.data.models;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

public class EquipmentAssetProvider implements DataProvider {
   private final PackOutput.PathProvider pathProvider;

   public EquipmentAssetProvider(PackOutput $$0) {
      this.pathProvider = $$0.createPathProvider(PackOutput.Target.RESOURCE_PACK, "equipment");
   }

   private static void bootstrap(BiConsumer<ResourceKey<EquipmentAsset>, EquipmentClientInfo> $$0) {
      $$0.accept(
         EquipmentAssets.LEATHER,
         EquipmentClientInfo.builder()
            .addHumanoidLayers(ResourceLocation.withDefaultNamespace("leather"), true)
            .addHumanoidLayers(ResourceLocation.withDefaultNamespace("leather_overlay"), false)
            .addLayers(
               EquipmentClientInfo.LayerType.HORSE_BODY, EquipmentClientInfo.Layer.leatherDyeable(ResourceLocation.withDefaultNamespace("leather"), true)
            )
            .build()
      );
      $$0.accept(EquipmentAssets.CHAINMAIL, onlyHumanoid("chainmail"));
      $$0.accept(EquipmentAssets.COPPER, humanoidAndHorse("copper"));
      $$0.accept(EquipmentAssets.IRON, humanoidAndHorse("iron"));
      $$0.accept(EquipmentAssets.GOLD, humanoidAndHorse("gold"));
      $$0.accept(EquipmentAssets.DIAMOND, humanoidAndHorse("diamond"));
      $$0.accept(
         EquipmentAssets.TURTLE_SCUTE,
         EquipmentClientInfo.builder().addMainHumanoidLayer(ResourceLocation.withDefaultNamespace("turtle_scute"), false).build()
      );
      $$0.accept(EquipmentAssets.NETHERITE, onlyHumanoid("netherite"));
      $$0.accept(
         EquipmentAssets.ARMADILLO_SCUTE,
         EquipmentClientInfo.builder()
            .addLayers(
               EquipmentClientInfo.LayerType.WOLF_BODY, EquipmentClientInfo.Layer.onlyIfDyed(ResourceLocation.withDefaultNamespace("armadillo_scute"), false)
            )
            .addLayers(
               EquipmentClientInfo.LayerType.WOLF_BODY,
               EquipmentClientInfo.Layer.onlyIfDyed(ResourceLocation.withDefaultNamespace("armadillo_scute_overlay"), true)
            )
            .build()
      );
      $$0.accept(
         EquipmentAssets.ELYTRA,
         EquipmentClientInfo.builder()
            .addLayers(
               EquipmentClientInfo.LayerType.WINGS, new EquipmentClientInfo.Layer(ResourceLocation.withDefaultNamespace("elytra"), Optional.empty(), true)
            )
            .build()
      );
      EquipmentClientInfo.Layer $$1 = new EquipmentClientInfo.Layer(ResourceLocation.withDefaultNamespace("saddle"));
      $$0.accept(
         EquipmentAssets.SADDLE,
         EquipmentClientInfo.builder()
            .addLayers(EquipmentClientInfo.LayerType.PIG_SADDLE, $$1)
            .addLayers(EquipmentClientInfo.LayerType.STRIDER_SADDLE, $$1)
            .addLayers(EquipmentClientInfo.LayerType.CAMEL_SADDLE, $$1)
            .addLayers(EquipmentClientInfo.LayerType.HORSE_SADDLE, $$1)
            .addLayers(EquipmentClientInfo.LayerType.DONKEY_SADDLE, $$1)
            .addLayers(EquipmentClientInfo.LayerType.MULE_SADDLE, $$1)
            .addLayers(EquipmentClientInfo.LayerType.SKELETON_HORSE_SADDLE, $$1)
            .addLayers(EquipmentClientInfo.LayerType.ZOMBIE_HORSE_SADDLE, $$1)
            .build()
      );

      for(Entry<DyeColor, ResourceKey<EquipmentAsset>> $$2 : EquipmentAssets.HARNESSES.entrySet()) {
         DyeColor $$3 = (DyeColor)$$2.getKey();
         ResourceKey<EquipmentAsset> $$4 = (ResourceKey)$$2.getValue();
         $$0.accept(
            $$4,
            EquipmentClientInfo.builder()
               .addLayers(
                  EquipmentClientInfo.LayerType.HAPPY_GHAST_BODY,
                  EquipmentClientInfo.Layer.onlyIfDyed(ResourceLocation.withDefaultNamespace($$3.getSerializedName() + "_harness"), false)
               )
               .build()
         );
      }

      for(Entry<DyeColor, ResourceKey<EquipmentAsset>> $$5 : EquipmentAssets.CARPETS.entrySet()) {
         DyeColor $$6 = (DyeColor)$$5.getKey();
         ResourceKey<EquipmentAsset> $$7 = (ResourceKey)$$5.getValue();
         $$0.accept(
            $$7,
            EquipmentClientInfo.builder()
               .addLayers(
                  EquipmentClientInfo.LayerType.LLAMA_BODY, new EquipmentClientInfo.Layer(ResourceLocation.withDefaultNamespace($$6.getSerializedName()))
               )
               .build()
         );
      }

      $$0.accept(
         EquipmentAssets.TRADER_LLAMA,
         EquipmentClientInfo.builder()
            .addLayers(EquipmentClientInfo.LayerType.LLAMA_BODY, new EquipmentClientInfo.Layer(ResourceLocation.withDefaultNamespace("trader_llama")))
            .build()
      );
   }

   private static EquipmentClientInfo onlyHumanoid(String $$0) {
      return EquipmentClientInfo.builder().addHumanoidLayers(ResourceLocation.withDefaultNamespace($$0)).build();
   }

   private static EquipmentClientInfo humanoidAndHorse(String $$0) {
      return EquipmentClientInfo.builder()
         .addHumanoidLayers(ResourceLocation.withDefaultNamespace($$0))
         .addLayers(EquipmentClientInfo.LayerType.HORSE_BODY, EquipmentClientInfo.Layer.leatherDyeable(ResourceLocation.withDefaultNamespace($$0), false))
         .build();
   }

   @Override
   public CompletableFuture<?> run(CachedOutput $$0) {
      Map<ResourceKey<EquipmentAsset>, EquipmentClientInfo> $$1 = new HashMap();
      bootstrap(($$1x, $$2) -> {
         if ($$1.putIfAbsent($$1x, $$2) != null) {
            throw new IllegalStateException("Tried to register equipment asset twice for id: " + $$1x);
         }
      });
      return DataProvider.saveAll($$0, EquipmentClientInfo.CODEC, this.pathProvider::json, $$1);
   }

   @Override
   public String getName() {
      return "Equipment Asset Definitions";
   }
}
