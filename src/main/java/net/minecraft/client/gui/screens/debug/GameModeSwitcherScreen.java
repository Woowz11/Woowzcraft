package net.minecraft.client.gui.screens.debug;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundChangeGameModePacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

public class GameModeSwitcherScreen extends Screen {
   static final ResourceLocation SLOT_SPRITE = ResourceLocation.withDefaultNamespace("gamemode_switcher/slot");
   static final ResourceLocation SELECTION_SPRITE = ResourceLocation.withDefaultNamespace("gamemode_switcher/selection");
   private static final ResourceLocation GAMEMODE_SWITCHER_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/container/gamemode_switcher.png");
   private static final int SPRITE_SHEET_WIDTH = 128;
   private static final int SPRITE_SHEET_HEIGHT = 128;
   private static final int SLOT_AREA = 26;
   private static final int SLOT_PADDING = 5;
   private static final int SLOT_AREA_PADDED = 31;
   private static final int HELP_TIPS_OFFSET_Y = 5;
   private static final int ALL_SLOTS_WIDTH = GameModeSwitcherScreen.GameModeIcon.values().length * 31 - 5;
   private static final Component SELECT_KEY = Component.translatable(
      "debug.gamemodes.select_next", Component.translatable("debug.gamemodes.press_f4").withStyle(ChatFormatting.AQUA)
   );
   private final GameModeSwitcherScreen.GameModeIcon previousHovered;
   private GameModeSwitcherScreen.GameModeIcon currentlyHovered;
   private int firstMouseX;
   private int firstMouseY;
   private boolean setFirstMousePos;
   private final List<GameModeSwitcherScreen.GameModeSlot> slots = Lists.<GameModeSwitcherScreen.GameModeSlot>newArrayList();

   public GameModeSwitcherScreen() {
      super(GameNarrator.NO_TITLE);
      this.previousHovered = GameModeSwitcherScreen.GameModeIcon.getFromGameType(this.getDefaultSelected());
      this.currentlyHovered = this.previousHovered;
   }

   private GameType getDefaultSelected() {
      MultiPlayerGameMode $$0 = Minecraft.getInstance().gameMode;
      GameType $$1 = $$0.getPreviousPlayerMode();
      if ($$1 != null) {
         return $$1;
      } else {
         return $$0.getPlayerMode() == GameType.CREATIVE ? GameType.SURVIVAL : GameType.CREATIVE;
      }
   }

   @Override
   protected void init() {
      super.init();
      this.slots.clear();
      this.currentlyHovered = this.previousHovered;

      for(int $$0 = 0; $$0 < GameModeSwitcherScreen.GameModeIcon.VALUES.length; ++$$0) {
         GameModeSwitcherScreen.GameModeIcon $$1 = GameModeSwitcherScreen.GameModeIcon.VALUES[$$0];
         this.slots.add(new GameModeSwitcherScreen.GameModeSlot($$1, this.width / 2 - ALL_SLOTS_WIDTH / 2 + $$0 * 31, this.height / 2 - 31));
      }
   }

   @Override
   public void render(GuiGraphics $$0, int $$1, int $$2, float $$3) {
      if (!this.checkToClose()) {
         $$0.drawCenteredString(this.font, this.currentlyHovered.name, this.width / 2, this.height / 2 - 31 - 20, -1);
         $$0.drawCenteredString(this.font, SELECT_KEY, this.width / 2, this.height / 2 + 5, -1);
         if (!this.setFirstMousePos) {
            this.firstMouseX = $$1;
            this.firstMouseY = $$2;
            this.setFirstMousePos = true;
         }

         boolean $$4 = this.firstMouseX == $$1 && this.firstMouseY == $$2;

         for(GameModeSwitcherScreen.GameModeSlot $$5 : this.slots) {
            $$5.render($$0, $$1, $$2, $$3);
            $$5.setSelected(this.currentlyHovered == $$5.icon);
            if (!$$4 && $$5.isHoveredOrFocused()) {
               this.currentlyHovered = $$5.icon;
            }
         }
      }
   }

   @Override
   public void renderBackground(GuiGraphics $$0, int $$1, int $$2, float $$3) {
      int $$4 = this.width / 2 - 62;
      int $$5 = this.height / 2 - 31 - 27;
      $$0.blit(RenderPipelines.GUI_TEXTURED, GAMEMODE_SWITCHER_LOCATION, $$4, $$5, 0.0F, 0.0F, 125, 75, 128, 128);
   }

