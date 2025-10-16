package net.minecraft.client.gui.components.debug;

import com.google.gson.JsonElement;
import com.google.gson.JsonSyntaxException;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import java.io.File;
import java.io.IOException;
import java.lang.runtime.SwitchBootstraps;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StrictJsonParser;
import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;

public class DebugScreenEntryList {
   private static final Logger LOGGER = LogUtils.getLogger();
   private Map<ResourceLocation, DebugScreenEntryStatus> allStatuses;
   private final List<ResourceLocation> currentlyEnabled = new ArrayList();
   private boolean isF3Visible = false;
   @Nullable
   private DebugScreenProfile profile;
   private final File debugProfileFile;
   private long currentlyEnabledVersion;

   public DebugScreenEntryList(File $$0) {
      this.debugProfileFile = new File($$0, "debug-profile.json");
      this.load();
   }

   public void load() {
      try {
         if (!this.debugProfileFile.isFile()) {
            this.loadDefaultProfile();
            this.rebuildCurrentList();
            return;
         }

         String $$0 = FileUtils.readFileToString(this.debugProfileFile);
         Dynamic<JsonElement> $$1 = new Dynamic<>(JsonOps.INSTANCE, StrictJsonParser.parse($$0));
         DataResult<DebugScreenEntryList.SerializedOptions> $$2 = DebugScreenEntryList.SerializedOptions.CODEC.parse($$1);
         DebugScreenEntryList.SerializedOptions $$3 = (DebugScreenEntryList.SerializedOptions)$$2.getOrThrow(
            $$0 -> new IOException("Could not parse debug profile JSON: " + $$0)
         );
         if ($$3.profile().isPresent()) {
            this.loadProfile((DebugScreenProfile)$$3.profile().get());
         } else {
            this.allStatuses = new HashMap();
            if ($$3.custom().isPresent()) {
               this.allStatuses.putAll((Map)$$3.custom().get());
            }

            this.profile = null;
         }
      } catch (JsonSyntaxException | IOException var5) {
         LOGGER.error("Couldn't read debug profile file {}, resetting to default", this.debugProfileFile, var5);
         this.loadDefaultProfile();
         this.save();
      }

      this.rebuildCurrentList();
   }

   public void loadProfile(DebugScreenProfile $$0) {
      this.profile = $$0;
      Map<ResourceLocation, DebugScreenEntryStatus> $$1 = (Map)DebugScreenEntries.PROFILES.get($$0);
      this.allStatuses = new HashMap($$1);
      this.rebuildCurrentList();
   }

   private void loadDefaultProfile() {
      this.profile = DebugScreenProfile.DEFAULT;
      this.allStatuses = new HashMap((Map)DebugScreenEntries.PROFILES.get(DebugScreenProfile.DEFAULT));
   }

   public DebugScreenEntryStatus getStatus(ResourceLocation $$0) {
      DebugScreenEntryStatus $$1 = (DebugScreenEntryStatus)this.allStatuses.get($$0);
      return $$1 == null ? DebugScreenEntryStatus.NEVER : $$1;
   }

   public boolean isCurrentlyEnabled(ResourceLocation $$0) {
      return this.currentlyEnabled.contains($$0);
   }

   public void setStatus(ResourceLocation $$0, DebugScreenEntryStatus $$1) {
      this.profile = null;
      this.allStatuses.put($$0, $$1);
      this.rebuildCurrentList();
      this.save();
   }

   public boolean toggleStatus(ResourceLocation $$0) {
      DebugScreenEntryStatus $$1 = (DebugScreenEntryStatus)this.allStatuses.get($$0);
      byte var4 = 0;
      switch(SwitchBootstraps.enumSwitch<"enumSwitch","ALWAYS_ON","IN_F3","NEVER">($$1, var4)) {
         case -1:
         default:
            this.setStatus($$0, DebugScreenEntryStatus.ALWAYS_ON);
            return true;
         case 0:
            this.setStatus($$0, DebugScreenEntryStatus.NEVER);
            return false;
         case 1:
            if (this.isF3Visible) {
               this.setStatus($$0, DebugScreenEntryStatus.NEVER);
               return false;
            }

            this.setStatus($$0, DebugScreenEntryStatus.ALWAYS_ON);
            return true;
         case 2:
            if (this.isF3Visible) {
               this.setStatus($$0, DebugScreenEntryStatus.IN_F3);
            } else {
               this.setStatus($$0, DebugScreenEntryStatus.ALWAYS_ON);
            }

            return true;
      }
   }

   public Collection<ResourceLocation> getCurrentlyEnabled() {
      return this.currentlyEnabled;
   }

   public void toggleF3Visible() {
      this.setF3Visible(!this.isF3Visible);
   }

   public void setF3Visible(boolean $$0) {
      if (this.isF3Visible != $$0) {
         this.isF3Visible = $$0;
         this.rebuildCurrentList();
      }
   }

   public boolean isF3Visible() {
      return this.isF3Visible;
   }

   public void rebuildCurrentList() {
      this.currentlyEnabled.clear();
      boolean $$0 = Minecraft.getInstance().showOnlyReducedInfo();

      for(Entry<ResourceLocation, DebugScreenEntryStatus> $$1 : this.allStatuses.entrySet()) {
         if ($$1.getValue() == DebugScreenEntryStatus.ALWAYS_ON || this.isF3Visible && $$1.getValue() == DebugScreenEntryStatus.IN_F3) {
            DebugScreenEntry $$2 = DebugScreenEntries.getEntry((ResourceLocation)$$1.getKey());
            if ($$2 != null && $$2.isAllowed($$0)) {
               this.currentlyEnabled.add((ResourceLocation)$$1.getKey());
            }
         }
      }

      this.currentlyEnabled.sort(ResourceLocation::compareTo);
      ++this.currentlyEnabledVersion;
   }

   public long getCurrentlyEnabledVersion() {
      return this.currentlyEnabledVersion;
   }

   public boolean isUsingProfile(DebugScreenProfile $$0) {
      return this.profile == $$0;
   }

   public void save() {
      DebugScreenEntryList.SerializedOptions $$0 = new DebugScreenEntryList.SerializedOptions(
         Optional.ofNullable(this.profile), this.profile == null ? Optional.of(this.allStatuses) : Optional.empty()
      );

      try {
         FileUtils.writeStringToFile(
            this.debugProfileFile, DebugScreenEntryList.SerializedOptions.CODEC.encodeStart(JsonOps.INSTANCE, $$0).getOrThrow().toString()
         );
      } catch (IOException var3) {
         LOGGER.error("Failed to save debug profile file {}", this.debugProfileFile, var3);
      }
   }

   static record SerializedOptions(Optional<DebugScreenProfile> profile, Optional<Map<ResourceLocation, DebugScreenEntryStatus>> custom) {
      private static final Codec<Map<ResourceLocation, DebugScreenEntryStatus>> CUSTOM_ENTRIES_CODEC = Codec.unboundedMap(
         ResourceLocation.CODEC, DebugScreenEntryStatus.CODEC
      );
      public static final Codec<DebugScreenEntryList.SerializedOptions> CODEC = RecordCodecBuilder.create(
         $$0 -> $$0.group(
                  DebugScreenProfile.CODEC.optionalFieldOf("profile").forGetter(DebugScreenEntryList.SerializedOptions::profile),
                  CUSTOM_ENTRIES_CODEC.optionalFieldOf("custom").forGetter(DebugScreenEntryList.SerializedOptions::custom)
               )
               .apply($$0, DebugScreenEntryList.SerializedOptions::new)
      );
   }
}
