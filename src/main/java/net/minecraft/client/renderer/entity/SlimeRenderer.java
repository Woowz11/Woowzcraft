package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.SlimeModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.SlimeOuterLayer;
import net.minecraft.client.renderer.entity.state.SlimeRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.Slime;

public class SlimeRenderer extends MobRenderer<Slime, SlimeRenderState, SlimeModel> {
   public static final ResourceLocation SLIME_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/slime/slime.png");

   public SlimeRenderer(EntityRendererProvider.Context $$0) {
      super($$0, new SlimeModel($$0.bakeLayer(ModelLayers.SLIME)), 0.25F);
      this.addLayer(new SlimeOuterLayer(this, $$0.getModelSet()));
   }

   protected float getShadowRadius(SlimeRenderState $$0) {
      return (float)$$0.size * 0.25F;
   }

   protected void scale(SlimeRenderState $$0, PoseStack $$1) {
      float $$2 = 0.999F;
      $$1.scale(0.999F, 0.999F, 0.999F);
      $$1.translate(0.0F, 0.001F, 0.0F);
      float $$3 = (float)$$0.size;
      float $$4 = $$0.squish / ($$3 * 0.5F + 1.0F);
      float $$5 = 1.0F / ($$4 + 1.0F);
      $$1.scale($$5 * $$3, 1.0F / $$5 * $$3, $$5 * $$3);
   }

   public ResourceLocation getTextureLocation(SlimeRenderState $$0) {
      return SLIME_LOCATION;
   }

   public SlimeRenderState createRenderState() {
      return new SlimeRenderState();
   }

   public void extractRenderState(Slime $$0, SlimeRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.squish = Mth.lerp($$2, $$0.oSquish, $$0.squish);
      $$1.size = $$0.getSize();
   }
}
