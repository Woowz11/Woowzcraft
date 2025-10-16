package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;

public class BookModel extends Model<BookModel.State> {
   private static final String LEFT_PAGES = "left_pages";
   private static final String RIGHT_PAGES = "right_pages";
   private static final String FLIP_PAGE_1 = "flip_page1";
   private static final String FLIP_PAGE_2 = "flip_page2";
   private final ModelPart leftLid;
   private final ModelPart rightLid;
   private final ModelPart leftPages;
   private final ModelPart rightPages;
   private final ModelPart flipPage1;
   private final ModelPart flipPage2;

   public BookModel(ModelPart $$0) {
      super($$0, RenderType::entitySolid);
      this.leftLid = $$0.getChild("left_lid");
      this.rightLid = $$0.getChild("right_lid");
      this.leftPages = $$0.getChild("left_pages");
      this.rightPages = $$0.getChild("right_pages");
      this.flipPage1 = $$0.getChild("flip_page1");
      this.flipPage2 = $$0.getChild("flip_page2");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition $$0 = new MeshDefinition();
      PartDefinition $$1 = $$0.getRoot();
      $$1.addOrReplaceChild(
         "left_lid", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -5.0F, -0.005F, 6.0F, 10.0F, 0.005F), PartPose.offset(0.0F, 0.0F, -1.0F)
      );
      $$1.addOrReplaceChild(
         "right_lid", CubeListBuilder.create().texOffs(16, 0).addBox(0.0F, -5.0F, -0.005F, 6.0F, 10.0F, 0.005F), PartPose.offset(0.0F, 0.0F, 1.0F)
      );
      $$1.addOrReplaceChild(
         "seam", CubeListBuilder.create().texOffs(12, 0).addBox(-1.0F, -5.0F, 0.0F, 2.0F, 10.0F, 0.005F), PartPose.rotation(0.0F, (float) (Math.PI / 2), 0.0F)
      );
      $$1.addOrReplaceChild("left_pages", CubeListBuilder.create().texOffs(0, 10).addBox(0.0F, -4.0F, -0.99F, 5.0F, 8.0F, 1.0F), PartPose.ZERO);
      $$1.addOrReplaceChild("right_pages", CubeListBuilder.create().texOffs(12, 10).addBox(0.0F, -4.0F, -0.01F, 5.0F, 8.0F, 1.0F), PartPose.ZERO);
      CubeListBuilder $$2 = CubeListBuilder.create().texOffs(24, 10).addBox(0.0F, -4.0F, 0.0F, 5.0F, 8.0F, 0.005F);
      $$1.addOrReplaceChild("flip_page1", $$2, PartPose.ZERO);
      $$1.addOrReplaceChild("flip_page2", $$2, PartPose.ZERO);
      return LayerDefinition.create($$0, 64, 32);
   }

   public void setupAnim(BookModel.State $$0) {
      super.setupAnim($$0);
      float $$1 = (Mth.sin($$0.animationPos * 0.02F) * 0.1F + 1.25F) * $$0.open;
      this.leftLid.yRot = (float) Math.PI + $$1;
      this.rightLid.yRot = -$$1;
      this.leftPages.yRot = $$1;
      this.rightPages.yRot = -$$1;
      this.flipPage1.yRot = $$1 - $$1 * 2.0F * $$0.pageFlip1;
      this.flipPage2.yRot = $$1 - $$1 * 2.0F * $$0.pageFlip2;
      this.leftPages.x = Mth.sin($$1);
      this.rightPages.x = Mth.sin($$1);
      this.flipPage1.x = Mth.sin($$1);
      this.flipPage2.x = Mth.sin($$1);
   }

   public static record State(float animationPos, float pageFlip1, float pageFlip2, float open) {
      final float animationPos;
      final float pageFlip1;
      final float pageFlip2;
      final float open;
   }
}
