package net.minecraft.client.resources.language;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.function.Consumer;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.client.resources.metadata.language.LanguageMetadataSection;
import net.minecraft.locale.Language;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import org.slf4j.Logger;

public class LanguageManager implements ResourceManagerReloadListener {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final LanguageInfo DEFAULT_LANGUAGE = new LanguageInfo("US", "English", false);
   private Map<String, LanguageInfo> languages = ImmutableMap.of("en_us", DEFAULT_LANGUAGE);
   private String currentCode;
   private final Consumer<ClientLanguage> reloadCallback;

   public LanguageManager(String $$0, Consumer<ClientLanguage> $$1) {
      this.currentCode = $$0;
      this.reloadCallback = $$1;
   }

   private static Map<String, LanguageInfo> extractLanguages(Stream<PackResources> $$0) {
      Map<String, LanguageInfo> $$1 = Maps.newHashMap();
      $$0.forEach($$1x -> {
         try {
            LanguageMetadataSection $$2 = $$1x.getMetadataSection(LanguageMetadataSection.TYPE);
            if ($$2 != null) {
               $$2.languages().forEach($$1::putIfAbsent);
            }
         } catch (IOException | RuntimeException var3) {
            LOGGER.warn("Unable to parse language metadata section of resourcepack: {}", $$1x.packId(), var3);
         }
      });
      return ImmutableMap.copyOf($$1);
   }

   @Override
   public void onResourceManagerReload(ResourceManager $$0) {
      this.languages = extractLanguages($$0.listPacks());
      List<String> $$1 = new ArrayList(2);
      boolean $$2 = DEFAULT_LANGUAGE.bidirectional();
      $$1.add("en_us");
      if (!this.currentCode.equals("en_us")) {
         LanguageInfo $$3 = (LanguageInfo)this.languages.get(this.currentCode);
         if ($$3 != null) {
            $$1.add(this.currentCode);
            $$2 = $$3.bidirectional();
         }
      }

      ClientLanguage $$4 = ClientLanguage.loadFrom($$0, $$1, $$2);
      I18n.setLanguage($$4);
      Language.inject($$4);
      this.reloadCallback.accept($$4);
   }

   public void setSelected(String $$0) {
      this.currentCode = $$0;
   }

   public String getSelected() {
      return this.currentCode;
   }

   public SortedMap<String, LanguageInfo> getLanguages() {
      return new TreeMap(this.languages);
   }

   @Nullable
   public LanguageInfo getLanguage(String $$0) {
      return (LanguageInfo)this.languages.get($$0);
   }
}
