package com.mojang.realmsclient.dto;

import com.google.common.collect.ComparisonChain;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.annotations.JsonAdapter;
import com.google.gson.annotations.SerializedName;
import com.mojang.logging.LogUtils;
import com.mojang.util.UUIDTypeAdapter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.network.chat.Component;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.slf4j.Logger;

public class RealmsServer extends ValueObject implements ReflectionBasedSerialization {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int NO_VALUE = -1;
   public static final Component WORLD_CLOSED_COMPONENT = Component.translatable("mco.play.button.realm.closed");
   @SerializedName("id")
   public long id = -1L;
   @Nullable
   @SerializedName("remoteSubscriptionId")
   public String remoteSubscriptionId;
   @Nullable
   @SerializedName("name")
   public String name;
   @SerializedName("motd")
   public String motd = "";
   @SerializedName("state")
   public RealmsServer.State state = RealmsServer.State.CLOSED;
   @Nullable
   @SerializedName("owner")
   public String owner;
   @SerializedName("ownerUUID")
   @JsonAdapter(UUIDTypeAdapter.class)
   public UUID ownerUUID = Util.NIL_UUID;
   @SerializedName("players")
   public List<PlayerInfo> players = Lists.<PlayerInfo>newArrayList();
   @SerializedName("slots")
   private List<RealmsSlot> slotList = createEmptySlots();
   @Exclude
   public Map<Integer, RealmsSlot> slots = new HashMap();
   @SerializedName("expired")
   public boolean expired;
   @SerializedName("expiredTrial")
   public boolean expiredTrial = false;
   @SerializedName("daysLeft")
   public int daysLeft;
   @SerializedName("worldType")
   public RealmsServer.WorldType worldType = RealmsServer.WorldType.NORMAL;
   @SerializedName("isHardcore")
   public boolean isHardcore = false;
   @SerializedName("gameMode")
   public int gameMode = -1;
   @SerializedName("activeSlot")
   public int activeSlot = -1;
   @Nullable
   @SerializedName("minigameName")
   public String minigameName;
   @SerializedName("minigameId")
   public int minigameId = -1;
   @Nullable
   @SerializedName("minigameImage")
   public String minigameImage;
   @SerializedName("parentWorldId")
   public long parentRealmId = -1L;
   @Nullable
   @SerializedName("parentWorldName")
   public String parentWorldName;
   @SerializedName("activeVersion")
   public String activeVersion = "";
   @SerializedName("compatibility")
   public RealmsServer.Compatibility compatibility = RealmsServer.Compatibility.UNVERIFIABLE;
   @Nullable
   @SerializedName("regionSelectionPreference")
   public RegionSelectionPreferenceDto regionSelectionPreference;

   public String getDescription() {
      return this.motd;
   }

   @Nullable
   public String getName() {
      return this.name;
   }

   @Nullable
   public String getMinigameName() {
      return this.minigameName;
   }

   public void setName(String $$0) {
      this.name = $$0;
   }

   public void setDescription(String $$0) {
      this.motd = $$0;
   }

   public static RealmsServer parse(GuardedSerializer $$0, String $$1) {
      try {
         RealmsServer $$2 = $$0.fromJson($$1, RealmsServer.class);
         if ($$2 == null) {
            LOGGER.error("Could not parse McoServer: {}", $$1);
            return new RealmsServer();
         } else {
            finalize($$2);
            return $$2;
         }
      } catch (Exception var3) {
         LOGGER.error("Could not parse McoServer: {}", var3.getMessage());
         return new RealmsServer();
      }
   }

   public static void finalize(RealmsServer $$0) {
      if ($$0.players == null) {
         $$0.players = Lists.<PlayerInfo>newArrayList();
      }

      if ($$0.slotList == null) {
         $$0.slotList = createEmptySlots();
      }

      if ($$0.slots == null) {
         $$0.slots = new HashMap();
      }

      if ($$0.worldType == null) {
         $$0.worldType = RealmsServer.WorldType.NORMAL;
      }

      if ($$0.activeVersion == null) {
         $$0.activeVersion = "";
      }

      if ($$0.compatibility == null) {
         $$0.compatibility = RealmsServer.Compatibility.UNVERIFIABLE;
      }

      if ($$0.regionSelectionPreference == null) {
         $$0.regionSelectionPreference = RegionSelectionPreferenceDto.DEFAULT;
      }

      sortInvited($$0);
      finalizeSlots($$0);
   }

   private static void sortInvited(RealmsServer $$0) {
      $$0.players
         .sort(
            ($$0x, $$1) -> ComparisonChain.start()
                  .compareFalseFirst($$1.getAccepted(), $$0x.getAccepted())
                  .compare($$0x.getName().toLowerCase(Locale.ROOT), $$1.getName().toLowerCase(Locale.ROOT))
                  .result()
         );
   }

   private static void finalizeSlots(RealmsServer $$0) {
      $$0.slotList.forEach($$1x -> $$0.slots.put($$1x.slotId, $$1x));

      for(int $$1 = 1; $$1 <= 3; ++$$1) {
         if (!$$0.slots.containsKey($$1)) {
            $$0.slots.put($$1, RealmsSlot.defaults($$1));
         }
      }
   }

   private static List<RealmsSlot> createEmptySlots() {
      List<RealmsSlot> $$0 = new ArrayList();
      $$0.add(RealmsSlot.defaults(1));
      $$0.add(RealmsSlot.defaults(2));
      $$0.add(RealmsSlot.defaults(3));
      return $$0;
   }

   public boolean isCompatible() {
      return this.compatibility.isCompatible();
   }

   public boolean needsUpgrade() {
      return this.compatibility.needsUpgrade();
   }

