package net.minecraft.client.resources.model;

import net.minecraft.client.renderer.block.model.TextureSlots;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

public interface SpriteGetter {
   TextureAtlasSprite get(Material var1, ModelDebugName var2);

   TextureAtlasSprite reportMissingReference(String var1, ModelDebugName var2);

   default TextureAtlasSprite resolveSlot(TextureSlots $$0, String $$1, ModelDebugName $$2) {
      Material $$3 = $$0.getMaterial($$1);
      return $$3 != null ? this.get($$3, $$2) : this.reportMissingReference($$1, $$2);
   }
}
