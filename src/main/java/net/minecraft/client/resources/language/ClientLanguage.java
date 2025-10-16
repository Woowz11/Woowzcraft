package net.minecraft.client.resources.language;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.locale.DeprecatedTranslationsInfo;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.FormattedCharSequence;
import org.slf4j.Logger;

public class ClientLanguage extends Language {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final Map<String, String> storage;
   private final boolean defaultRightToLeft;

   private ClientLanguage(Map<String, String> $$0, boolean $$1) {
      this.storage = $$0;
      this.defaultRightToLeft = $$1;
   }

   public static ClientLanguage loadFrom(ResourceManager $$0, List<String> $$1, boolean $$2) {
      Map<String, String> $$3 = new HashMap();

      for(String $$4 : $$1) {
         String $$5 = String.format(Locale.ROOT, "lang/%s.json", $$4);

         for(String $$6 : $$0.getNamespaces()) {
            try {
               ResourceLocation $$7 = ResourceLocation.fromNamespaceAndPath($$6, $$5);
               appendFrom($$4, $$0.getResourceStack($$7), $$3);
            } catch (Exception var10) {
               LOGGER.warn("Skipped language file: {}:{} ({})", $$6, $$5, var10.toString());
            }
         }
      }

      DeprecatedTranslationsInfo.loadFromDefaultResource().applyToMap($$3);
      return new ClientLanguage(Map.copyOf($$3), $$2);
   }

   private static void appendFrom(String $$0, List<Resource> $$1, Map<String, String> $$2) {
      for(Resource $$3 : $$1) {
         try {
            InputStream $$4 = $$3.open();

            try {
               Language.loadFromJson($$4, $$2::put);
            } catch (Throwable var9) {
               if ($$4 != null) {
                  try {
                     $$4.close();
                  } catch (Throwable var8) {
                     var9.addSuppressed(var8);
                  }
               }

               throw var9;
            }

            if ($$4 != null) {
               $$4.close();
            }
         } catch (IOException var10) {
            LOGGER.warn("Failed to load translations for {} from pack {}", $$0, $$3.sourcePackId(), var10);
         }
      }
   }

   @Override
   public String getOrDefault(String $$0, String $$1) {
      return (String)this.storage.getOrDefault($$0, $$1);
   }

   @Override
   public boolean has(String $$0) {
      return this.storage.containsKey($$0);
   }

   @Override
   public boolean isDefaultRightToLeft() {
      return this.defaultRightToLeft;
   }

   @Override
   public FormattedCharSequence getVisualOrder(FormattedText $$0) {
      return FormattedBidiReorder.reorder($$0, this.defaultRightToLeft);
   }
}
