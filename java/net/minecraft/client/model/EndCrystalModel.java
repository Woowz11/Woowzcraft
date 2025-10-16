package net.minecraft.client.model;

import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.EndCrystalRenderer;
import net.minecraft.client.renderer.entity.state.EndCrystalRenderState;
import org.joml.Quaternionf;

public class EndCrystalModel extends EntityModel<EndCrystalRenderState> {
   private static final String OUTER_GLASS = "outer_glass";
   private static final String INNER_GLASS = "inner_glass";
   private static final String BASE = "base";
   private static final float SIN_45 = (float)Math.sin(Math.PI / 4);
   public final ModelPart base;
   public final ModelPart outerGlass;
   public final ModelPart innerGlass;
   public final ModelPart cube;

   public EndCrystalModel(ModelPart $$0) {
      super($$0);
      this.base = $$0.getChild("base");
      this.outerGlass = $$0.getChild("outer_glass");
      this.innerGlass = this.outerGlass.getChild("inner_glass");
      this.cube = this.innerGlass.getChild("cube");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition $$0 = new MeshDefinition();
      PartDefinition $$1 = $$0.getRoot();
      float $$2 = 0.875F;
      CubeListBuilder $$3 = CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F);
      PartDefinition $$4 = $$1.addOrReplaceChild("outer_glass", $$3, PartPose.offset(0.0F, 24.0F, 0.0F));
      PartDefinition $$5 = $$4.addOrReplaceChild("inner_glass", $$3, PartPose.ZERO.withScale(0.875F));
      $$5.addOrReplaceChild("cube", CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.ZERO.withScale(0.765625F));
      $$1.addOrReplaceChild("base", CubeListBuilder.create().texOffs(0, 16).addBox(-6.0F, 0.0F, -6.0F, 12.0F, 4.0F, 12.0F), PartPose.ZERO);
      return LayerDefinition.create($$0, 64, 32);
   }

   public void setupAnim(EndCrystalRenderState $$0) {
      super.setupAnim($$0);
      this.base.visible = $$0.showsBottom;
      float $$1 = $$0.ageInTicks * 3.0F;
      float $$2 = EndCrystalRenderer.getY($$0.ageInTicks) * 16.0F;
      this.outerGlass.y += $$2 / 2.0F;
      this.outerGlass.rotateBy(Axis.YP.rotationDegrees($$1).rotateAxis((float) (Math.PI / 3), SIN_45, 0.0F, SIN_45));
      this.innerGlass.rotateBy(new Quaternionf().setAngleAxis((float) (Math.PI / 3), SIN_45, 0.0F, SIN_45).rotateY($$1 * (float) (Math.PI / 180.0)));
      this.cube.rotateBy(new Quaternionf().setAngleAxis((float) (Math.PI / 3), SIN_45, 0.0F, SIN_45).rotateY($$1 * (float) (Math.PI / 180.0)));
   }
}
