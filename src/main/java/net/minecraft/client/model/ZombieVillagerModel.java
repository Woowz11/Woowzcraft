package net.minecraft.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.state.ZombieVillagerRenderState;
import net.minecraft.world.entity.HumanoidArm;

public class ZombieVillagerModel<S extends ZombieVillagerRenderState> extends HumanoidModel<S> implements VillagerLikeModel<S> {
   public ZombieVillagerModel(ModelPart $$0) {
      super($$0);
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition $$0 = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
      PartDefinition $$1 = $$0.getRoot();
      PartDefinition $$2 = $$1.addOrReplaceChild(
         "head",
         new CubeListBuilder().texOffs(0, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F).texOffs(24, 0).addBox(-1.0F, -3.0F, -6.0F, 2.0F, 4.0F, 2.0F),
         PartPose.ZERO
      );
      PartDefinition $$3 = $$2.addOrReplaceChild(
         "hat", CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F, new CubeDeformation(0.5F)), PartPose.ZERO
      );
      $$3.addOrReplaceChild(
         "hat_rim",
         CubeListBuilder.create().texOffs(30, 47).addBox(-8.0F, -8.0F, -6.0F, 16.0F, 16.0F, 1.0F),
         PartPose.rotation((float) (-Math.PI / 2), 0.0F, 0.0F)
      );
      $$1.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(16, 20)
            .addBox(-4.0F, 0.0F, -3.0F, 8.0F, 12.0F, 6.0F)
            .texOffs(0, 38)
            .addBox(-4.0F, 0.0F, -3.0F, 8.0F, 20.0F, 6.0F, new CubeDeformation(0.05F)),
         PartPose.ZERO
      );
      $$1.addOrReplaceChild(
         "right_arm", CubeListBuilder.create().texOffs(44, 22).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(-5.0F, 2.0F, 0.0F)
      );
      $$1.addOrReplaceChild(
         "left_arm", CubeListBuilder.create().texOffs(44, 22).mirror().addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(5.0F, 2.0F, 0.0F)
      );
      $$1.addOrReplaceChild(
         "right_leg", CubeListBuilder.create().texOffs(0, 22).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(-2.0F, 12.0F, 0.0F)
      );
      $$1.addOrReplaceChild(
         "left_leg", CubeListBuilder.create().texOffs(0, 22).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(2.0F, 12.0F, 0.0F)
      );
      return LayerDefinition.create($$0, 64, 64);
   }

   public static LayerDefinition createNoHatLayer() {
      return createBodyLayer().apply($$0 -> {
         $$0.getRoot().clearChild("head").clearRecursively();
         return $$0;
      });
   }

   public static ArmorModelSet<LayerDefinition> createArmorLayerSet(CubeDeformation $$0, CubeDeformation $$1) {
      return createArmorMeshSet(ZombieVillagerModel::createBaseArmorMesh, $$0, $$1).map($$0x -> LayerDefinition.create($$0x, 64, 32));
   }

   private static MeshDefinition createBaseArmorMesh(CubeDeformation $$0) {
      MeshDefinition $$1 = HumanoidModel.createMesh($$0, 0.0F);
      PartDefinition $$2 = $$1.getRoot();
      PartDefinition $$3 = $$2.addOrReplaceChild(
         "head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 8.0F, 8.0F, $$0), PartPose.ZERO
      );
      $$2.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, $$0.extend(0.1F)), PartPose.ZERO);
      $$2.addOrReplaceChild(
         "right_leg",
         CubeListBuilder.create().texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, $$0.extend(0.1F)),
         PartPose.offset(-2.0F, 12.0F, 0.0F)
      );
      $$2.addOrReplaceChild(
         "left_leg",
         CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, $$0.extend(0.1F)),
         PartPose.offset(2.0F, 12.0F, 0.0F)
      );
      $$3.getChild("hat").addOrReplaceChild("hat_rim", CubeListBuilder.create(), PartPose.ZERO);
      return $$1;
   }

   public void setupAnim(S $$0) {
      super.setupAnim($$0);
      float $$1 = $$0.attackTime;
      AnimationUtils.animateZombieArms(this.leftArm, this.rightArm, $$0.isAggressive, $$1, $$0.ageInTicks);
   }

   public void translateToArms(ZombieVillagerRenderState $$0, PoseStack $$1) {
      this.translateToHand($$0, HumanoidArm.RIGHT, $$1);
   }
}
