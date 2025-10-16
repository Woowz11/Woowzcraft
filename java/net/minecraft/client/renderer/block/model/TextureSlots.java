package net.minecraft.client.renderer.block.model;

import com.google.common.collect.Lists;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMaps;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.lang.runtime.SwitchBootstraps;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

public class TextureSlots {
   public static final TextureSlots EMPTY = new TextureSlots(Map.of());
   private static final char REFERENCE_CHAR = '#';
   private final Map<String, Material> resolvedValues;

   TextureSlots(Map<String, Material> $$0) {
      this.resolvedValues = $$0;
   }

   @Nullable
   public Material getMaterial(String $$0) {
      if (isTextureReference($$0)) {
         $$0 = $$0.substring(1);
      }

      return (Material)this.resolvedValues.get($$0);
   }

   private static boolean isTextureReference(String $$0) {
      return $$0.charAt(0) == '#';
   }

   public static TextureSlots.Data parseTextureMap(JsonObject $$0, ResourceLocation $$1) {
      TextureSlots.Data.Builder $$2 = new TextureSlots.Data.Builder();

      for(Entry<String, JsonElement> $$3 : $$0.entrySet()) {
         parseEntry($$1, (String)$$3.getKey(), ((JsonElement)$$3.getValue()).getAsString(), $$2);
      }

      return $$2.build();
   }

   private static void parseEntry(ResourceLocation $$0, String $$1, String $$2, TextureSlots.Data.Builder $$3) {
      if (isTextureReference($$2)) {
         $$3.addReference($$1, $$2.substring(1));
      } else {
         ResourceLocation $$4 = ResourceLocation.tryParse($$2);
         if ($$4 == null) {
            throw new JsonParseException($$2 + " is not valid resource location");
         }

         $$3.addTexture($$1, new Material($$0, $$4));
      }
   }

   public static record Data(Map<String, TextureSlots.SlotContents> values) {
      final Map<String, TextureSlots.SlotContents> values;
      public static final TextureSlots.Data EMPTY = new TextureSlots.Data(Map.of());

      public static class Builder {
         private final Map<String, TextureSlots.SlotContents> textureMap = new HashMap();

         public TextureSlots.Data.Builder addReference(String $$0, String $$1) {
            this.textureMap.put($$0, new TextureSlots.Reference($$1));
            return this;
         }

         public TextureSlots.Data.Builder addTexture(String $$0, Material $$1) {
            this.textureMap.put($$0, new TextureSlots.Value($$1));
            return this;
         }

         public TextureSlots.Data build() {
            return this.textureMap.isEmpty() ? TextureSlots.Data.EMPTY : new TextureSlots.Data(Map.copyOf(this.textureMap));
         }
      }
   }

   static record Reference(String target) implements TextureSlots.SlotContents {
      final String target;
   }

   public static class Resolver {
      private static final Logger LOGGER = LogUtils.getLogger();
      private final List<TextureSlots.Data> entries = new ArrayList();

      public TextureSlots.Resolver addLast(TextureSlots.Data $$0) {
         this.entries.addLast($$0);
         return this;
      }

      public TextureSlots.Resolver addFirst(TextureSlots.Data $$0) {
         this.entries.addFirst($$0);
         return this;
      }

      public TextureSlots resolve(ModelDebugName $$0) {
         if (this.entries.isEmpty()) {
            return TextureSlots.EMPTY;
         } else {
            Object2ObjectMap<String, Material> $$1 = new Object2ObjectArrayMap<>();
            Object2ObjectMap<String, TextureSlots.Reference> $$2 = new Object2ObjectArrayMap<>();

            for(TextureSlots.Data $$3 : Lists.reverse(this.entries)) {
               $$3.values.forEach(($$2x, $$3) -> {
                  Objects.requireNonNull($$3);
                  int $$5xx = 0;
                  switch(SwitchBootstraps.typeSwitch<"typeSwitch",TextureSlots.Value,TextureSlots.Reference>($$3, $$5xx)) {
                     case 0:
                        TextureSlots.Value $$6xx = (TextureSlots.Value)$$3;
                        $$2.remove($$2x);
                        $$1.put($$2x, $$6xx.material());
                        break;
                     case 1:
                        TextureSlots.Reference $$7xx = (TextureSlots.Reference)$$3;
                        $$1.remove($$2x);
                        $$2.put($$2x, $$7xx);
                        break;
                     default:
                        throw new MatchException(null, null);
                  }
               });
            }

            if ($$2.isEmpty()) {
               return new TextureSlots($$1);
            } else {
               boolean $$4 = true;

               while($$4) {
                  $$4 = false;
                  ObjectIterator<it.unimi.dsi.fastutil.objects.Object2ObjectMap.Entry<String, TextureSlots.Reference>> $$5 = Object2ObjectMaps.fastIterator(
                     $$2
                  );

                  while($$5.hasNext()) {
                     it.unimi.dsi.fastutil.objects.Object2ObjectMap.Entry<String, TextureSlots.Reference> $$6 = (it.unimi.dsi.fastutil.objects.Object2ObjectMap.Entry)$$5.next(
                        
                     );
                     Material $$7 = $$1.get(((TextureSlots.Reference)$$6.getValue()).target);
                     if ($$7 != null) {
                        $$1.put((String)$$6.getKey(), $$7);
                        $$5.remove();
                        $$4 = true;
                     }
                  }
               }

               if (!$$2.isEmpty()) {
                  LOGGER.warn(
                     "Unresolved texture references in {}:\n{}",
                     $$0.debugName(),
                     $$2.entrySet()
                        .stream()
                        .map($$0x -> "\t#" + (String)$$0x.getKey() + "-> #" + ((TextureSlots.Reference)$$0x.getValue()).target + "\n")
                        .collect(Collectors.joining())
                  );
               }

               return new TextureSlots($$1);
            }
         }
      }
   }

   public sealed interface SlotContents permits TextureSlots.Value, TextureSlots.Reference {
   }

   static record Value(Material material) implements TextureSlots.SlotContents {
   }
}
