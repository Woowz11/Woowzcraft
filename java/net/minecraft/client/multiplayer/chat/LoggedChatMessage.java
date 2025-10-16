package net.minecraft.client.multiplayer.chat;

import com.mojang.authlib.GameProfile;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.util.ExtraCodecs;

public interface LoggedChatMessage extends LoggedChatEvent {
   static LoggedChatMessage.Player player(GameProfile $$0, PlayerChatMessage $$1, ChatTrustLevel $$2) {
      return new LoggedChatMessage.Player($$0, $$1, $$2);
   }

   static LoggedChatMessage.System system(Component $$0, Instant $$1) {
      return new LoggedChatMessage.System($$0, $$1);
   }

   Component toContentComponent();

   default Component toNarrationComponent() {
      return this.toContentComponent();
   }

   boolean canReport(UUID var1);

   public static record Player(GameProfile profile, PlayerChatMessage message, ChatTrustLevel trustLevel) implements LoggedChatMessage {
      public static final MapCodec<LoggedChatMessage.Player> CODEC = RecordCodecBuilder.mapCodec(
         $$0 -> $$0.group(
                  ExtraCodecs.AUTHLIB_GAME_PROFILE.fieldOf("profile").forGetter(LoggedChatMessage.Player::profile),
                  PlayerChatMessage.MAP_CODEC.forGetter(LoggedChatMessage.Player::message),
                  ChatTrustLevel.CODEC.optionalFieldOf("trust_level", ChatTrustLevel.SECURE).forGetter(LoggedChatMessage.Player::trustLevel)
               )
               .apply($$0, LoggedChatMessage.Player::new)
      );
      private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT);

      @Override
      public Component toContentComponent() {
         if (!this.message.filterMask().isEmpty()) {
            Component $$0 = this.message.filterMask().applyWithFormatting(this.message.signedContent());
            return (Component)($$0 != null ? $$0 : Component.empty());
         } else {
            return this.message.decoratedContent();
         }
      }

      @Override
      public Component toNarrationComponent() {
         Component $$0 = this.toContentComponent();
         Component $$1 = this.getTimeComponent();
         return Component.translatable("gui.chatSelection.message.narrate", this.profile.name(), $$0, $$1);
      }

      public Component toHeadingComponent() {
         Component $$0 = this.getTimeComponent();
         return Component.translatable("gui.chatSelection.heading", this.profile.name(), $$0);
      }

      private Component getTimeComponent() {
         LocalDateTime $$0 = LocalDateTime.ofInstant(this.message.timeStamp(), ZoneOffset.systemDefault());
         return Component.literal($$0.format(TIME_FORMATTER)).withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY);
      }

      @Override
      public boolean canReport(UUID $$0) {
         return this.message.hasSignatureFrom($$0);
      }

      public UUID profileId() {
         return this.profile.id();
      }

      @Override
      public LoggedChatEvent.Type type() {
         return LoggedChatEvent.Type.PLAYER;
      }
   }

   public static record System(Component message, Instant timeStamp) implements LoggedChatMessage {
      public static final MapCodec<LoggedChatMessage.System> CODEC = RecordCodecBuilder.mapCodec(
         $$0 -> $$0.group(
                  ComponentSerialization.CODEC.fieldOf("message").forGetter(LoggedChatMessage.System::message),
                  ExtraCodecs.INSTANT_ISO8601.fieldOf("time_stamp").forGetter(LoggedChatMessage.System::timeStamp)
               )
               .apply($$0, LoggedChatMessage.System::new)
      );

      @Override
      public Component toContentComponent() {
         return this.message;
      }

      @Override
      public boolean canReport(UUID $$0) {
         return false;
      }

      @Override
      public LoggedChatEvent.Type type() {
         return LoggedChatEvent.Type.SYSTEM;
      }
   }
}
