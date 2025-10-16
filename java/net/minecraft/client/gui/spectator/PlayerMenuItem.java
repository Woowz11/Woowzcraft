package net.minecraft.client.gui.spectator;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundTeleportToEntityPacket;
import net.minecraft.util.ARGB;

public class PlayerMenuItem implements SpectatorMenuItem {
   private final PlayerInfo playerInfo;
   private final Component name;

   public PlayerMenuItem(PlayerInfo $$0) {
      this.playerInfo = $$0;
      this.name = Component.literal($$0.getProfile().name());
   }

   @Override
   public void selectItem(SpectatorMenu $$0) {
      Minecraft.getInstance().getConnection().send(new ServerboundTeleportToEntityPacket(this.playerInfo.getProfile().id()));
   }

   @Override
   public Component getName() {
      return this.name;
   }

   @Override
   public void renderIcon(GuiGraphics $$0, float $$1, float $$2) {
      PlayerFaceRenderer.draw($$0, this.playerInfo.getSkin(), 2, 2, 12, ARGB.white($$2));
   }

   @Override
   public boolean isEnabled() {
      return true;
   }
}
