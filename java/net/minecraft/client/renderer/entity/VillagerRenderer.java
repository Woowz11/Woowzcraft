package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.VillagerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.CrossedArmsItemLayer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.VillagerProfessionLayer;
import net.minecraft.client.renderer.entity.state.HoldingEntityRenderState;
import net.minecraft.client.renderer.entity.state.VillagerRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.npc.Villager;

public class VillagerRenderer extends AgeableMobRenderer<Villager, VillagerRenderState, VillagerModel> {
   private static final ResourceLocation VILLAGER_BASE_SKIN = ResourceLocation.withDefaultNamespace("textures/entity/villager/villager.png");
   public static final CustomHeadLayer.Transforms CUSTOM_HEAD_TRANSFORMS = new CustomHeadLayer.Transforms(-0.1171875F, -0.07421875F, 1.0F);

   public VillagerRenderer(EntityRendererProvider.Context $$0) {
      super($$0, new VillagerModel($$0.bakeLayer(ModelLayers.VILLAGER)), new VillagerModel($$0.bakeLayer(ModelLayers.VILLAGER_BABY)), 0.5F);
      this.addLayer(new CustomHeadLayer<>(this, $$0.getModelSet(), $$0.getPlayerSkinRenderCache(), CUSTOM_HEAD_TRANSFORMS));
      this.addLayer(
         new VillagerProfessionLayer<>(
            this,
            $$0.getResourceManager(),
            "villager",
            new VillagerModel($$0.bakeLayer(ModelLayers.VILLAGER_NO_HAT)),
            new VillagerModel($$0.bakeLayer(ModelLayers.VILLAGER_BABY_NO_HAT))
         )
      );
      this.addLayer(new CrossedArmsItemLayer<>(this));
   }

   public ResourceLocation getTextureLocation(VillagerRenderState $$0) {
      return VILLAGER_BASE_SKIN;
   }

   protected float getShadowRadius(VillagerRenderState $$0) {
      float $$1 = super.getShadowRadius($$0);
      return $$0.isBaby ? $$1 * 0.5F : $$1;
   }

   public VillagerRenderState createRenderState() {
      return new VillagerRenderState();
   }

   public void extractRenderState(Villager $$0, VillagerRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      HoldingEntityRenderState.extractHoldingEntityRenderState($$0, $$1, this.itemModelResolver);
      $$1.isUnhappy = $$0.getUnhappyCounter() > 0;
      $$1.villagerData = $$0.getVillagerData();
   }
}
