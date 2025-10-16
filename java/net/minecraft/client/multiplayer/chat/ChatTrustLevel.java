package net.minecraft.client.multiplayer.chat;

import com.mojang.serialization.Codec;
import java.time.Instant;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.client.GuiMessageTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.network.chat.Style;
import net.minecraft.util.StringRepresentable;

public enum ChatTrustLevel implements StringRepresentable {
   SECURE("secure"),
   MODIFIED("modified"),
   NOT_SECURE("not_secure");

   public static final Codec<ChatTrustLevel> CODEC = StringRepresentable.fromEnum(ChatTrustLevel::values);
   private final String serializedName;

   private ChatTrustLevel(final String param3) {
      this.serializedName = $$0;
   }

   public static ChatTrustLevel evaluate(PlayerChatMessage $$0, Component $$1, Instant $$2) {
      if (!$$0.hasSignature() || $$0.hasExpiredClient($$2)) {
         return NOT_SECURE;
      } else {
         return isModified($$0, $$1) ? MODIFIED : SECURE;
      }
   }

   private static boolean isModified(PlayerChatMessage $$0, Component $$1) {
      if (!$$1.getString().contains($$0.signedContent())) {
         return true;
      } else {
         Component $$2 = $$0.unsignedContent();
         return $$2 == null ? false : containsModifiedStyle($$2);
      }
   }

   private static boolean containsModifiedStyle(Component $$0) {
      return $$0.visit(($$0x, $$1) -> isModifiedStyle($$0x) ? Optional.of(true) : Optional.empty(), Style.EMPTY).orElse(false);
   }

   private static boolean isModifiedStyle(Style $$0) {
      return !$$0.getFont().equals(FontDescription.DEFAULT);
   }

   public boolean isNotSecure() {
      return this == NOT_SECURE;
   }

   @Nullable
   public GuiMessageTag createTag(PlayerChatMessage $$0) {
      return switch(this.ordinal()) {
         case 1 -> GuiMessageTag.chatModified($$0.signedContent());
         case 2 -> GuiMessageTag.chatNotSecure();
         default -> null;
      };
   }

   @Override
   public String getSerializedName() {
      return this.serializedName;
   }
}
