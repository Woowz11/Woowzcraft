package com.mojang.blaze3d.shaders;

import com.mojang.blaze3d.DontObfuscate;
import javax.annotation.Nullable;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;

@DontObfuscate
public enum ShaderType {
   VERTEX("vertex", ".vsh"),
   FRAGMENT("fragment", ".fsh");

   private static final ShaderType[] TYPES = values();
   private final String name;
   private final String extension;

   private ShaderType(final String param3, final String param4) {
      this.name = $$0;
      this.extension = $$1;
   }

   @Nullable
   public static ShaderType byLocation(ResourceLocation $$0) {
      for(ShaderType $$1 : TYPES) {
         if ($$0.getPath().endsWith($$1.extension)) {
            return $$1;
         }
      }

      return null;
   }

   public String getName() {
      return this.name;
   }

   public FileToIdConverter idConverter() {
      return new FileToIdConverter("shaders", this.extension);
   }
}
