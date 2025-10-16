package net.minecraft.client.renderer.entity;

import com.google.common.collect.Maps;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.Util;
import net.minecraft.client.model.CowModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.MushroomCowMushroomLayer;
import net.minecraft.client.renderer.entity.state.MushroomCowRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.MushroomCow;

public class MushroomCowRenderer extends AgeableMobRenderer<MushroomCow, MushroomCowRenderState, CowModel> {
   private static final Map<MushroomCow.Variant, ResourceLocation> TEXTURES = Util.make(Maps.<MushroomCow.Variant, ResourceLocation>newHashMap(), $$0 -> {
      $$0.put(MushroomCow.Variant.BROWN, ResourceLocation.withDefaultNamespace("textures/entity/cow/brown_mooshroom.png"));
      $$0.put(MushroomCow.Variant.RED, ResourceLocation.withDefaultNamespace("textures/entity/cow/red_mooshroom.png"));
   });

   public MushroomCowRenderer(EntityRendererProvider.Context $$0) {
      super($$0, new CowModel($$0.bakeLayer(ModelLayers.MOOSHROOM)), new CowModel($$0.bakeLayer(ModelLayers.MOOSHROOM_BABY)), 0.7F);
      this.addLayer(new MushroomCowMushroomLayer(this, $$0.getBlockRenderDispatcher()));
   }

   public ResourceLocation getTextureLocation(MushroomCowRenderState $$0) {
      return (ResourceLocation)TEXTURES.get($$0.variant);
   }

   public MushroomCowRenderState createRenderState() {
      return new MushroomCowRenderState();
   }

   public void extractRenderState(MushroomCow $$0, MushroomCowRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.variant = $$0.getVariant();
   }
}
