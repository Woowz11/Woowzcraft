package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.GuardianRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class GuardianModel extends EntityModel<GuardianRenderState> {
   public static final MeshTransformer ELDER_GUARDIAN_SCALE = MeshTransformer.scaling(2.35F);
   private static final float[] SPIKE_X_ROT = new float[]{1.75F, 0.25F, 0.0F, 0.0F, 0.5F, 0.5F, 0.5F, 0.5F, 1.25F, 0.75F, 0.0F, 0.0F};
   private static final float[] SPIKE_Y_ROT = new float[]{0.0F, 0.0F, 0.0F, 0.0F, 0.25F, 1.75F, 1.25F, 0.75F, 0.0F, 0.0F, 0.0F, 0.0F};
   private static final float[] SPIKE_Z_ROT = new float[]{0.0F, 0.0F, 0.25F, 1.75F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.75F, 1.25F};
   private static final float[] SPIKE_X = new float[]{0.0F, 0.0F, 8.0F, -8.0F, -8.0F, 8.0F, 8.0F, -8.0F, 0.0F, 0.0F, 8.0F, -8.0F};
   private static final float[] SPIKE_Y = new float[]{-8.0F, -8.0F, -8.0F, -8.0F, 0.0F, 0.0F, 0.0F, 0.0F, 8.0F, 8.0F, 8.0F, 8.0F};
   private static final float[] SPIKE_Z = new float[]{8.0F, -8.0F, 0.0F, 0.0F, -8.0F, -8.0F, 8.0F, 8.0F, 8.0F, -8.0F, 0.0F, 0.0F};
   private static final String EYE = "eye";
   private static final String TAIL_0 = "tail0";
   private static final String TAIL_1 = "tail1";
   private static final String TAIL_2 = "tail2";
   private final ModelPart head;
   private final ModelPart eye;
   private final ModelPart[] spikeParts = new ModelPart[12];
   private final ModelPart[] tailParts;

   public GuardianModel(ModelPart $$0) {
      super($$0);
      this.head = $$0.getChild("head");

      for(int $$1 = 0; $$1 < this.spikeParts.length; ++$$1) {
         this.spikeParts[$$1] = this.head.getChild(createSpikeName($$1));
      }

      this.eye = this.head.getChild("eye");
      this.tailParts = new ModelPart[3];
      this.tailParts[0] = this.head.getChild("tail0");
      this.tailParts[1] = this.tailParts[0].getChild("tail1");
      this.tailParts[2] = this.tailParts[1].getChild("tail2");
   }

   private static String createSpikeName(int $$0) {
      return "spike" + $$0;
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition $$0 = new MeshDefinition();
      PartDefinition $$1 = $$0.getRoot();
      PartDefinition $$2 = $$1.addOrReplaceChild(
         "head",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-6.0F, 10.0F, -8.0F, 12.0F, 12.0F, 16.0F)
            .texOffs(0, 28)
            .addBox(-8.0F, 10.0F, -6.0F, 2.0F, 12.0F, 12.0F)
            .texOffs(0, 28)
            .addBox(6.0F, 10.0F, -6.0F, 2.0F, 12.0F, 12.0F, true)
            .texOffs(16, 40)
            .addBox(-6.0F, 8.0F, -6.0F, 12.0F, 2.0F, 12.0F)
            .texOffs(16, 40)
            .addBox(-6.0F, 22.0F, -6.0F, 12.0F, 2.0F, 12.0F),
         PartPose.ZERO
      );
      CubeListBuilder $$3 = CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -4.5F, -1.0F, 2.0F, 9.0F, 2.0F);

      for(int $$4 = 0; $$4 < 12; ++$$4) {
         float $$5 = getSpikeX($$4, 0.0F, 0.0F);
         float $$6 = getSpikeY($$4, 0.0F, 0.0F);
         float $$7 = getSpikeZ($$4, 0.0F, 0.0F);
         float $$8 = (float) Math.PI * SPIKE_X_ROT[$$4];
         float $$9 = (float) Math.PI * SPIKE_Y_ROT[$$4];
         float $$10 = (float) Math.PI * SPIKE_Z_ROT[$$4];
         $$2.addOrReplaceChild(createSpikeName($$4), $$3, PartPose.offsetAndRotation($$5, $$6, $$7, $$8, $$9, $$10));
      }

      $$2.addOrReplaceChild("eye", CubeListBuilder.create().texOffs(8, 0).addBox(-1.0F, 15.0F, 0.0F, 2.0F, 2.0F, 1.0F), PartPose.offset(0.0F, 0.0F, -8.25F));
      PartDefinition $$11 = $$2.addOrReplaceChild("tail0", CubeListBuilder.create().texOffs(40, 0).addBox(-2.0F, 14.0F, 7.0F, 4.0F, 4.0F, 8.0F), PartPose.ZERO);
      PartDefinition $$12 = $$11.addOrReplaceChild(
         "tail1", CubeListBuilder.create().texOffs(0, 54).addBox(0.0F, 14.0F, 0.0F, 3.0F, 3.0F, 7.0F), PartPose.offset(-1.5F, 0.5F, 14.0F)
      );
      $$12.addOrReplaceChild(
         "tail2",
         CubeListBuilder.create().texOffs(41, 32).addBox(0.0F, 14.0F, 0.0F, 2.0F, 2.0F, 6.0F).texOffs(25, 19).addBox(1.0F, 10.5F, 3.0F, 1.0F, 9.0F, 9.0F),
         PartPose.offset(0.5F, 0.5F, 6.0F)
      );
      return LayerDefinition.create($$0, 64, 64);
   }

   public static LayerDefinition createElderGuardianLayer() {
      return createBodyLayer().apply(ELDER_GUARDIAN_SCALE);
   }

   public void setupAnim(GuardianRenderState $$0) {
      super.setupAnim($$0);
      this.head.yRot = $$0.yRot * (float) (Math.PI / 180.0);
      this.head.xRot = $$0.xRot * (float) (Math.PI / 180.0);
      float $$1 = (1.0F - $$0.spikesAnimation) * 0.55F;
      this.setupSpikes($$0.ageInTicks, $$1);
      if ($$0.lookAtPosition != null && $$0.lookDirection != null) {
         double $$2 = $$0.lookAtPosition.y - $$0.eyePosition.y;
         if ($$2 > 0.0) {
            this.eye.y = 0.0F;
         } else {
            this.eye.y = 1.0F;
         }

         Vec3 $$3 = $$0.lookDirection;
         $$3 = new Vec3($$3.x, 0.0, $$3.z);
         Vec3 $$4 = new Vec3($$0.eyePosition.x - $$0.lookAtPosition.x, 0.0, $$0.eyePosition.z - $$0.lookAtPosition.z).normalize().yRot((float) (Math.PI / 2));
         double $$5 = $$3.dot($$4);
         this.eye.x = Mth.sqrt((float)Math.abs($$5)) * 2.0F * (float)Math.signum($$5);
      }

      this.eye.visible = true;
      float $$6 = $$0.tailAnimation;
      this.tailParts[0].yRot = Mth.sin($$6) * (float) Math.PI * 0.05F;
      this.tailParts[1].yRot = Mth.sin($$6) * (float) Math.PI * 0.1F;
      this.tailParts[2].yRot = Mth.sin($$6) * (float) Math.PI * 0.15F;
   }

   private void setupSpikes(float $$0, float $$1) {
      for(int $$2 = 0; $$2 < 12; ++$$2) {
         this.spikeParts[$$2].x = getSpikeX($$2, $$0, $$1);
         this.spikeParts[$$2].y = getSpikeY($$2, $$0, $$1);
         this.spikeParts[$$2].z = getSpikeZ($$2, $$0, $$1);
      }
   }

   private static float getSpikeOffset(int $$0, float $$1, float $$2) {
      return 1.0F + Mth.cos($$1 * 1.5F + (float)$$0) * 0.01F - $$2;
   }

   private static float getSpikeX(int $$0, float $$1, float $$2) {
      return SPIKE_X[$$0] * getSpikeOffset($$0, $$1, $$2);
   }

   private static float getSpikeY(int $$0, float $$1, float $$2) {
      return 16.0F + SPIKE_Y[$$0] * getSpikeOffset($$0, $$1, $$2);
   }

   private static float getSpikeZ(int $$0, float $$1, float $$2) {
      return SPIKE_Z[$$0] * getSpikeOffset($$0, $$1, $$2);
   }
}
