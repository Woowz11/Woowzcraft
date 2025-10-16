package net.minecraft.client.resources.model;

import javax.annotation.Nullable;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.block.model.TextureSlots;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.item.ItemDisplayContext;

public interface ResolvedModel extends ModelDebugName {
   boolean DEFAULT_AMBIENT_OCCLUSION = true;
   UnbakedModel.GuiLight DEFAULT_GUI_LIGHT = UnbakedModel.GuiLight.SIDE;

   UnbakedModel wrapped();

   @Nullable
   ResolvedModel parent();

   static TextureSlots findTopTextureSlots(ResolvedModel $$0) {
      ResolvedModel $$1 = $$0;

      TextureSlots.Resolver $$2;
      for($$2 = new TextureSlots.Resolver(); $$1 != null; $$1 = $$1.parent()) {
         $$2.addLast($$1.wrapped().textureSlots());
      }

      return $$2.resolve($$0);
   }

   default TextureSlots getTopTextureSlots() {
      return findTopTextureSlots(this);
   }

   static boolean findTopAmbientOcclusion(ResolvedModel $$0) {
      while($$0 != null) {
         Boolean $$1 = $$0.wrapped().ambientOcclusion();
         if ($$1 != null) {
            return $$1;
         }

         $$0 = $$0.parent();
      }

      return true;
   }

   default boolean getTopAmbientOcclusion() {
      return findTopAmbientOcclusion(this);
   }

   static UnbakedModel.GuiLight findTopGuiLight(ResolvedModel $$0) {
      while($$0 != null) {
         UnbakedModel.GuiLight $$1 = $$0.wrapped().guiLight();
         if ($$1 != null) {
            return $$1;
         }

         $$0 = $$0.parent();
      }

      return DEFAULT_GUI_LIGHT;
   }

   default UnbakedModel.GuiLight getTopGuiLight() {
      return findTopGuiLight(this);
   }

   static UnbakedGeometry findTopGeometry(ResolvedModel $$0) {
      while($$0 != null) {
         UnbakedGeometry $$1 = $$0.wrapped().geometry();
         if ($$1 != null) {
            return $$1;
         }

         $$0 = $$0.parent();
      }

      return UnbakedGeometry.EMPTY;
   }

   default UnbakedGeometry getTopGeometry() {
      return findTopGeometry(this);
   }

   default QuadCollection bakeTopGeometry(TextureSlots $$0, ModelBaker $$1, ModelState $$2) {
      return this.getTopGeometry().bake($$0, $$1, $$2, this);
   }

   static TextureAtlasSprite resolveParticleSprite(TextureSlots $$0, ModelBaker $$1, ModelDebugName $$2) {
      return $$1.sprites().resolveSlot($$0, "particle", $$2);
   }

   default TextureAtlasSprite resolveParticleSprite(TextureSlots $$0, ModelBaker $$1) {
      return resolveParticleSprite($$0, $$1, this);
   }

   static ItemTransform findTopTransform(ResolvedModel $$0, ItemDisplayContext $$1) {
      for(; $$0 != null; $$0 = $$0.parent()) {
         ItemTransforms $$2 = $$0.wrapped().transforms();
         if ($$2 != null) {
            ItemTransform $$3 = $$2.getTransform($$1);
            if ($$3 != ItemTransform.NO_TRANSFORM) {
               return $$3;
            }
         }
      }

      return ItemTransform.NO_TRANSFORM;
   }

   static ItemTransforms findTopTransforms(ResolvedModel $$0) {
      ItemTransform $$1 = findTopTransform($$0, ItemDisplayContext.THIRD_PERSON_LEFT_HAND);
      ItemTransform $$2 = findTopTransform($$0, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND);
      ItemTransform $$3 = findTopTransform($$0, ItemDisplayContext.FIRST_PERSON_LEFT_HAND);
      ItemTransform $$4 = findTopTransform($$0, ItemDisplayContext.FIRST_PERSON_RIGHT_HAND);
      ItemTransform $$5 = findTopTransform($$0, ItemDisplayContext.HEAD);
      ItemTransform $$6 = findTopTransform($$0, ItemDisplayContext.GUI);
      ItemTransform $$7 = findTopTransform($$0, ItemDisplayContext.GROUND);
      ItemTransform $$8 = findTopTransform($$0, ItemDisplayContext.FIXED);
      ItemTransform $$9 = findTopTransform($$0, ItemDisplayContext.ON_SHELF);
      return new ItemTransforms($$1, $$2, $$3, $$4, $$5, $$6, $$7, $$8, $$9);
   }

   default ItemTransforms getTopTransforms() {
      return findTopTransforms(this);
   }
}
