package net.minecraft.client.gui.screens.inventory.tooltip;

import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

public class ClientActivePlayersTooltip implements ClientTooltipComponent {
   private static final int SKIN_SIZE = 10;
   private static final int PADDING = 2;
   private final List<PlayerSkinRenderCache.RenderInfo> activePlayers;

   public ClientActivePlayersTooltip(ClientActivePlayersTooltip.ActivePlayersTooltip $$0) {
      this.activePlayers = $$0.profiles();
   }

   @Override
   public int getHeight(Font $$0) {
      return this.activePlayers.size() * 12 + 2;
   }

   private static String getName(PlayerSkinRenderCache.RenderInfo $$0) {
      return $$0.gameProfile().name();
   }

   @Override
   public int getWidth(Font $$0) {
      int $$1 = 0;

      for(PlayerSkinRenderCache.RenderInfo $$2 : this.activePlayers) {
         int $$3 = $$0.width(getName($$2));
         if ($$3 > $$1) {
            $$1 = $$3;
         }
      }

      return $$1 + 10 + 6;
   }

   @Override
   public void renderImage(Font $$0, int $$1, int $$2, int $$3, int $$4, GuiGraphics $$5) {
      for(int $$6 = 0; $$6 < this.activePlayers.size(); ++$$6) {
         PlayerSkinRenderCache.RenderInfo $$7 = (PlayerSkinRenderCache.RenderInfo)this.activePlayers.get($$6);
         int $$8 = $$2 + 2 + $$6 * 12;
         PlayerFaceRenderer.draw($$5, $$7.playerSkin(), $$1 + 2, $$8, 10);
         $$5.drawString($$0, getName($$7), $$1 + 10 + 4, $$8 + 2, -1);
      }
   }

   public static record ActivePlayersTooltip(List<PlayerSkinRenderCache.RenderInfo> profiles) implements TooltipComponent {
   }
}
