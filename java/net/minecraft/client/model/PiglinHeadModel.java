package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.MeshDefinition;

public class PiglinHeadModel extends SkullModelBase {
   private final ModelPart head;
   private final ModelPart leftEar;
   private final ModelPart rightEar;

   public PiglinHeadModel(ModelPart $$0) {
      super($$0);
      this.head = $$0.getChild("head");
      this.leftEar = this.head.getChild("left_ear");
      this.rightEar = this.head.getChild("right_ear");
   }

   public static MeshDefinition createHeadModel() {
      MeshDefinition $$0 = new MeshDefinition();
      PiglinModel.addHead(CubeDeformation.NONE, $$0);
      return $$0;
   }

   public void setupAnim(SkullModelBase.State $$0) {
      super.setupAnim($$0);
      this.head.yRot = $$0.yRot * (float) (Math.PI / 180.0);
      this.head.xRot = $$0.xRot * (float) (Math.PI / 180.0);
      float $$1 = 1.2F;
      this.leftEar.zRot = (float)(-(Math.cos((double)($$0.animationPos * (float) Math.PI * 0.2F * 1.2F)) + 2.5)) * 0.2F;
      this.rightEar.zRot = (float)(Math.cos((double)($$0.animationPos * (float) Math.PI * 0.2F)) + 2.5) * 0.2F;
   }
}
