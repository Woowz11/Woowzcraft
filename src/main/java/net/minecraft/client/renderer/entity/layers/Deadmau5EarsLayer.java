package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerEarsModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;

public class Deadmau5EarsLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
   private final HumanoidModel<AvatarRenderState> model;

   public Deadmau5EarsLayer(RenderLayerParent<AvatarRenderState, PlayerModel> $$0, EntityModelSet $$1) {
      super($$0);
      this.model = new PlayerEarsModel($$1.bakeLayer(ModelLayers.PLAYER_EARS));
   }

   public void submit(PoseStack $$0, SubmitNodeCollector $$1, int $$2, AvatarRenderState $$3, float $$4, float $$5) {
      if ($$3.showExtraEars && !$$3.isInvisible) {
         int $$6 = LivingEntityRenderer.getOverlayCoords($$3, 0.0F);
         $$1.submitModel(this.model, $$3, $$0, RenderType.entitySolid($$3.skin.body().texturePath()), $$2, $$6, $$3.outlineColor, null);
      }
   }
}
