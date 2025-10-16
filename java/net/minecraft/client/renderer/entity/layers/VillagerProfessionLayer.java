package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.io.IOException;
import java.util.Optional;
import java.util.function.UnaryOperator;
import net.minecraft.Util;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.VillagerLikeModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.VillagerDataHolderRenderState;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.resources.metadata.animation.VillagerMetadataSection;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerType;

public class VillagerProfessionLayer<S extends LivingEntityRenderState & VillagerDataHolderRenderState, M extends EntityModel<S> & VillagerLikeModel>
   extends RenderLayer<S, M> {
   private static final Int2ObjectMap<ResourceLocation> LEVEL_LOCATIONS = Util.make(new Int2ObjectOpenHashMap<>(), $$0 -> {
      $$0.put(1, ResourceLocation.withDefaultNamespace("stone"));
      $$0.put(2, ResourceLocation.withDefaultNamespace("iron"));
      $$0.put(3, ResourceLocation.withDefaultNamespace("gold"));
      $$0.put(4, ResourceLocation.withDefaultNamespace("emerald"));
      $$0.put(5, ResourceLocation.withDefaultNamespace("diamond"));
   });
   private final Object2ObjectMap<ResourceKey<VillagerType>, VillagerMetadataSection.Hat> typeHatCache = new Object2ObjectOpenHashMap<>();
   private final Object2ObjectMap<ResourceKey<VillagerProfession>, VillagerMetadataSection.Hat> professionHatCache = new Object2ObjectOpenHashMap<>();
   private final ResourceManager resourceManager;
   private final String path;
   private final M noHatModel;
   private final M noHatBabyModel;

   public VillagerProfessionLayer(RenderLayerParent<S, M> $$0, ResourceManager $$1, String $$2, M $$3, M $$4) {
      super($$0);
      this.resourceManager = $$1;
      this.path = $$2;
      this.noHatModel = $$3;
      this.noHatBabyModel = $$4;
   }

   public void submit(PoseStack $$0, SubmitNodeCollector $$1, int $$2, S $$3, float $$4, float $$5) {
      if (!$$3.isInvisible) {
         VillagerData $$6 = $$3.getVillagerData();
         if ($$6 != null) {
            Holder<VillagerType> $$7 = $$6.type();
            Holder<VillagerProfession> $$8 = $$6.profession();
            VillagerMetadataSection.Hat $$9 = this.getHatData(this.typeHatCache, "type", $$7);
            VillagerMetadataSection.Hat $$10 = this.getHatData(this.professionHatCache, "profession", $$8);
            M $$11 = this.getParentModel();
            ResourceLocation $$12 = this.getResourceLocation("type", $$7);
            boolean $$13 = $$10 == VillagerMetadataSection.Hat.NONE || $$10 == VillagerMetadataSection.Hat.PARTIAL && $$9 != VillagerMetadataSection.Hat.FULL;
            M $$14 = $$3.isBaby ? this.noHatBabyModel : this.noHatModel;
            renderColoredCutoutModel($$13 ? $$11 : $$14, $$12, $$0, $$1, $$2, $$3, -1, 1);
            if (!$$8.is(VillagerProfession.NONE) && !$$3.isBaby) {
               ResourceLocation $$15 = this.getResourceLocation("profession", $$8);
               renderColoredCutoutModel($$11, $$15, $$0, $$1, $$2, $$3, -1, 2);
               if (!$$8.is(VillagerProfession.NITWIT)) {
                  ResourceLocation $$16 = this.getResourceLocation("profession_level", LEVEL_LOCATIONS.get(Mth.clamp($$6.level(), 1, LEVEL_LOCATIONS.size())));
                  renderColoredCutoutModel($$11, $$16, $$0, $$1, $$2, $$3, -1, 3);
               }
            }
         }
      }
   }

   private ResourceLocation getResourceLocation(String $$0, ResourceLocation $$1) {
      return $$1.withPath((UnaryOperator<String>)($$1x -> "textures/entity/" + this.path + "/" + $$0 + "/" + $$1x + ".png"));
   }

   private ResourceLocation getResourceLocation(String $$0, Holder<?> $$1) {
      return (ResourceLocation)$$1.unwrapKey().map($$1x -> this.getResourceLocation($$0, $$1x.location())).orElse(MissingTextureAtlasSprite.getLocation());
   }

   public <K> VillagerMetadataSection.Hat getHatData(Object2ObjectMap<ResourceKey<K>, VillagerMetadataSection.Hat> $$0, String $$1, Holder<K> $$2) {
      ResourceKey<K> $$3 = (ResourceKey)$$2.unwrapKey().orElse(null);
      return $$3 == null
         ? VillagerMetadataSection.Hat.NONE
         : $$0.computeIfAbsent(
            $$3, $$2x -> (VillagerMetadataSection.Hat)this.resourceManager.getResource(this.getResourceLocation($$1, $$3.location())).flatMap($$0xx -> {
                  try {
                     return $$0xx.metadata().getSection(VillagerMetadataSection.TYPE).map(VillagerMetadataSection::hat);
                  } catch (IOException var2xx) {
                     return Optional.empty();
                  }
               }).orElse(VillagerMetadataSection.Hat.NONE)
         );
   }
}
