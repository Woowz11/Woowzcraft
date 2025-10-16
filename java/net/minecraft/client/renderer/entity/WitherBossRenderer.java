package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.WitherBossModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.WitherArmorLayer;
import net.minecraft.client.renderer.entity.state.WitherRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.boss.wither.WitherBoss;

public class WitherBossRenderer extends MobRenderer<WitherBoss, WitherRenderState, WitherBossModel> {
   private static final ResourceLocation WITHER_INVULNERABLE_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/wither/wither_invulnerable.png");
   private static final ResourceLocation WITHER_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/wither/wither.png");

   public WitherBossRenderer(EntityRendererProvider.Context $$0) {
      super($$0, new WitherBossModel($$0.bakeLayer(ModelLayers.WITHER)), 1.0F);
      this.addLayer(new WitherArmorLayer(this, $$0.getModelSet()));
   }

   protected int getBlockLightLevel(WitherBoss $$0, BlockPos $$1) {
      return 15;
   }

   public ResourceLocation getTextureLocation(WitherRenderState $$0) {
      int $$1 = Mth.floor($$0.invulnerableTicks);
      return $$1 > 0 && ($$1 > 80 || $$1 / 5 % 2 != 1) ? WITHER_INVULNERABLE_LOCATION : WITHER_LOCATION;
   }

   public WitherRenderState createRenderState() {
      return new WitherRenderState();
   }

   protected void scale(WitherRenderState $$0, PoseStack $$1) {
      float $$2 = 2.0F;
      if ($$0.invulnerableTicks > 0.0F) {
         $$2 -= $$0.invulnerableTicks / 220.0F * 0.5F;
      }

      $$1.scale($$2, $$2, $$2);
   }

   public void extractRenderState(WitherBoss $$0, WitherRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      int $$3 = $$0.getInvulnerableTicks();
      $$1.invulnerableTicks = $$3 > 0 ? (float)$$3 - $$2 : 0.0F;
      System.arraycopy($$0.getHeadXRots(), 0, $$1.xHeadRots, 0, $$1.xHeadRots.length);
      System.arraycopy($$0.getHeadYRots(), 0, $$1.yHeadRots, 0, $$1.yHeadRots.length);
      $$1.isPowered = $$0.isPowered();
   }
}
