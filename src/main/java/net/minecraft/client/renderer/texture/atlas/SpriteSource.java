package net.minecraft.client.renderer.texture.atlas;

import com.mojang.serialization.MapCodec;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

public interface SpriteSource {
   FileToIdConverter TEXTURE_ID_CONVERTER = new FileToIdConverter("textures", ".png");

   void run(ResourceManager var1, SpriteSource.Output var2);

   MapCodec<? extends SpriteSource> codec();

   public interface Output {
      default void add(ResourceLocation $$0, Resource $$1) {
         this.add($$0, $$2 -> $$2.loadSprite($$0, $$1));
      }

      void add(ResourceLocation var1, SpriteSource.SpriteSupplier var2);

      void removeAll(Predicate<ResourceLocation> var1);
   }

   public interface SpriteSupplier extends Function<SpriteResourceLoader, SpriteContents> {
      default void discard() {
      }
   }
}