   public boolean needsDowngrade() {
      return this.compatibility.needsDowngrade();
   }

   public boolean shouldPlayButtonBeActive() {
      boolean $$0 = !this.expired && this.state == RealmsServer.State.OPEN;
      return $$0 && (this.isCompatible() || this.needsUpgrade() || this.isSelfOwnedServer());
   }

   private boolean isSelfOwnedServer() {
      return Minecraft.getInstance().isLocalPlayer(this.ownerUUID);
   }

   public int hashCode() {
      return Objects.hash(new Object[]{this.id, this.name, this.motd, this.state, this.owner, this.expired});
   }

   public boolean equals(Object $$0) {
      if ($$0 == null) {
         return false;
      } else if ($$0 == this) {
         return true;
      } else if ($$0.getClass() != this.getClass()) {
         return false;
      } else {
         RealmsServer $$1 = (RealmsServer)$$0;
         return new EqualsBuilder()
            .append(this.id, $$1.id)
            .append(this.name, $$1.name)
            .append(this.motd, $$1.motd)
            .append(this.state, $$1.state)
            .append(this.owner, $$1.owner)
            .append(this.expired, $$1.expired)
            .append(this.worldType, this.worldType)
            .isEquals();
      }
   }

   public RealmsServer clone() {
      RealmsServer $$0 = new RealmsServer();
      $$0.id = this.id;
      $$0.remoteSubscriptionId = this.remoteSubscriptionId;
      $$0.name = this.name;
      $$0.motd = this.motd;
      $$0.state = this.state;
      $$0.owner = this.owner;
      $$0.players = this.players;
      $$0.slotList = this.slotList.stream().map(RealmsSlot::clone).toList();
      $$0.slots = this.cloneSlots(this.slots);
      $$0.expired = this.expired;
      $$0.expiredTrial = this.expiredTrial;
      $$0.daysLeft = this.daysLeft;
      $$0.worldType = this.worldType;
      $$0.isHardcore = this.isHardcore;
      $$0.gameMode = this.gameMode;
      $$0.ownerUUID = this.ownerUUID;
      $$0.minigameName = this.minigameName;
      $$0.activeSlot = this.activeSlot;
      $$0.minigameId = this.minigameId;
      $$0.minigameImage = this.minigameImage;
      $$0.parentWorldName = this.parentWorldName;
      $$0.parentRealmId = this.parentRealmId;
      $$0.activeVersion = this.activeVersion;
      $$0.compatibility = this.compatibility;
      $$0.regionSelectionPreference = this.regionSelectionPreference != null ? this.regionSelectionPreference.clone() : null;
      return $$0;
   }

   public Map<Integer, RealmsSlot> cloneSlots(Map<Integer, RealmsSlot> $$0) {
      Map<Integer, RealmsSlot> $$1 = Maps.newHashMap();

      for(Entry<Integer, RealmsSlot> $$2 : $$0.entrySet()) {
         $$1.put((Integer)$$2.getKey(), new RealmsSlot($$2.getKey(), ((RealmsSlot)$$2.getValue()).options.clone(), ((RealmsSlot)$$2.getValue()).settings));
      }

      return $$1;
   }

   public boolean isSnapshotRealm() {
      return this.parentRealmId != -1L;
   }

   public boolean isMinigameActive() {
      return this.worldType == RealmsServer.WorldType.MINIGAME;
   }

   public String getWorldName(int $$0) {
      return this.name == null
         ? ((RealmsSlot)this.slots.get($$0)).options.getSlotName($$0)
         : this.name + " (" + ((RealmsSlot)this.slots.get($$0)).options.getSlotName($$0) + ")";
   }

   public ServerData toServerData(String $$0) {
      return new ServerData((String)Objects.requireNonNullElse(this.name, "unknown server"), $$0, ServerData.Type.REALM);
   }

   public static enum Compatibility {
      UNVERIFIABLE,
      INCOMPATIBLE,
      RELEASE_TYPE_INCOMPATIBLE,
      NEEDS_DOWNGRADE,
      NEEDS_UPGRADE,
      COMPATIBLE;

      public boolean isCompatible() {
         return this == COMPATIBLE;
      }

      public boolean needsUpgrade() {
         return this == NEEDS_UPGRADE;
      }

      public boolean needsDowngrade() {
         return this == NEEDS_DOWNGRADE;
      }
   }

   public static class McoServerComparator implements Comparator<RealmsServer> {
      private final String refOwner;

      public McoServerComparator(String $$0) {
         this.refOwner = $$0;
      }

      public int compare(RealmsServer $$0, RealmsServer $$1) {
         return ComparisonChain.start()
            .compareTrueFirst($$0.isSnapshotRealm(), $$1.isSnapshotRealm())
            .compareTrueFirst($$0.state == RealmsServer.State.UNINITIALIZED, $$1.state == RealmsServer.State.UNINITIALIZED)
            .compareTrueFirst($$0.expiredTrial, $$1.expiredTrial)
            .compareTrueFirst(Objects.equals($$0.owner, this.refOwner), Objects.equals($$1.owner, this.refOwner))
            .compareFalseFirst($$0.expired, $$1.expired)
            .compareTrueFirst($$0.state == RealmsServer.State.OPEN, $$1.state == RealmsServer.State.OPEN)
            .compare($$0.id, $$1.id)
            .result();
      }
   }

   public static enum State {
      CLOSED,
      OPEN,
      UNINITIALIZED;
   }

   public static enum WorldType {
      NORMAL,
      MINIGAME,
      ADVENTUREMAP,
      EXPERIENCE,
      INSPIRATION;
   }
}
