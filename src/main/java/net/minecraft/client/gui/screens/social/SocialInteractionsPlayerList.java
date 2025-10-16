package net.minecraft.client.gui.screens.social;

import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.multiplayer.chat.ChatLog;
import net.minecraft.client.multiplayer.chat.LoggedChatEvent;
import net.minecraft.client.multiplayer.chat.LoggedChatMessage;

public class SocialInteractionsPlayerList extends ContainerObjectSelectionList<PlayerEntry> {
   private final SocialInteractionsScreen socialInteractionsScreen;
   private final List<PlayerEntry> players = Lists.<PlayerEntry>newArrayList();
   @Nullable
   private String filter;

   public SocialInteractionsPlayerList(SocialInteractionsScreen $$0, Minecraft $$1, int $$2, int $$3, int $$4, int $$5) {
      super($$1, $$2, $$3, $$4, $$5);
      this.socialInteractionsScreen = $$0;
   }

   @Override
   protected void renderListBackground(GuiGraphics $$0) {
   }

   @Override
   protected void renderListSeparators(GuiGraphics $$0) {
   }

   @Override
   protected void enableScissor(GuiGraphics $$0) {
      $$0.enableScissor(this.getX(), this.getY() + 4, this.getRight(), this.getBottom());
   }

   public void updatePlayerList(Collection<UUID> $$0, double $$1, boolean $$2) {
      Map<UUID, PlayerEntry> $$3 = new HashMap();
      this.addOnlinePlayers($$0, $$3);
      if ($$2) {
         this.addSeenPlayers($$3);
      }

      this.updatePlayersFromChatLog($$3, $$2);
      this.updateFiltersAndScroll($$3.values(), $$1);
   }

   private void addOnlinePlayers(Collection<UUID> $$0, Map<UUID, PlayerEntry> $$1) {
      ClientPacketListener $$2 = this.minecraft.player.connection;

      for(UUID $$3 : $$0) {
         PlayerInfo $$4 = $$2.getPlayerInfo($$3);
         if ($$4 != null) {
            PlayerEntry $$5 = this.makePlayerEntry($$3, $$4);
            $$1.put($$3, $$5);
         }
      }
   }

   private void addSeenPlayers(Map<UUID, PlayerEntry> $$0) {
      Map<UUID, PlayerInfo> $$1 = this.minecraft.player.connection.getSeenPlayers();

      for(java.util.Map.Entry<UUID, PlayerInfo> $$2 : $$1.entrySet()) {
         $$0.computeIfAbsent((UUID)$$2.getKey(), $$1x -> {
            PlayerEntry $$2xx = this.makePlayerEntry($$1x, (PlayerInfo)$$2.getValue());
            $$2xx.setRemoved(true);
            return $$2xx;
         });
      }
   }

   private PlayerEntry makePlayerEntry(UUID $$0, PlayerInfo $$1) {
      return new PlayerEntry(this.minecraft, this.socialInteractionsScreen, $$0, $$1.getProfile().name(), $$1::getSkin, $$1.hasVerifiableChat());
   }

   private void updatePlayersFromChatLog(Map<UUID, PlayerEntry> $$0, boolean $$1) {
      Map<UUID, GameProfile> $$2 = collectProfilesFromChatLog(this.minecraft.getReportingContext().chatLog());
      $$2.forEach(
         ($$2x, $$3) -> {
            PlayerEntry $$4;
            if ($$1) {
               $$4 = (PlayerEntry)$$0.computeIfAbsent(
                  $$2x,
                  $$1xx -> {
                     PlayerEntry $$2xxx = new PlayerEntry(
                        this.minecraft, this.socialInteractionsScreen, $$3.id(), $$3.name(), this.minecraft.getSkinManager().createLookup($$3, true), true
                     );
                     $$2xxx.setRemoved(true);
                     return $$2xxx;
                  }
               );
            } else {
               $$4 = (PlayerEntry)$$0.get($$2x);
               if ($$4 == null) {
                  return;
               }
            }
   
            $$4.setHasRecentMessages(true);
         }
      );
   }

   private static Map<UUID, GameProfile> collectProfilesFromChatLog(ChatLog $$0) {
      Map<UUID, GameProfile> $$1 = new Object2ObjectLinkedOpenHashMap();

      for(int $$2 = $$0.end(); $$2 >= $$0.start(); --$$2) {
         LoggedChatEvent $$3 = $$0.lookup($$2);
         if ($$3 instanceof LoggedChatMessage.Player $$4 && $$4.message().hasSignature()) {
            $$1.put($$4.profileId(), $$4.profile());
         }
      }

      return $$1;
   }

   private void sortPlayerEntries() {
      this.players.sort(Comparator.comparing($$0 -> {
         if (this.minecraft.isLocalPlayer($$0.getPlayerId())) {
            return 0;
         } else if (this.minecraft.getReportingContext().hasDraftReportFor($$0.getPlayerId())) {
            return 1;
         } else if ($$0.getPlayerId().version() == 2) {
            return 4;
         } else {
            return $$0.hasRecentMessages() ? 2 : 3;
         }
      }).thenComparing($$0 -> {
         if (!$$0.getPlayerName().isBlank()) {
            int $$1 = $$0.getPlayerName().codePointAt(0);
            if ($$1 == 95 || $$1 >= 97 && $$1 <= 122 || $$1 >= 65 && $$1 <= 90 || $$1 >= 48 && $$1 <= 57) {
               return 0;
            }
         }

         return 1;
      }).thenComparing(PlayerEntry::getPlayerName, String::compareToIgnoreCase));
   }

   private void updateFiltersAndScroll(Collection<PlayerEntry> $$0, double $$1) {
      this.players.clear();
      this.players.addAll($$0);
      this.sortPlayerEntries();
      this.updateFilteredPlayers();
      this.replaceEntries(this.players);
      this.setScrollAmount($$1);
   }

   private void updateFilteredPlayers() {
      if (this.filter != null) {
         this.players.removeIf($$0 -> !$$0.getPlayerName().toLowerCase(Locale.ROOT).contains(this.filter));
         this.replaceEntries(this.players);
      }
   }

   public void setFilter(String $$0) {
      this.filter = $$0;
   }

   public boolean isEmpty() {
      return this.players.isEmpty();
   }

   public void addPlayer(PlayerInfo $$0, SocialInteractionsScreen.Page $$1) {
      UUID $$2 = $$0.getProfile().id();

      for(PlayerEntry $$3 : this.players) {
         if ($$3.getPlayerId().equals($$2)) {
            $$3.setRemoved(false);
            return;
         }
      }

      if (($$1 == SocialInteractionsScreen.Page.ALL || this.minecraft.getPlayerSocialManager().shouldHideMessageFrom($$2))
         && (Strings.isNullOrEmpty(this.filter) || $$0.getProfile().name().toLowerCase(Locale.ROOT).contains(this.filter))) {
         boolean $$4 = $$0.hasVerifiableChat();
         PlayerEntry $$5 = new PlayerEntry(this.minecraft, this.socialInteractionsScreen, $$0.getProfile().id(), $$0.getProfile().name(), $$0::getSkin, $$4);
         this.addEntry($$5);
         this.players.add($$5);
      }
   }

   public void removePlayer(UUID $$0) {
      for(PlayerEntry $$1 : this.players) {
         if ($$1.getPlayerId().equals($$0)) {
            $$1.setRemoved(true);
            return;
         }
      }
   }

   public void refreshHasDraftReport() {
      this.players.forEach($$0 -> $$0.refreshHasDraftReport(this.minecraft.getReportingContext()));
   }
}
