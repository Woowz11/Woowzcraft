package net.minecraft.client.renderer.entity;

import java.util.Optional;
import java.util.function.Function;
import net.minecraft.client.model.CopperGolemModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.BlockDecorationLayer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.LivingEntityEmissiveLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.CopperGolemRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.coppergolem.CopperGolem;
import net.minecraft.world.entity.animal.coppergolem.CopperGolemOxidationLevels;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;

public class CopperGolemRenderer extends MobRenderer<CopperGolem, CopperGolemRenderState, CopperGolemModel> {
   public CopperGolemRenderer(EntityRendererProvider.Context $$0) {
      super($$0, new CopperGolemModel($$0.bakeLayer(ModelLayers.COPPER_GOLEM)), 0.5F);
      this.addLayer(
         new LivingEntityEmissiveLayer<>(
            this, getEyeTextureLocationProvider(), ($$0x, $$1) -> 1.0F, new CopperGolemModel($$0.bakeLayer(ModelLayers.COPPER_GOLEM)), RenderType::eyes, false
         )
      );
      this.addLayer(new ItemInHandLayer<>(this));
      this.addLayer(new BlockDecorationLayer<>(this, $$0x -> $$0x.blockOnAntenna, this.model::applyBlockOnAntennaTransform));
      this.addLayer(new CustomHeadLayer<>(this, $$0.getModelSet(), $$0.getPlayerSkinRenderCache()));
   }

   public ResourceLocation getTextureLocation(CopperGolemRenderState $$0) {
      return CopperGolemOxidationLevels.getOxidationLevel($$0.weathering).texture();
   }

   private static Function<CopperGolemRenderState, ResourceLocation> getEyeTextureLocationProvider() {
      return $$0 -> CopperGolemOxidationLevels.getOxidationLevel($$0.weathering).eyeTexture();
   }

   public CopperGolemRenderState createRenderState() {
      return new CopperGolemRenderState();
   }

   public void extractRenderState(CopperGolem $$0, CopperGolemRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      ArmedEntityRenderState.extractArmedEntityRenderState($$0, $$1, this.itemModelResolver);
      $$1.weathering = $$0.getWeatherState();
      $$1.copperGolemState = $$0.getState();
      $$1.idleAnimationState.copyFrom($$0.getIdleAnimationState());
      $$1.interactionGetItem.copyFrom($$0.getInteractionGetItemAnimationState());
      $$1.interactionGetNoItem.copyFrom($$0.getInteractionGetNoItemAnimationState());
      $$1.interactionDropItem.copyFrom($$0.getInteractionDropItemAnimationState());
      $$1.interactionDropNoItem.copyFrom($$0.getInteractionDropNoItemAnimationState());
      $$1.blockOnAntenna = Optional.of($$0.getItemBySlot(CopperGolem.EQUIPMENT_SLOT_ANTENNA)).flatMap($$0x -> {
         Item $$1xx = $$0x.getItem();
         if ($$1xx instanceof BlockItem $$2xx) {
            BlockItemStateProperties $$4 = $$0x.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY);
            return Optional.of($$4.apply($$2xx.getBlock().defaultBlockState()));
         } else {
            return Optional.empty();
         }
      });
   }
}
