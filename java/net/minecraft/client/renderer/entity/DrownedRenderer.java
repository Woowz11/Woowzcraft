package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.DrownedModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.DrownedOuterLayer;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class DrownedRenderer extends AbstractZombieRenderer<Drowned, ZombieRenderState, DrownedModel> {
   private static final ResourceLocation DROWNED_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/zombie/drowned.png");

   public DrownedRenderer(EntityRendererProvider.Context $$0) {
      super(
         $$0,
         new DrownedModel($$0.bakeLayer(ModelLayers.DROWNED)),
         new DrownedModel($$0.bakeLayer(ModelLayers.DROWNED_BABY)),
         ArmorModelSet.bake(ModelLayers.DROWNED_ARMOR, $$0.getModelSet(), DrownedModel::new),
         ArmorModelSet.bake(ModelLayers.DROWNED_BABY_ARMOR, $$0.getModelSet(), DrownedModel::new)
      );
      this.addLayer(new DrownedOuterLayer(this, $$0.getModelSet()));
   }

   public ZombieRenderState createRenderState() {
      return new ZombieRenderState();
   }

   @Override
   public ResourceLocation getTextureLocation(ZombieRenderState $$0) {
      return DROWNED_LOCATION;
   }

   protected void setupRotations(ZombieRenderState $$0, PoseStack $$1, float $$2, float $$3) {
      super.setupRotations($$0, $$1, $$2, $$3);
      float $$4 = $$0.swimAmount;
      if ($$4 > 0.0F) {
         float $$5 = -10.0F - $$0.xRot;
         float $$6 = Mth.lerp($$4, 0.0F, $$5);
         $$1.rotateAround(Axis.XP.rotationDegrees($$6), 0.0F, $$0.boundingBoxHeight / 2.0F / $$3, 0.0F);
      }
   }

   protected HumanoidModel.ArmPose getArmPose(Drowned $$0, HumanoidArm $$1) {
      ItemStack $$2 = $$0.getItemHeldByArm($$1);
      return $$0.getMainArm() == $$1 && $$0.isAggressive() && $$2.is(Items.TRIDENT) ? HumanoidModel.ArmPose.THROW_SPEAR : HumanoidModel.ArmPose.EMPTY;
   }
}
