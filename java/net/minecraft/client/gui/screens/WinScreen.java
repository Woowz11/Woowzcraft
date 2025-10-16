package net.minecraft.client.gui.screens;

import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.LogoRenderer;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.blockentity.AbstractEndPortalRenderer;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.Musics;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.RandomSource;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;

public class WinScreen extends Screen {
   private static final ResourceLocation VIGNETTE_LOCATION = ResourceLocation.withDefaultNamespace("textures/misc/credits_vignette.png");
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Component SECTION_HEADING = Component.literal("============").withStyle(ChatFormatting.WHITE);
   private static final String NAME_PREFIX = "           ";
   private static final String OBFUSCATE_TOKEN = "" + ChatFormatting.WHITE + ChatFormatting.OBFUSCATED + ChatFormatting.GREEN + ChatFormatting.AQUA;
   private static final float SPEEDUP_FACTOR = 5.0F;
   private static final float SPEEDUP_FACTOR_FAST = 15.0F;
   private static final ResourceLocation END_POEM_LOCATION = ResourceLocation.withDefaultNamespace("texts/end.txt");
   private static final ResourceLocation CREDITS_LOCATION = ResourceLocation.withDefaultNamespace("texts/credits.json");
   private static final ResourceLocation POSTCREDITS_LOCATION = ResourceLocation.withDefaultNamespace("texts/postcredits.txt");
   private final boolean poem;
   private final Runnable onFinished;
   private float scroll;
   private List<FormattedCharSequence> lines;
   private List<Component> narratorComponents;
   private IntSet centeredLines;
   private int totalScrollLength;
   private boolean speedupActive;
   private final IntSet speedupModifiers = new IntOpenHashSet();
   private float scrollSpeed;
   private final float unmodifiedScrollSpeed;
   private int direction;
   private final LogoRenderer logoRenderer = new LogoRenderer(false);

   public WinScreen(boolean $$0, Runnable $$1) {
      super(GameNarrator.NO_TITLE);
      this.poem = $$0;
      this.onFinished = $$1;
      if (!$$0) {
         this.unmodifiedScrollSpeed = 0.75F;
      } else {
         this.unmodifiedScrollSpeed = 0.5F;
      }

      this.direction = 1;
      this.scrollSpeed = this.unmodifiedScrollSpeed;
   }

   private float calculateScrollSpeed() {
      return this.speedupActive
         ? this.unmodifiedScrollSpeed * (5.0F + (float)this.speedupModifiers.size() * 15.0F) * (float)this.direction
         : this.unmodifiedScrollSpeed * (float)this.direction;
   }

   @Override
   public void tick() {
      this.minecraft.getMusicManager().tick();
      this.minecraft.getSoundManager().tick(false);
      float $$0 = (float)(this.totalScrollLength + this.height + this.height + 24);
      if (this.scroll > $$0) {
         this.respawn();
      }
   }

   @Override
   public boolean keyPressed(KeyEvent $$0) {
      if ($$0.isUp()) {
         this.direction = -1;
      } else if ($$0.key() == 341 || $$0.key() == 345) {
         this.speedupModifiers.add($$0.key());
      } else if ($$0.key() == 32) {
         this.speedupActive = true;
      }

      this.scrollSpeed = this.calculateScrollSpeed();
      return super.keyPressed($$0);
   }

   @Override
   public boolean keyReleased(KeyEvent $$0) {
      if ($$0.isUp()) {
         this.direction = 1;
      }

      if ($$0.key() == 32) {
         this.speedupActive = false;
      } else if ($$0.key() == 341 || $$0.key() == 345) {
         this.speedupModifiers.remove($$0.key());
      }

      this.scrollSpeed = this.calculateScrollSpeed();
      return super.keyReleased($$0);
   }

   @Override
   public void onClose() {
      this.respawn();
   }

   private void respawn() {
      this.onFinished.run();
   }

