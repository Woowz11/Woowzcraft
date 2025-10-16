package net.minecraft.client.model;

import java.util.Set;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.ChickenRenderState;
import net.minecraft.util.Mth;

public class ChickenModel extends EntityModel<ChickenRenderState> {
   public static final String RED_THING = "red_thing";
   public static final float Y_OFFSET = 16.0F;
   public static final MeshTransformer BABY_TRANSFORMER = new BabyModelTransform(false, 5.0F, 2.0F, 2.0F, 1.99F, 24.0F, Set.of("head", "beak", "red_thing"));
   private final ModelPart head;
   private final ModelPart rightLeg;
   private final ModelPart leftLeg;
   private final ModelPart rightWing;
   private final ModelPart leftWing;

   public ChickenModel(ModelPart $$0) {
      super($$0);
      this.head = $$0.getChild("head");
      this.rightLeg = $$0.getChild("right_leg");
      this.leftLeg = $$0.getChild("left_leg");
      this.rightWing = $$0.getChild("right_wing");
      this.leftWing = $$0.getChild("left_wing");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition $$0 = createBaseChickenModel();
      return LayerDefinition.create($$0, 64, 32);
   }

   protected static MeshDefinition createBaseChickenModel() {
      MeshDefinition $$0 = new MeshDefinition();
      PartDefinition $$1 = $$0.getRoot();
      PartDefinition $$2 = $$1.addOrReplaceChild(
         "head", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, -6.0F, -2.0F, 4.0F, 6.0F, 3.0F), PartPose.offset(0.0F, 15.0F, -4.0F)
      );
      $$2.addOrReplaceChild("beak", CubeListBuilder.create().texOffs(14, 0).addBox(-2.0F, -4.0F, -4.0F, 4.0F, 2.0F, 2.0F), PartPose.ZERO);
      $$2.addOrReplaceChild("red_thing", CubeListBuilder.create().texOffs(14, 4).addBox(-1.0F, -2.0F, -3.0F, 2.0F, 2.0F, 2.0F), PartPose.ZERO);
      $$1.addOrReplaceChild(
         "body",
         CubeListBuilder.create().texOffs(0, 9).addBox(-3.0F, -4.0F, -3.0F, 6.0F, 8.0F, 6.0F),
         PartPose.offsetAndRotation(0.0F, 16.0F, 0.0F, (float) (Math.PI / 2), 0.0F, 0.0F)
      );
      CubeListBuilder $$3 = CubeListBuilder.create().texOffs(26, 0).addBox(-1.0F, 0.0F, -3.0F, 3.0F, 5.0F, 3.0F);
      $$1.addOrReplaceChild("right_leg", $$3, PartPose.offset(-2.0F, 19.0F, 1.0F));
      $$1.addOrReplaceChild("left_leg", $$3, PartPose.offset(1.0F, 19.0F, 1.0F));
      $$1.addOrReplaceChild(
         "right_wing", CubeListBuilder.create().texOffs(24, 13).addBox(0.0F, 0.0F, -3.0F, 1.0F, 4.0F, 6.0F), PartPose.offset(-4.0F, 13.0F, 0.0F)
      );
      $$1.addOrReplaceChild(
         "left_wing", CubeListBuilder.create().texOffs(24, 13).addBox(-1.0F, 0.0F, -3.0F, 1.0F, 4.0F, 6.0F), PartPose.offset(4.0F, 13.0F, 0.0F)
      );
      return $$0;
   }

   public void setupAnim(ChickenRenderState $$0) {
      super.setupAnim($$0);
      float $$1 = (Mth.sin($$0.flap) + 1.0F) * $$0.flapSpeed;
      this.head.xRot = $$0.xRot * (float) (Math.PI / 180.0);
      this.head.yRot = $$0.yRot * (float) (Math.PI / 180.0);
      float $$2 = $$0.walkAnimationSpeed;
      float $$3 = $$0.walkAnimationPos;
      this.rightLeg.xRot = Mth.cos($$3 * 0.6662F) * 1.4F * $$2;
      this.leftLeg.xRot = Mth.cos($$3 * 0.6662F + (float) Math.PI) * 1.4F * $$2;
      this.rightWing.zRot = $$1;
      this.leftWing.zRot = -$$1;
   }
}
