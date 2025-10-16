package net.minecraft.client.renderer.entity;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.Map;
import net.minecraft.client.model.PandaModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.PandaHoldsItemLayer;
import net.minecraft.client.renderer.entity.state.HoldingEntityRenderState;
import net.minecraft.client.renderer.entity.state.PandaRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Panda;

public class PandaRenderer extends AgeableMobRenderer<Panda, PandaRenderState, PandaModel> {
   private static final Map<Panda.Gene, ResourceLocation> TEXTURES = Maps.newEnumMap(
      Map.of(
         Panda.Gene.NORMAL,
         ResourceLocation.withDefaultNamespace("textures/entity/panda/panda.png"),
         Panda.Gene.LAZY,
         ResourceLocation.withDefaultNamespace("textures/entity/panda/lazy_panda.png"),
         Panda.Gene.WORRIED,
         ResourceLocation.withDefaultNamespace("textures/entity/panda/worried_panda.png"),
         Panda.Gene.PLAYFUL,
         ResourceLocation.withDefaultNamespace("textures/entity/panda/playful_panda.png"),
         Panda.Gene.BROWN,
         ResourceLocation.withDefaultNamespace("textures/entity/panda/brown_panda.png"),
         Panda.Gene.WEAK,
         ResourceLocation.withDefaultNamespace("textures/entity/panda/weak_panda.png"),
         Panda.Gene.AGGRESSIVE,
         ResourceLocation.withDefaultNamespace("textures/entity/panda/aggressive_panda.png")
      )
   );

   public PandaRenderer(EntityRendererProvider.Context $$0) {
      super($$0, new PandaModel($$0.bakeLayer(ModelLayers.PANDA)), new PandaModel($$0.bakeLayer(ModelLayers.PANDA_BABY)), 0.9F);
      this.addLayer(new PandaHoldsItemLayer(this));
   }

   public ResourceLocation getTextureLocation(PandaRenderState $$0) {
      return (ResourceLocation)TEXTURES.getOrDefault($$0.variant, (ResourceLocation)TEXTURES.get(Panda.Gene.NORMAL));
   }

   public PandaRenderState createRenderState() {
      return new PandaRenderState();
   }

   public void extractRenderState(Panda $$0, PandaRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      HoldingEntityRenderState.extractHoldingEntityRenderState($$0, $$1, this.itemModelResolver);
      $$1.variant = $$0.getVariant();
      $$1.isUnhappy = $$0.getUnhappyCounter() > 0;
      $$1.isSneezing = $$0.isSneezing();
      $$1.sneezeTime = $$0.getSneezeCounter();
      $$1.isEating = $$0.isEating();
      $$1.isScared = $$0.isScared();
      $$1.isSitting = $$0.isSitting();
      $$1.sitAmount = $$0.getSitAmount($$2);
      $$1.lieOnBackAmount = $$0.getLieOnBackAmount($$2);
      $$1.rollAmount = $$0.isBaby() ? 0.0F : $$0.getRollAmount($$2);
      $$1.rollTime = $$0.rollCounter > 0 ? (float)$$0.rollCounter + $$2 : 0.0F;
   }

   protected void setupRotations(PandaRenderState $$0, PoseStack $$1, float $$2, float $$3) {
      super.setupRotations($$0, $$1, $$2, $$3);
      if ($$0.rollTime > 0.0F) {
         float $$4 = Mth.frac($$0.rollTime);
         int $$5 = Mth.floor($$0.rollTime);
         int $$6 = $$5 + 1;
         float $$7 = 7.0F;
         float $$8 = $$0.isBaby ? 0.3F : 0.8F;
         if ((float)$$5 < 8.0F) {
            float $$9 = 90.0F * (float)$$5 / 7.0F;
            float $$10 = 90.0F * (float)$$6 / 7.0F;
            float $$11 = this.getAngle($$9, $$10, $$6, $$4, 8.0F);
            $$1.translate(0.0F, ($$8 + 0.2F) * ($$11 / 90.0F), 0.0F);
            $$1.mulPose(Axis.XP.rotationDegrees(-$$11));
         } else if ((float)$$5 < 16.0F) {
            float $$12 = ((float)$$5 - 8.0F) / 7.0F;
            float $$13 = 90.0F + 90.0F * $$12;
            float $$14 = 90.0F + 90.0F * ((float)$$6 - 8.0F) / 7.0F;
            float $$15 = this.getAngle($$13, $$14, $$6, $$4, 16.0F);
            $$1.translate(0.0F, $$8 + 0.2F + ($$8 - 0.2F) * ($$15 - 90.0F) / 90.0F, 0.0F);
            $$1.mulPose(Axis.XP.rotationDegrees(-$$15));
         } else if ((float)$$5 < 24.0F) {
            float $$16 = ((float)$$5 - 16.0F) / 7.0F;
            float $$17 = 180.0F + 90.0F * $$16;
            float $$18 = 180.0F + 90.0F * ((float)$$6 - 16.0F) / 7.0F;
            float $$19 = this.getAngle($$17, $$18, $$6, $$4, 24.0F);
            $$1.translate(0.0F, $$8 + $$8 * (270.0F - $$19) / 90.0F, 0.0F);
            $$1.mulPose(Axis.XP.rotationDegrees(-$$19));
         } else if ($$5 < 32) {
            float $$20 = ((float)$$5 - 24.0F) / 7.0F;
            float $$21 = 270.0F + 90.0F * $$20;
            float $$22 = 270.0F + 90.0F * ((float)$$6 - 24.0F) / 7.0F;
            float $$23 = this.getAngle($$21, $$22, $$6, $$4, 32.0F);
            $$1.translate(0.0F, $$8 * ((360.0F - $$23) / 90.0F), 0.0F);
            $$1.mulPose(Axis.XP.rotationDegrees(-$$23));
         }
      }

      float $$24 = $$0.sitAmount;
      if ($$24 > 0.0F) {
         $$1.translate(0.0F, 0.8F * $$24, 0.0F);
         $$1.mulPose(Axis.XP.rotationDegrees(Mth.lerp($$24, $$0.xRot, $$0.xRot + 90.0F)));
         $$1.translate(0.0F, -1.0F * $$24, 0.0F);
         if ($$0.isScared) {
            float $$25 = (float)(Math.cos((double)($$0.ageInTicks * 1.25F)) * Math.PI * 0.05F);
            $$1.mulPose(Axis.YP.rotationDegrees($$25));
            if ($$0.isBaby) {
               $$1.translate(0.0F, 0.8F, 0.55F);
            }
         }
      }

      float $$26 = $$0.lieOnBackAmount;
      if ($$26 > 0.0F) {
         float $$27 = $$0.isBaby ? 0.5F : 1.3F;
         $$1.translate(0.0F, $$27 * $$26, 0.0F);
         $$1.mulPose(Axis.XP.rotationDegrees(Mth.lerp($$26, $$0.xRot, $$0.xRot + 180.0F)));
      }
   }

   private float getAngle(float $$0, float $$1, int $$2, float $$3, float $$4) {
      return (float)$$2 < $$4 ? Mth.lerp($$3, $$0, $$1) : $$0;
   }
}