   private void switchToHoveredGameMode() {
      switchToHoveredGameMode(this.minecraft, this.currentlyHovered);
   }

   private static void switchToHoveredGameMode(Minecraft $$0, GameModeSwitcherScreen.GameModeIcon $$1) {
      if ($$0.canSwitchGameMode()) {
         GameModeSwitcherScreen.GameModeIcon $$2 = GameModeSwitcherScreen.GameModeIcon.getFromGameType($$0.gameMode.getPlayerMode());
         if ($$0.player.hasPermissions(2) && $$1 != $$2) {
            $$0.player.connection.send(new ServerboundChangeGameModePacket($$1.mode));
         }
      }
   }

   private boolean checkToClose() {
      if (!InputConstants.isKeyDown(this.minecraft.getWindow(), 292)) {
         this.switchToHoveredGameMode();
         this.minecraft.setScreen(null);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean keyPressed(KeyEvent $$0) {
      if ($$0.key() == 293) {
         this.setFirstMousePos = false;
         this.currentlyHovered = this.currentlyHovered.getNext();
         return true;
      } else {
         return super.keyPressed($$0);
      }
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   static enum GameModeIcon {
      CREATIVE(Component.translatable("gameMode.creative"), GameType.CREATIVE, new ItemStack(Blocks.GRASS_BLOCK)),
      SURVIVAL(Component.translatable("gameMode.survival"), GameType.SURVIVAL, new ItemStack(Items.IRON_SWORD)),
      ADVENTURE(Component.translatable("gameMode.adventure"), GameType.ADVENTURE, new ItemStack(Items.MAP)),
      SPECTATOR(Component.translatable("gameMode.spectator"), GameType.SPECTATOR, new ItemStack(Items.ENDER_EYE));

      static final GameModeSwitcherScreen.GameModeIcon[] VALUES = values();
      private static final int ICON_AREA = 16;
      private static final int ICON_TOP_LEFT = 5;
      final Component name;
      final GameType mode;
      private final ItemStack renderStack;

      private GameModeIcon(final Component param3, final GameType param4, final ItemStack param5) {
         this.name = $$0;
         this.mode = $$1;
         this.renderStack = $$2;
      }

      void drawIcon(GuiGraphics $$0, int $$1, int $$2) {
         $$0.renderItem(this.renderStack, $$1, $$2);
      }

      GameModeSwitcherScreen.GameModeIcon getNext() {
         return switch(this.ordinal()) {
            case 0 -> SURVIVAL;
            case 1 -> ADVENTURE;
            case 2 -> SPECTATOR;
            case 3 -> CREATIVE;
            default -> throw new MatchException(null, null);
         };
      }

      static GameModeSwitcherScreen.GameModeIcon getFromGameType(GameType $$0) {
         return switch($$0) {
            case SPECTATOR -> SPECTATOR;
            case SURVIVAL -> SURVIVAL;
            case CREATIVE -> CREATIVE;
            case ADVENTURE -> ADVENTURE;
            default -> throw new MatchException(null, null);
         };
      }
   }

   public static class GameModeSlot extends AbstractWidget {
      final GameModeSwitcherScreen.GameModeIcon icon;
      private boolean isSelected;

      public GameModeSlot(GameModeSwitcherScreen.GameModeIcon $$0, int $$1, int $$2) {
         super($$1, $$2, 26, 26, $$0.name);
         this.icon = $$0;
      }

      @Override
      public void renderWidget(GuiGraphics $$0, int $$1, int $$2, float $$3) {
         this.drawSlot($$0);
         if (this.isSelected) {
            this.drawSelection($$0);
         }

         this.icon.drawIcon($$0, this.getX() + 5, this.getY() + 5);
      }

      @Override
      public void updateWidgetNarration(NarrationElementOutput $$0) {
         this.defaultButtonNarrationText($$0);
      }

      @Override
      public boolean isHoveredOrFocused() {
         return super.isHoveredOrFocused() || this.isSelected;
      }

      public void setSelected(boolean $$0) {
         this.isSelected = $$0;
      }

      private void drawSlot(GuiGraphics $$0) {
         $$0.blitSprite(RenderPipelines.GUI_TEXTURED, GameModeSwitcherScreen.SLOT_SPRITE, this.getX(), this.getY(), 26, 26);
      }

      private void drawSelection(GuiGraphics $$0) {
         $$0.blitSprite(RenderPipelines.GUI_TEXTURED, GameModeSwitcherScreen.SELECTION_SPRITE, this.getX(), this.getY(), 26, 26);
      }
   }
}
