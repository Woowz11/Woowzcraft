package com.mojang.realmsclient.dto;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.util.JsonUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.PopupScreen;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.LenientJsonParser;
import org.slf4j.Logger;

public class RealmsNotification {
   static final Logger LOGGER = LogUtils.getLogger();
   private static final String NOTIFICATION_UUID = "notificationUuid";
   private static final String DISMISSABLE = "dismissable";
   private static final String SEEN = "seen";
   private static final String TYPE = "type";
   private static final String VISIT_URL = "visitUrl";
   private static final String INFO_POPUP = "infoPopup";
   static final Component BUTTON_TEXT_FALLBACK = Component.translatable("mco.notification.visitUrl.buttonText.default");
   final UUID uuid;
   final boolean dismissable;
   final boolean seen;
   final String type;

   RealmsNotification(UUID $$0, boolean $$1, boolean $$2, String $$3) {
      this.uuid = $$0;
      this.dismissable = $$1;
      this.seen = $$2;
      this.type = $$3;
   }

   public boolean seen() {
      return this.seen;
   }

   public boolean dismissable() {
      return this.dismissable;
   }

   public UUID uuid() {
      return this.uuid;
   }

   public static List<RealmsNotification> parseList(String $$0) {
      List<RealmsNotification> $$1 = new ArrayList();

      try {
         for(JsonElement $$3 : LenientJsonParser.parse($$0).getAsJsonObject().get("notifications").getAsJsonArray()) {
            $$1.add(parse($$3.getAsJsonObject()));
         }
      } catch (Exception var5) {
         LOGGER.error("Could not parse list of RealmsNotifications", var5);
      }

      return $$1;
   }

   private static RealmsNotification parse(JsonObject $$0) {
      UUID $$1 = JsonUtils.getUuidOr("notificationUuid", $$0, null);
      if ($$1 == null) {
         throw new IllegalStateException("Missing required property notificationUuid");
      } else {
         boolean $$2 = JsonUtils.getBooleanOr("dismissable", $$0, true);
         boolean $$3 = JsonUtils.getBooleanOr("seen", $$0, false);
         String $$4 = JsonUtils.getRequiredString("type", $$0);
         RealmsNotification $$5 = new RealmsNotification($$1, $$2, $$3, $$4);

         return (RealmsNotification)(switch($$4) {
            case "visitUrl" -> RealmsNotification.VisitUrl.parse($$5, $$0);
            case "infoPopup" -> RealmsNotification.InfoPopup.parse($$5, $$0);
            default -> $$5;
         });
      }
   }

   public static class InfoPopup extends RealmsNotification {
      private static final String TITLE = "title";
      private static final String MESSAGE = "message";
      private static final String IMAGE = "image";
      private static final String URL_BUTTON = "urlButton";
      private final RealmsText title;
      private final RealmsText message;
      private final ResourceLocation image;
      @Nullable
      private final RealmsNotification.UrlButton urlButton;

      private InfoPopup(RealmsNotification $$0, RealmsText $$1, RealmsText $$2, ResourceLocation $$3, @Nullable RealmsNotification.UrlButton $$4) {
         super($$0.uuid, $$0.dismissable, $$0.seen, $$0.type);
         this.title = $$1;
         this.message = $$2;
         this.image = $$3;
         this.urlButton = $$4;
      }

      public static RealmsNotification.InfoPopup parse(RealmsNotification $$0, JsonObject $$1) {
         RealmsText $$2 = JsonUtils.getRequired("title", $$1, RealmsText::parse);
         RealmsText $$3 = JsonUtils.getRequired("message", $$1, RealmsText::parse);
         ResourceLocation $$4 = ResourceLocation.parse(JsonUtils.getRequiredString("image", $$1));
         RealmsNotification.UrlButton $$5 = JsonUtils.getOptional("urlButton", $$1, RealmsNotification.UrlButton::parse);
         return new RealmsNotification.InfoPopup($$0, $$2, $$3, $$4, $$5);
      }

      @Nullable
      public PopupScreen buildScreen(Screen $$0, Consumer<UUID> $$1) {
         Component $$2 = this.title.createComponent();
         if ($$2 == null) {
            RealmsNotification.LOGGER.warn("Realms info popup had title with no available translation: {}", this.title);
            return null;
         } else {
            PopupScreen.Builder $$3 = new PopupScreen.Builder($$0, $$2).setImage(this.image).setMessage(this.message.createComponent(CommonComponents.EMPTY));
            if (this.urlButton != null) {
               $$3.addButton(this.urlButton.urlText.createComponent(RealmsNotification.BUTTON_TEXT_FALLBACK), $$2x -> {
                  Minecraft $$3xx = Minecraft.getInstance();
                  $$3xx.setScreen(new ConfirmLinkScreen($$3xx -> {
                     if ($$3xx) {
                        Util.getPlatform().openUri(this.urlButton.url);
                        $$3x.setScreen($$0);
                     } else {
                        $$3x.setScreen($$2x);
                     }
                  }, this.urlButton.url, true));
                  $$1.accept(this.uuid());
               });
            }

            $$3.addButton(CommonComponents.GUI_OK, $$1x -> {
               $$1x.onClose();
               $$1.accept(this.uuid());
            });
            $$3.onClose(() -> $$1.accept(this.uuid()));
            return $$3.build();
         }
      }
   }

   static record UrlButton(String url, RealmsText urlText) {
      final String url;
      final RealmsText urlText;
      private static final String URL = "url";
      private static final String URL_TEXT = "urlText";

      public static RealmsNotification.UrlButton parse(JsonObject $$0) {
         String $$1 = JsonUtils.getRequiredString("url", $$0);
         RealmsText $$2 = JsonUtils.getRequired("urlText", $$0, RealmsText::parse);
         return new RealmsNotification.UrlButton($$1, $$2);
      }
   }

   public static class VisitUrl extends RealmsNotification {
      private static final String URL = "url";
      private static final String BUTTON_TEXT = "buttonText";
      private static final String MESSAGE = "message";
      private final String url;
      private final RealmsText buttonText;
      private final RealmsText message;

      private VisitUrl(RealmsNotification $$0, String $$1, RealmsText $$2, RealmsText $$3) {
         super($$0.uuid, $$0.dismissable, $$0.seen, $$0.type);
         this.url = $$1;
         this.buttonText = $$2;
         this.message = $$3;
      }

      public static RealmsNotification.VisitUrl parse(RealmsNotification $$0, JsonObject $$1) {
         String $$2 = JsonUtils.getRequiredString("url", $$1);
         RealmsText $$3 = JsonUtils.getRequired("buttonText", $$1, RealmsText::parse);
         RealmsText $$4 = JsonUtils.getRequired("message", $$1, RealmsText::parse);
         return new RealmsNotification.VisitUrl($$0, $$2, $$3, $$4);
      }

      public Component getMessage() {
         return this.message.createComponent(Component.translatable("mco.notification.visitUrl.message.default"));
      }

      public Button buildOpenLinkButton(Screen $$0) {
         Component $$1 = this.buttonText.createComponent(RealmsNotification.BUTTON_TEXT_FALLBACK);
         return Button.builder($$1, ConfirmLinkScreen.confirmLink($$0, this.url)).build();
      }
   }
}
