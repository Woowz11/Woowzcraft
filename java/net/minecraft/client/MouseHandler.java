package net.minecraft.client;

import com.mojang.blaze3d.Blaze3D;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import com.mojang.logging.LogUtils;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.CrashReportDetail;
import net.minecraft.ReportedException;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.InputQuirks;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.util.Mth;
import net.minecraft.util.SmoothDouble;
import net.minecraft.world.entity.player.Inventory;
import org.joml.Vector2i;
import org.lwjgl.glfw.GLFWDropCallback;
import org.slf4j.Logger;

public class MouseHandler {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final long DOUBLE_CLICK_THRESHOLD_MS = 250L;
   private final Minecraft minecraft;
   private boolean isLeftPressed;
   private boolean isMiddlePressed;
   private boolean isRightPressed;
   private double xpos;
   private double ypos;
   protected long lastClickTime;
   protected int lastClickButton;
   private int fakeRightMouse;
   @Nullable
   private MouseButtonInfo activeButton = null;
   private boolean ignoreFirstMove = true;
   private int clickDepth;
   private double mousePressedTime;
   private final SmoothDouble smoothTurnX = new SmoothDouble();
   private final SmoothDouble smoothTurnY = new SmoothDouble();
   private double accumulatedDX;
   private double accumulatedDY;
   private final ScrollWheelHandler scrollWheelHandler;
   private double lastHandleMovementTime = Double.MIN_VALUE;
   private boolean mouseGrabbed;

   public MouseHandler(Minecraft $$0) {
      this.minecraft = $$0;
      this.scrollWheelHandler = new ScrollWheelHandler();
   }

   private void onButton(long $$0, MouseButtonInfo $$1, int $$2) {
      Window $$3 = this.minecraft.getWindow();
      if ($$0 == $$3.handle()) {
         this.minecraft.getFramerateLimitTracker().onInputReceived();
         if (this.minecraft.screen != null) {
            this.minecraft.setLastInputType(InputType.MOUSE);
         }

         boolean $$4 = $$2 == 1;
         MouseButtonInfo $$5 = this.simulateRightClick($$1, $$4);
         if ($$4) {
            if (this.minecraft.options.touchscreen().get() && this.clickDepth++ > 0) {
               return;
            }

            this.activeButton = $$5;
            this.mousePressedTime = Blaze3D.getTime();
         } else if (this.activeButton != null) {
            if (this.minecraft.options.touchscreen().get() && --this.clickDepth > 0) {
               return;
            }

            this.activeButton = null;
         }

         if (this.minecraft.getOverlay() == null) {
            if (this.minecraft.screen == null) {
               if (!this.mouseGrabbed && $$4) {
                  this.grabMouse();
               }
            } else {
               double $$6 = this.getScaledXPos($$3);
               double $$7 = this.getScaledYPos($$3);
               Screen $$8 = this.minecraft.screen;
               MouseButtonEvent $$9 = new MouseButtonEvent($$6, $$7, $$5);
               if ($$4) {
                  $$8.afterMouseAction();

                  try {
                     long $$10 = Util.getMillis();
                     boolean $$11 = $$10 - this.lastClickTime < 250L && this.lastClickButton == $$9.button();
                     if ($$8.mouseClicked($$9, $$11)) {
                        this.lastClickTime = $$10;
                        this.lastClickButton = $$5.button();
                        return;
                     }
                  } catch (Throwable var18) {
                     CrashReport $$13 = CrashReport.forThrowable(var18, "mouseClicked event handler");
                     $$8.fillCrashDetails($$13);
                     CrashReportCategory $$14 = $$13.addCategory("Mouse");
                     this.fillMousePositionDetails($$14, $$3);
                     $$14.setDetail("Button", $$9.button());
                     throw new ReportedException($$13);
                  }
               } else {
                  try {
                     if ($$8.mouseReleased($$9)) {
                        return;
                     }
                  } catch (Throwable var17) {
                     CrashReport $$16 = CrashReport.forThrowable(var17, "mouseReleased event handler");
                     $$8.fillCrashDetails($$16);
                     CrashReportCategory $$17 = $$16.addCategory("Mouse");
                     this.fillMousePositionDetails($$17, $$3);
                     $$17.setDetail("Button", $$9.button());
                     throw new ReportedException($$16);
                  }
               }
            }
         }

         if (this.minecraft.screen == null && this.minecraft.getOverlay() == null) {
            if ($$5.button() == 0) {
               this.isLeftPressed = $$4;
            } else if ($$5.button() == 2) {
               this.isMiddlePressed = $$4;
            } else if ($$5.button() == 1) {
               this.isRightPressed = $$4;
            }

            InputConstants.Key $$18 = InputConstants.Type.MOUSE.getOrCreate($$5.button());
            KeyMapping.set($$18, $$4);
            if ($$4) {
               KeyMapping.click($$18);
            }
         }
      }
   }