   @Override
   protected void init() {
      if (this.lines == null) {
         this.lines = Lists.<FormattedCharSequence>newArrayList();
         this.narratorComponents = Lists.<Component>newArrayList();
         this.centeredLines = new IntOpenHashSet();
         if (this.poem) {
            this.wrapCreditsIO(END_POEM_LOCATION, this::addPoemFile);
         }

         this.wrapCreditsIO(CREDITS_LOCATION, this::addCreditsFile);
         if (this.poem) {
            this.wrapCreditsIO(POSTCREDITS_LOCATION, this::addPoemFile);
         }

         this.totalScrollLength = this.lines.size() * 12;
      }
   }

   @Override
   public Component getNarrationMessage() {
      return CommonComponents.joinForNarration((Component[])this.narratorComponents.toArray($$0 -> new Component[$$0]));
   }

   private void wrapCreditsIO(ResourceLocation $$0, WinScreen.CreditsReader $$1) {
      try {
         Reader $$2 = this.minecraft.getResourceManager().openAsReader($$0);

         try {
            $$1.read($$2);
         } catch (Throwable var7) {
            if ($$2 != null) {
               try {
                  $$2.close();
               } catch (Throwable var6) {
                  var7.addSuppressed(var6);
               }
            }

            throw var7;
         }

         if ($$2 != null) {
            $$2.close();
         }
      } catch (Exception var8) {
         LOGGER.error("Couldn't load credits from file {}", $$0, var8);
      }
   }

   private void addPoemFile(Reader $$0) throws IOException {
      BufferedReader $$1 = new BufferedReader($$0);
      RandomSource $$2 = RandomSource.create(8124371L);

      String $$3;
      while(($$3 = $$1.readLine()) != null) {
         int $$4;
         String $$5;
         String $$6;
         for($$3 = $$3.replaceAll("PLAYERNAME", this.minecraft.getUser().getName());
            ($$4 = $$3.indexOf(OBFUSCATE_TOKEN)) != -1;
            $$3 = $$5 + ChatFormatting.WHITE + ChatFormatting.OBFUSCATED + "XXXXXXXX".substring(0, $$2.nextInt(4) + 3) + $$6
         ) {
            $$5 = $$3.substring(0, $$4);
            $$6 = $$3.substring($$4 + OBFUSCATE_TOKEN.length());
         }

         this.addPoemLines($$3);
         this.addEmptyLine();
      }

      for(int $$7 = 0; $$7 < 8; ++$$7) {
         this.addEmptyLine();
      }
   }

   private void addCreditsFile(Reader $$0) {
      for(JsonElement $$2 : GsonHelper.parseArray($$0)) {
         JsonObject $$3 = $$2.getAsJsonObject();
         String $$4 = $$3.get("section").getAsString();
         this.addCreditsLine(SECTION_HEADING, true, false);
         this.addCreditsLine(Component.literal($$4).withStyle(ChatFormatting.YELLOW), true, true);
         this.addCreditsLine(SECTION_HEADING, true, false);
         this.addEmptyLine();
         this.addEmptyLine();

         for(JsonElement $$6 : $$3.getAsJsonArray("disciplines")) {
            JsonObject $$7 = $$6.getAsJsonObject();
            String $$8 = $$7.get("discipline").getAsString();
            if (StringUtils.isNotEmpty($$8)) {
               this.addCreditsLine(Component.literal($$8).withStyle(ChatFormatting.YELLOW), true, true);
               this.addEmptyLine();
               this.addEmptyLine();
            }

            for(JsonElement $$10 : $$7.getAsJsonArray("titles")) {
               JsonObject $$11 = $$10.getAsJsonObject();
               String $$12 = $$11.get("title").getAsString();
               JsonArray $$13 = $$11.getAsJsonArray("names");
               this.addCreditsLine(Component.literal($$12).withStyle(ChatFormatting.GRAY), false, true);

               for(JsonElement $$14 : $$13) {
                  String $$15 = $$14.getAsString();
                  this.addCreditsLine(Component.literal("           ").append($$15).withStyle(ChatFormatting.WHITE), false, true);
               }

               this.addEmptyLine();
               this.addEmptyLine();
            }
         }
      }
   }

