package net.minecraft.client.renderer.special;

import com.mojang.blaze3d.vertex.PoseStack;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public interface NoDataSpecialModelRenderer extends SpecialModelRenderer<Void> {
   @Nullable
   default Void extractArgument(ItemStack $$0) {
      return null;
   }

   default void submit(@Nullable Void $$0, ItemDisplayContext $$1, PoseStack $$2, SubmitNodeCollector $$3, int $$4, int $$5, boolean $$6, int $$7) {
      this.submit($$1, $$2, $$3, $$4, $$5, $$6, $$7);
   }

   void submit(ItemDisplayContext var1, PoseStack var2, SubmitNodeCollector var3, int var4, int var5, boolean var6, int var7);
}