   private MouseButtonInfo simulateRightClick(MouseButtonInfo $$0, boolean $$1) {
      if (InputQuirks.SIMULATE_RIGHT_CLICK_WITH_LONG_LEFT_CLICK && $$0.button() == 0) {
         if ($$1) {
            if (($$0.modifiers() & 2) == 2) {
               ++this.fakeRightMouse;
               return new MouseButtonInfo(1, $$0.modifiers());
            }
         } else if (this.fakeRightMouse > 0) {
            --this.fakeRightMouse;
            return new MouseButtonInfo(1, $$0.modifiers());
         }
      }

      return $$0;
   }

   public void fillMousePositionDetails(CrashReportCategory $$0, Window $$1) {
      $$0.setDetail(
         "Mouse location",
         (CrashReportDetail<String>)(() -> String.format(
               Locale.ROOT, "Scaled: (%f, %f). Absolute: (%f, %f)", getScaledXPos($$1, this.xpos), getScaledYPos($$1, this.ypos), this.xpos, this.ypos
            ))
      );
      $$0.setDetail(
         "Screen size",
         (CrashReportDetail<String>)(() -> String.format(
               Locale.ROOT,
               "Scaled: (%d, %d). Absolute: (%d, %d). Scale factor of %f",
               $$1.getGuiScaledWidth(),
               $$1.getGuiScaledHeight(),
               $$1.getWidth(),
               $$1.getHeight(),
               $$1.getGuiScale()
            ))
      );
   }

   private void onScroll(long $$0, double $$1, double $$2) {
      if ($$0 == this.minecraft.getWindow().handle()) {
         this.minecraft.getFramerateLimitTracker().onInputReceived();
         boolean $$3 = this.minecraft.options.discreteMouseScroll().get();
         double $$4 = this.minecraft.options.mouseWheelSensitivity().get();
         double $$5 = ($$3 ? Math.signum($$1) : $$1) * $$4;
         double $$6 = ($$3 ? Math.signum($$2) : $$2) * $$4;
         if (this.minecraft.getOverlay() == null) {
            if (this.minecraft.screen != null) {
               double $$7 = this.getScaledXPos(this.minecraft.getWindow());
               double $$8 = this.getScaledYPos(this.minecraft.getWindow());
               this.minecraft.screen.mouseScrolled($$7, $$8, $$5, $$6);
               this.minecraft.screen.afterMouseAction();
            } else if (this.minecraft.player != null) {
               Vector2i $$9 = this.scrollWheelHandler.onMouseScroll($$5, $$6);
               if ($$9.x == 0 && $$9.y == 0) {
                  return;
               }

               int $$10 = $$9.y == 0 ? -$$9.x : $$9.y;
               if (this.minecraft.player.isSpectator()) {
                  if (this.minecraft.gui.getSpectatorGui().isMenuActive()) {
                     this.minecraft.gui.getSpectatorGui().onMouseScrolled(-$$10);
                  } else {
                     float $$11 = Mth.clamp(this.minecraft.player.getAbilities().getFlyingSpeed() + (float)$$9.y * 0.005F, 0.0F, 0.2F);
                     this.minecraft.player.getAbilities().setFlyingSpeed($$11);
                  }
               } else {
                  Inventory $$12 = this.minecraft.player.getInventory();
                  $$12.setSelectedSlot(ScrollWheelHandler.getNextScrollWheelSelection((double)$$10, $$12.getSelectedSlot(), Inventory.getSelectionSize()));
               }
            }
         }
      }
   }

