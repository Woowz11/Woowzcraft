package net.minecraft.client.model;

import java.util.Map.Entry;
import java.util.function.UnaryOperator;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LlamaRenderState;
import net.minecraft.util.Mth;

public class LlamaModel extends EntityModel<LlamaRenderState> {
   public static final MeshTransformer BABY_TRANSFORMER = LlamaModel::transformToBaby;
   private final ModelPart head;
   private final ModelPart rightHindLeg;
   private final ModelPart leftHindLeg;
   private final ModelPart rightFrontLeg;
   private final ModelPart leftFrontLeg;
   private final ModelPart rightChest;
   private final ModelPart leftChest;

   public LlamaModel(ModelPart $$0) {
      super($$0);
      this.head = $$0.getChild("head");
      this.rightChest = $$0.getChild("right_chest");
      this.leftChest = $$0.getChild("left_chest");
      this.rightHindLeg = $$0.getChild("right_hind_leg");
      this.leftHindLeg = $$0.getChild("left_hind_leg");
      this.rightFrontLeg = $$0.getChild("right_front_leg");
      this.leftFrontLeg = $$0.getChild("left_front_leg");
   }

   public static LayerDefinition createBodyLayer(CubeDeformation $$0) {
      MeshDefinition $$1 = new MeshDefinition();
      PartDefinition $$2 = $$1.getRoot();
      $$2.addOrReplaceChild(
         "head",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-2.0F, -14.0F, -10.0F, 4.0F, 4.0F, 9.0F, $$0)
            .texOffs(0, 14)
            .addBox("neck", -4.0F, -16.0F, -6.0F, 8.0F, 18.0F, 6.0F, $$0)
            .texOffs(17, 0)
            .addBox("ear", -4.0F, -19.0F, -4.0F, 3.0F, 3.0F, 2.0F, $$0)
            .texOffs(17, 0)
            .addBox("ear", 1.0F, -19.0F, -4.0F, 3.0F, 3.0F, 2.0F, $$0),
         PartPose.offset(0.0F, 7.0F, -6.0F)
      );
      $$2.addOrReplaceChild(
         "body",
         CubeListBuilder.create().texOffs(29, 0).addBox(-6.0F, -10.0F, -7.0F, 12.0F, 18.0F, 10.0F, $$0),
         PartPose.offsetAndRotation(0.0F, 5.0F, 2.0F, (float) (Math.PI / 2), 0.0F, 0.0F)
      );
      $$2.addOrReplaceChild(
         "right_chest",
         CubeListBuilder.create().texOffs(45, 28).addBox(-3.0F, 0.0F, 0.0F, 8.0F, 8.0F, 3.0F, $$0),
         PartPose.offsetAndRotation(-8.5F, 3.0F, 3.0F, 0.0F, (float) (Math.PI / 2), 0.0F)
      );
      $$2.addOrReplaceChild(
         "left_chest",
         CubeListBuilder.create().texOffs(45, 41).addBox(-3.0F, 0.0F, 0.0F, 8.0F, 8.0F, 3.0F, $$0),
         PartPose.offsetAndRotation(5.5F, 3.0F, 3.0F, 0.0F, (float) (Math.PI / 2), 0.0F)
      );
      int $$3 = 4;
      int $$4 = 14;
      CubeListBuilder $$5 = CubeListBuilder.create().texOffs(29, 29).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 14.0F, 4.0F, $$0);
      $$2.addOrReplaceChild("right_hind_leg", $$5, PartPose.offset(-3.5F, 10.0F, 6.0F));
      $$2.addOrReplaceChild("left_hind_leg", $$5, PartPose.offset(3.5F, 10.0F, 6.0F));
      $$2.addOrReplaceChild("right_front_leg", $$5, PartPose.offset(-3.5F, 10.0F, -5.0F));
      $$2.addOrReplaceChild("left_front_leg", $$5, PartPose.offset(3.5F, 10.0F, -5.0F));
      return LayerDefinition.create($$1, 128, 64);
   }

   private static MeshDefinition transformToBaby(MeshDefinition $$0) {
      float $$1 = 2.0F;
      float $$2 = 0.7F;
      float $$3 = 1.1F;
      UnaryOperator<PartPose> $$4 = $$0x -> $$0x.translated(0.0F, 21.0F, 3.52F).scaled(0.71428573F, 0.64935064F, 0.7936508F);
      UnaryOperator<PartPose> $$5 = $$0x -> $$0x.translated(0.0F, 33.0F, 0.0F).scaled(0.625F, 0.45454544F, 0.45454544F);
      UnaryOperator<PartPose> $$6 = $$0x -> $$0x.translated(0.0F, 33.0F, 0.0F).scaled(0.45454544F, 0.41322312F, 0.45454544F);
      MeshDefinition $$7 = new MeshDefinition();

      for(Entry<String, PartDefinition> $$8 : $$0.getRoot().getChildren()) {
         String $$9 = (String)$$8.getKey();
         PartDefinition $$10 = (PartDefinition)$$8.getValue();

         UnaryOperator<PartPose> $$11 = switch($$9) {
            case "head" -> $$4;
            case "body" -> $$5;
            default -> $$6;
         };
         $$7.getRoot().addOrReplaceChild($$9, $$10.transformed($$11));
      }

      return $$7;
   }

   public void setupAnim(LlamaRenderState $$0) {
      super.setupAnim($$0);
      this.head.xRot = $$0.xRot * (float) (Math.PI / 180.0);
      this.head.yRot = $$0.yRot * (float) (Math.PI / 180.0);
      float $$1 = $$0.walkAnimationSpeed;
      float $$2 = $$0.walkAnimationPos;
      this.rightHindLeg.xRot = Mth.cos($$2 * 0.6662F) * 1.4F * $$1;
      this.leftHindLeg.xRot = Mth.cos($$2 * 0.6662F + (float) Math.PI) * 1.4F * $$1;
      this.rightFrontLeg.xRot = Mth.cos($$2 * 0.6662F + (float) Math.PI) * 1.4F * $$1;
      this.leftFrontLeg.xRot = Mth.cos($$2 * 0.6662F) * 1.4F * $$1;
      this.rightChest.visible = $$0.hasChest;
      this.leftChest.visible = $$0.hasChest;
   }
}
