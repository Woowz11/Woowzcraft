package net.minecraft.client.multiplayer;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.status.ServerStatus;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.PngInfo;
import org.slf4j.Logger;

public class ServerData {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int MAX_ICON_SIZE = 1024;
   public String name;
   public String ip;
   public Component status;
   public Component motd;
   @Nullable
   public ServerStatus.Players players;
   public long ping;
   public int protocol = SharedConstants.getCurrentVersion().protocolVersion();
   public Component version = Component.literal(SharedConstants.getCurrentVersion().name());
   public List<Component> playerList = Collections.emptyList();
   private ServerData.ServerPackStatus packStatus = ServerData.ServerPackStatus.PROMPT;
   @Nullable
   private byte[] iconBytes;
   private ServerData.Type type;
   private int acceptedCodeOfConduct;
   private ServerData.State state = ServerData.State.INITIAL;

   public ServerData(String $$0, String $$1, ServerData.Type $$2) {
      this.name = $$0;
      this.ip = $$1;
      this.type = $$2;
   }

   public CompoundTag write() {
      CompoundTag $$0 = new CompoundTag();
      $$0.putString("name", this.name);
      $$0.putString("ip", this.ip);
      $$0.storeNullable("icon", ExtraCodecs.BASE64_STRING, this.iconBytes);
      $$0.store(ServerData.ServerPackStatus.FIELD_CODEC, this.packStatus);
      if (this.acceptedCodeOfConduct != 0) {
         $$0.putInt("acceptedCodeOfConduct", this.acceptedCodeOfConduct);
      }

      return $$0;
   }

   public ServerData.ServerPackStatus getResourcePackStatus() {
      return this.packStatus;
   }

   public void setResourcePackStatus(ServerData.ServerPackStatus $$0) {
      this.packStatus = $$0;
   }

   public static ServerData read(CompoundTag $$0) {
      ServerData $$1 = new ServerData($$0.getStringOr("name", ""), $$0.getStringOr("ip", ""), ServerData.Type.OTHER);
      $$1.setIconBytes((byte[])$$0.read("icon", ExtraCodecs.BASE64_STRING).orElse(null));
      $$1.setResourcePackStatus((ServerData.ServerPackStatus)$$0.read(ServerData.ServerPackStatus.FIELD_CODEC).orElse(ServerData.ServerPackStatus.PROMPT));
      $$1.acceptedCodeOfConduct = $$0.getIntOr("acceptedCodeOfConduct", 0);
      return $$1;
   }

   @Nullable
   public byte[] getIconBytes() {
      return this.iconBytes;
   }

   public void setIconBytes(@Nullable byte[] $$0) {
      this.iconBytes = $$0;
   }

   public boolean isLan() {
      return this.type == ServerData.Type.LAN;
   }

   public boolean isRealm() {
      return this.type == ServerData.Type.REALM;
   }

   public ServerData.Type type() {
      return this.type;
   }

   public boolean hasAcceptedCodeOfConduct(String $$0) {
      return this.acceptedCodeOfConduct == $$0.hashCode();
   }

   public void acceptCodeOfConduct(String $$0) {
      this.acceptedCodeOfConduct = $$0.hashCode();
   }

   public void clearCodeOfConduct() {
      this.acceptedCodeOfConduct = 0;
   }

   public void copyNameIconFrom(ServerData $$0) {
      this.ip = $$0.ip;
      this.name = $$0.name;
      this.iconBytes = $$0.iconBytes;
   }

   public void copyFrom(ServerData $$0) {
      this.copyNameIconFrom($$0);
      this.setResourcePackStatus($$0.getResourcePackStatus());
      this.type = $$0.type;
   }

   public ServerData.State state() {
      return this.state;
   }

   public void setState(ServerData.State $$0) {
      this.state = $$0;
   }

   @Nullable
   public static byte[] validateIcon(@Nullable byte[] $$0) {
      if ($$0 != null) {
         try {
            PngInfo $$1 = PngInfo.fromBytes($$0);
            if ($$1.width() <= 1024 && $$1.height() <= 1024) {
               return $$0;
            }
         } catch (IOException var2) {
            LOGGER.warn("Failed to decode server icon", var2);
         }
      }

      return null;
   }

   public static enum ServerPackStatus {
      ENABLED("enabled"),
      DISABLED("disabled"),
      PROMPT("prompt");

      public static final MapCodec<ServerData.ServerPackStatus> FIELD_CODEC = Codec.BOOL
         .optionalFieldOf("acceptTextures")
         .xmap($$0 -> (ServerData.ServerPackStatus)$$0.map($$0x -> $$0x ? ENABLED : DISABLED).orElse(PROMPT), $$0 -> {
            return switch($$0.ordinal()) {
               case 0 -> Optional.of(true);
               case 1 -> Optional.of(false);
               case 2 -> Optional.empty();
               default -> throw new MatchException(null, null);
            };
         });
      private final Component name;

      private ServerPackStatus(final String param3) {
         this.name = Component.translatable("manageServer.resourcePack." + $$0);
      }

      public Component getName() {
         return this.name;
      }
   }

   public static enum State {
      INITIAL,
      PINGING,
      UNREACHABLE,
      INCOMPATIBLE,
      SUCCESSFUL;
   }

   public static enum Type {
      LAN,
      REALM,
      OTHER;
   }
}