   private void onDrop(long $$0, List<Path> $$1, int $$2) {
      this.minecraft.getFramerateLimitTracker().onInputReceived();
      if (this.minecraft.screen != null) {
         this.minecraft.screen.onFilesDrop($$1);
      }

      if ($$2 > 0) {
         SystemToast.onFileDropFailure(this.minecraft, $$2);
      }
   }

   public void setup(Window $$0) {
      InputConstants.setupMouseCallbacks($$0, ($$0x, $$1, $$2) -> this.minecraft.execute(() -> this.onMove($$0x, $$1, $$2)), ($$0x, $$1, $$2, $$3) -> {
         MouseButtonInfo $$4 = new MouseButtonInfo($$1, $$3);
         this.minecraft.execute(() -> this.onButton($$0x, $$4, $$2));
      }, ($$0x, $$1, $$2) -> this.minecraft.execute(() -> this.onScroll($$0x, $$1, $$2)), ($$0x, $$1, $$2) -> {
         List<Path> $$3 = new ArrayList($$1);
         int $$4 = 0;

         for(int $$5 = 0; $$5 < $$1; ++$$5) {
            String $$6 = GLFWDropCallback.getName($$2, $$5);

            try {
               $$3.add(Paths.get($$6));
            } catch (InvalidPathException var11) {
               ++$$4;
               LOGGER.error("Failed to parse path '{}'", $$6, var11);
            }
         }

         if (!$$3.isEmpty()) {
            this.minecraft.execute(() -> this.onDrop($$0x, $$3, $$4));
         }
      });
   }

   private void onMove(long $$0, double $$1, double $$2) {
      if ($$0 == this.minecraft.getWindow().handle()) {
         if (this.ignoreFirstMove) {
            this.xpos = $$1;
            this.ypos = $$2;
            this.ignoreFirstMove = false;
         } else {
            if (this.minecraft.isWindowActive()) {
               this.accumulatedDX += $$1 - this.xpos;
               this.accumulatedDY += $$2 - this.ypos;
            }

            this.xpos = $$1;
            this.ypos = $$2;
         }
      }
   }

   public void handleAccumulatedMovement() {
      double $$0 = Blaze3D.getTime();
      double $$1 = $$0 - this.lastHandleMovementTime;
      this.lastHandleMovementTime = $$0;
      if (this.minecraft.isWindowActive()) {
         Screen $$2 = this.minecraft.screen;
         boolean $$3 = this.accumulatedDX != 0.0 || this.accumulatedDY != 0.0;
         if ($$3) {
            this.minecraft.getFramerateLimitTracker().onInputReceived();
         }

         if ($$2 != null && this.minecraft.getOverlay() == null && $$3) {
            Window $$4 = this.minecraft.getWindow();
            double $$5 = this.getScaledXPos($$4);
            double $$6 = this.getScaledYPos($$4);

            try {
               $$2.mouseMoved($$5, $$6);
            } catch (Throwable var20) {
               CrashReport $$8 = CrashReport.forThrowable(var20, "mouseMoved event handler");
               $$2.fillCrashDetails($$8);
               CrashReportCategory $$9 = $$8.addCategory("Mouse");
               this.fillMousePositionDetails($$9, $$4);
               throw new ReportedException($$8);
            }

            if (this.activeButton != null && this.mousePressedTime > 0.0) {
               double $$10 = getScaledXPos($$4, this.accumulatedDX);
               double $$11 = getScaledYPos($$4, this.accumulatedDY);

               try {
                  $$2.mouseDragged(new MouseButtonEvent($$5, $$6, this.activeButton), $$10, $$11);
               } catch (Throwable var19) {
                  CrashReport $$13 = CrashReport.forThrowable(var19, "mouseDragged event handler");
                  $$2.fillCrashDetails($$13);
                  CrashReportCategory $$14 = $$13.addCategory("Mouse");
                  this.fillMousePositionDetails($$14, $$4);
                  throw new ReportedException($$13);
               }
            }

            $$2.afterMouseMove();
         }

         if (this.isMouseGrabbed() && this.minecraft.player != null) {
            this.turnPlayer($$1);
         }
      }

      this.accumulatedDX = 0.0;
      this.accumulatedDY = 0.0;
   }

