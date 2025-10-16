package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.SpinAttackEffectModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class SpinAttackEffectLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
   public static final ResourceLocation TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/trident_riptide.png");
   private final SpinAttackEffectModel model;

   public SpinAttackEffectLayer(RenderLayerParent<AvatarRenderState, PlayerModel> $$0, EntityModelSet $$1) {
      super($$0);
      this.model = new SpinAttackEffectModel($$1.bakeLayer(ModelLayers.PLAYER_SPIN_ATTACK));
   }

   public void submit(PoseStack $$0, SubmitNodeCollector $$1, int $$2, AvatarRenderState $$3, float $$4, float $$5) {
      if ($$3.isAutoSpinAttack) {
         $$1.submitModel(this.model, $$3, $$0, this.model.renderType(TEXTURE), $$2, OverlayTexture.NO_OVERLAY, $$3.outlineColor, null);
      }
   }
}