   private void addEmptyLine() {
      this.lines.add(FormattedCharSequence.EMPTY);
      this.narratorComponents.add(CommonComponents.EMPTY);
   }

   private void addPoemLines(String $$0) {
      Component $$1 = Component.literal($$0);
      this.lines.addAll(this.minecraft.font.split($$1, 256));
      this.narratorComponents.add($$1);
   }

   private void addCreditsLine(Component $$0, boolean $$1, boolean $$2) {
      if ($$1) {
         this.centeredLines.add(this.lines.size());
      }

      this.lines.add($$0.getVisualOrderText());
      if ($$2) {
         this.narratorComponents.add($$0);
      }
   }

   @Override
   public void render(GuiGraphics $$0, int $$1, int $$2, float $$3) {
      super.render($$0, $$1, $$2, $$3);
      this.renderVignette($$0);
      this.scroll = Math.max(0.0F, this.scroll + $$3 * this.scrollSpeed);
      int $$4 = this.width / 2 - 128;
      int $$5 = this.height + 50;
      float $$6 = -this.scroll;
      $$0.pose().pushMatrix();
      $$0.pose().translate(0.0F, $$6);
      $$0.nextStratum();
      this.logoRenderer.renderLogo($$0, this.width, 1.0F, $$5);
      int $$7 = $$5 + 100;

      for(int $$8 = 0; $$8 < this.lines.size(); ++$$8) {
         if ($$8 == this.lines.size() - 1) {
            float $$9 = (float)$$7 + $$6 - (float)(this.height / 2 - 6);
            if ($$9 < 0.0F) {
               $$0.pose().translate(0.0F, -$$9);
            }
         }

         if ((float)$$7 + $$6 + 12.0F + 8.0F > 0.0F && (float)$$7 + $$6 < (float)this.height) {
            FormattedCharSequence $$10 = (FormattedCharSequence)this.lines.get($$8);
            if (this.centeredLines.contains($$8)) {
               $$0.drawCenteredString(this.font, $$10, $$4 + 128, $$7, -1);
            } else {
               $$0.drawString(this.font, $$10, $$4, $$7, -1);
            }
         }

         $$7 += 12;
      }

      $$0.pose().popMatrix();
   }

   private void renderVignette(GuiGraphics $$0) {
      $$0.blit(RenderPipelines.VIGNETTE, VIGNETTE_LOCATION, 0, 0, 0.0F, 0.0F, this.width, this.height, this.width, this.height);
   }

   @Override
   public void renderBackground(GuiGraphics $$0, int $$1, int $$2, float $$3) {
      if (this.poem) {
         TextureManager $$4 = Minecraft.getInstance().getTextureManager();
         TextureSetup $$5 = TextureSetup.doubleTexture(
            $$4.getTexture(AbstractEndPortalRenderer.END_SKY_LOCATION).getTextureView(),
            $$4.getTexture(AbstractEndPortalRenderer.END_PORTAL_LOCATION).getTextureView()
         );
         $$0.fill(RenderPipelines.END_PORTAL, $$5, 0, 0, this.width, this.height);
      } else {
         super.renderBackground($$0, $$1, $$2, $$3);
      }
   }

   @Override
   protected void renderMenuBackground(GuiGraphics $$0, int $$1, int $$2, int $$3, int $$4) {
      float $$5 = this.scroll * 0.5F;
      Screen.renderMenuBackgroundTexture($$0, Screen.MENU_BACKGROUND, 0, 0, 0.0F, $$5, $$3, $$4);
   }

   @Override
   public boolean isPauseScreen() {
      return !this.poem;
   }

   @Override
   public boolean isAllowedInPortal() {
      return true;
   }

   @Override
   public void removed() {
      this.minecraft.getMusicManager().stopPlaying(Musics.CREDITS);
   }

   @Override
   public Music getBackgroundMusic() {
      return Musics.CREDITS;
   }

   @FunctionalInterface
   interface CreditsReader {
      void read(Reader var1) throws IOException;
   }
}
