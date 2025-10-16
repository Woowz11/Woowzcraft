package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.LavaSlimeModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.state.SlimeRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.MagmaCube;

public class MagmaCubeRenderer extends MobRenderer<MagmaCube, SlimeRenderState, LavaSlimeModel> {
   private static final ResourceLocation MAGMACUBE_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/slime/magmacube.png");

   public MagmaCubeRenderer(EntityRendererProvider.Context $$0) {
      super($$0, new LavaSlimeModel($$0.bakeLayer(ModelLayers.MAGMA_CUBE)), 0.25F);
   }

   protected int getBlockLightLevel(MagmaCube $$0, BlockPos $$1) {
      return 15;
   }

   public ResourceLocation getTextureLocation(SlimeRenderState $$0) {
      return MAGMACUBE_LOCATION;
   }

   public SlimeRenderState createRenderState() {
      return new SlimeRenderState();
   }

   public void extractRenderState(MagmaCube $$0, SlimeRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.squish = Mth.lerp($$2, $$0.oSquish, $$0.squish);
      $$1.size = $$0.getSize();
   }

   protected float getShadowRadius(SlimeRenderState $$0) {
      return (float)$$0.size * 0.25F;
   }

   protected void scale(SlimeRenderState $$0, PoseStack $$1) {
      int $$2 = $$0.size;
      float $$3 = $$0.squish / ((float)$$2 * 0.5F + 1.0F);
      float $$4 = 1.0F / ($$3 + 1.0F);
      $$1.scale($$4 * (float)$$2, 1.0F / $$4 * (float)$$2, $$4 * (float)$$2);
   }
}
