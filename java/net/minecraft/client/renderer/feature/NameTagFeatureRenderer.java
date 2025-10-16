package net.minecraft.client.renderer.feature;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class NameTagFeatureRenderer {
   public void render(SubmitNodeCollection $$0, MultiBufferSource.BufferSource $$1, Font $$2) {
      NameTagFeatureRenderer.Storage $$3 = $$0.getNameTagSubmits();
      $$3.nameTagSubmitsSeethrough.sort(Comparator.comparing(SubmitNodeStorage.NameTagSubmit::distanceToCameraSq).reversed());

      for(SubmitNodeStorage.NameTagSubmit $$4 : $$3.nameTagSubmitsSeethrough) {
         $$2.drawInBatch(
            $$4.text(), $$4.x(), $$4.y(), $$4.color(), false, $$4.pose(), $$1, Font.DisplayMode.SEE_THROUGH, $$4.backgroundColor(), $$4.lightCoords()
         );
      }

      for(SubmitNodeStorage.NameTagSubmit $$5 : $$3.nameTagSubmitsNormal) {
         $$2.drawInBatch($$5.text(), $$5.x(), $$5.y(), $$5.color(), false, $$5.pose(), $$1, Font.DisplayMode.NORMAL, $$5.backgroundColor(), $$5.lightCoords());
      }
   }

   public static class Storage {
      final List<SubmitNodeStorage.NameTagSubmit> nameTagSubmitsSeethrough = new ArrayList();
      final List<SubmitNodeStorage.NameTagSubmit> nameTagSubmitsNormal = new ArrayList();

      public void add(PoseStack $$0, @Nullable Vec3 $$1, int $$2, Component $$3, boolean $$4, int $$5, double $$6, CameraRenderState $$7) {
         if ($$1 != null) {
            Minecraft $$8 = Minecraft.getInstance();
            $$0.pushPose();
            $$0.translate($$1.x, $$1.y + 0.5, $$1.z);
            $$0.mulPose($$7.orientation);
            $$0.scale(0.025F, -0.025F, 0.025F);
            Matrix4f $$9 = new Matrix4f($$0.last().pose());
            float $$10 = (float)(-$$8.font.width($$3)) / 2.0F;
            int $$11 = (int)($$8.options.getBackgroundOpacity(0.25F) * 255.0F) << 24;
            if ($$4) {
               this.nameTagSubmitsNormal
                  .add(new SubmitNodeStorage.NameTagSubmit($$9, $$10, (float)$$2, $$3, LightTexture.lightCoordsWithEmission($$5, 2), -1, 0, $$6));
               this.nameTagSubmitsSeethrough.add(new SubmitNodeStorage.NameTagSubmit($$9, $$10, (float)$$2, $$3, $$5, -2130706433, $$11, $$6));
            } else {
               this.nameTagSubmitsNormal.add(new SubmitNodeStorage.NameTagSubmit($$9, $$10, (float)$$2, $$3, $$5, -2130706433, $$11, $$6));
            }

            $$0.popPose();
         }
      }

      public void clear() {
         this.nameTagSubmitsNormal.clear();
         this.nameTagSubmitsSeethrough.clear();
      }
   }
}