   public static double getScaledXPos(Window $$0, double $$1) {
      return $$1 * (double)$$0.getGuiScaledWidth() / (double)$$0.getScreenWidth();
   }

   public double getScaledXPos(Window $$0) {
      return getScaledXPos($$0, this.xpos);
   }

   public static double getScaledYPos(Window $$0, double $$1) {
      return $$1 * (double)$$0.getGuiScaledHeight() / (double)$$0.getScreenHeight();
   }

   public double getScaledYPos(Window $$0) {
      return getScaledYPos($$0, this.ypos);
   }

   private void turnPlayer(double $$0) {
      double $$1 = this.minecraft.options.sensitivity().get() * 0.6F + 0.2F;
      double $$2 = $$1 * $$1 * $$1;
      double $$3 = $$2 * 8.0;
      double $$6;
      double $$7;
      if (this.minecraft.options.smoothCamera) {
         double $$4 = this.smoothTurnX.getNewDeltaValue(this.accumulatedDX * $$3, $$0 * $$3);
         double $$5 = this.smoothTurnY.getNewDeltaValue(this.accumulatedDY * $$3, $$0 * $$3);
         $$6 = $$4;
         $$7 = $$5;
      } else if (this.minecraft.options.getCameraType().isFirstPerson() && this.minecraft.player.isScoping()) {
         this.smoothTurnX.reset();
         this.smoothTurnY.reset();
         $$6 = this.accumulatedDX * $$2;
         $$7 = this.accumulatedDY * $$2;
      } else {
         this.smoothTurnX.reset();
         this.smoothTurnY.reset();
         $$6 = this.accumulatedDX * $$3;
         $$7 = this.accumulatedDY * $$3;
      }

      this.minecraft.getTutorial().onMouse($$6, $$7);
      if (this.minecraft.player != null) {
         this.minecraft.player.turn(this.minecraft.options.invertMouseX().get() ? -$$6 : $$6, this.minecraft.options.invertMouseY().get() ? -$$7 : $$7);
      }
   }

   public boolean isLeftPressed() {
      return this.isLeftPressed;
   }

   public boolean isMiddlePressed() {
      return this.isMiddlePressed;
   }

   public boolean isRightPressed() {
      return this.isRightPressed;
   }

   public double xpos() {
      return this.xpos;
   }

   public double ypos() {
      return this.ypos;
   }

   public void setIgnoreFirstMove() {
      this.ignoreFirstMove = true;
   }

   public boolean isMouseGrabbed() {
      return this.mouseGrabbed;
   }

   public void grabMouse() {
      if (this.minecraft.isWindowActive()) {
         if (!this.mouseGrabbed) {
            if (InputQuirks.RESTORE_KEY_STATE_AFTER_MOUSE_GRAB) {
               KeyMapping.setAll();
            }

            this.mouseGrabbed = true;
            this.xpos = (double)(this.minecraft.getWindow().getScreenWidth() / 2);
            this.ypos = (double)(this.minecraft.getWindow().getScreenHeight() / 2);
            InputConstants.grabOrReleaseMouse(this.minecraft.getWindow(), 212995, this.xpos, this.ypos);
            this.minecraft.setScreen(null);
            this.minecraft.missTime = 10000;
            this.ignoreFirstMove = true;
         }
      }
   }

   public void releaseMouse() {
      if (this.mouseGrabbed) {
         this.mouseGrabbed = false;
         this.xpos = (double)(this.minecraft.getWindow().getScreenWidth() / 2);
         this.ypos = (double)(this.minecraft.getWindow().getScreenHeight() / 2);
         InputConstants.grabOrReleaseMouse(this.minecraft.getWindow(), 212993, this.xpos, this.ypos);
      }
   }

   public void cursorEntered() {
      this.ignoreFirstMove = true;
   }

   public void drawDebugMouseInfo(Font $$0, GuiGraphics $$1) {
      Window $$2 = this.minecraft.getWindow();
      double $$3 = this.getScaledXPos($$2);
      double $$4 = this.getScaledYPos($$2) - 8.0;
      String $$5 = String.format(Locale.ROOT, "%.0f,%.0f", $$3, $$4);
      $$1.drawString($$0, $$5, (int)$$3, (int)$$4, -1);
   }
}
