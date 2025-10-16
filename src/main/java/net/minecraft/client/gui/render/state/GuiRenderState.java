package net.minecraft.client.gui.render.state;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.render.state.pip.PictureInPictureRenderState;
import net.minecraft.client.renderer.RenderPipelines;
import org.joml.Matrix3x2f;

public class GuiRenderState {
   private static final int DEBUG_RECTANGLE_COLOR = 2000962815;
   private final List<GuiRenderState.Node> strata = new ArrayList();
   private int firstStratumAfterBlur = Integer.MAX_VALUE;
   private GuiRenderState.Node current;
   private final Set<Object> itemModelIdentities = new HashSet();
   @Nullable
   private ScreenRectangle lastElementBounds;

   public GuiRenderState() {
      this.nextStratum();
   }

   public void nextStratum() {
      this.current = new GuiRenderState.Node(null);
      this.strata.add(this.current);
   }

   public void blurBeforeThisStratum() {
      if (this.firstStratumAfterBlur != Integer.MAX_VALUE) {
         throw new IllegalStateException("Can only blur once per frame");
      } else {
         this.firstStratumAfterBlur = this.strata.size() - 1;
      }
   }

   public void up() {
      if (this.current.up == null) {
         this.current.up = new GuiRenderState.Node(this.current);
      }

      this.current = this.current.up;
   }

   public void submitItem(GuiItemRenderState $$0) {
      if (this.findAppropriateNode($$0)) {
         this.itemModelIdentities.add($$0.itemStackRenderState().getModelIdentity());
         this.current.submitItem($$0);
         this.sumbitDebugRectangleIfEnabled($$0.bounds());
      }
   }

   public void submitText(GuiTextRenderState $$0) {
      if (this.findAppropriateNode($$0)) {
         this.current.submitText($$0);
         this.sumbitDebugRectangleIfEnabled($$0.bounds());
      }
   }

   public void submitPicturesInPictureState(PictureInPictureRenderState $$0) {
      if (this.findAppropriateNode($$0)) {
         this.current.submitPicturesInPictureState($$0);
         this.sumbitDebugRectangleIfEnabled($$0.bounds());
      }
   }

   public void submitGuiElement(GuiElementRenderState $$0) {
      if (this.findAppropriateNode($$0)) {
         this.current.submitGuiElement($$0);
         this.sumbitDebugRectangleIfEnabled($$0.bounds());
      }
   }

   private void sumbitDebugRectangleIfEnabled(@Nullable ScreenRectangle $$0) {
      if (SharedConstants.DEBUG_RENDER_UI_LAYERING_RECTANGLES && $$0 != null) {
         this.up();
         this.current
            .submitGuiElement(
               new ColoredRectangleRenderState(
                  RenderPipelines.GUI, TextureSetup.noTexture(), new Matrix3x2f(), 0, 0, 10000, 10000, 2000962815, 2000962815, $$0
               )
            );
      }
   }

   private boolean findAppropriateNode(ScreenArea $$0) {
      ScreenRectangle $$1 = $$0.bounds();
      if ($$1 == null) {
         return false;
      } else {
         if (this.lastElementBounds != null && this.lastElementBounds.encompasses($$1)) {
            this.up();
         } else {
            this.navigateToAboveHighestElementWithIntersectingBounds($$1);
         }

         this.lastElementBounds = $$1;
         return true;
      }
   }

   private void navigateToAboveHighestElementWithIntersectingBounds(ScreenRectangle $$0) {
      GuiRenderState.Node $$1 = (GuiRenderState.Node)this.strata.getLast();

      while($$1.up != null) {
         $$1 = $$1.up;
      }

      boolean $$2 = false;

      while(!$$2) {
         $$2 = this.hasIntersection($$0, $$1.elementStates)
            || this.hasIntersection($$0, $$1.itemStates)
            || this.hasIntersection($$0, $$1.textStates)
            || this.hasIntersection($$0, $$1.picturesInPictureStates);
         if ($$1.parent == null) {
            break;
         }

         if (!$$2) {
            $$1 = $$1.parent;
         }
      }

      this.current = $$1;
      if ($$2) {
         this.up();
      }
   }

   private boolean hasIntersection(ScreenRectangle $$0, @Nullable List<? extends ScreenArea> $$1) {
      if ($$1 != null) {
         for(ScreenArea $$2 : $$1) {
            ScreenRectangle $$3 = $$2.bounds();
            if ($$3 != null && $$3.intersects($$0)) {
               return true;
            }
         }
      }

      return false;
   }

   public void submitBlitToCurrentLayer(BlitRenderState $$0) {
      this.current.submitGuiElement($$0);
   }

   public void submitGlyphToCurrentLayer(GuiElementRenderState $$0) {
      this.current.submitGlyph($$0);
   }

   public Set<Object> getItemModelIdentities() {
      return this.itemModelIdentities;
   }

   public void forEachElement(Consumer<GuiElementRenderState> $$0, GuiRenderState.TraverseRange $$1) {
      this.traverse($$1x -> {
         if ($$1x.elementStates != null || $$1x.glyphStates != null) {
            if ($$1x.elementStates != null) {
               for(GuiElementRenderState $$2 : $$1x.elementStates) {
                  $$0.accept($$2);
               }
            }

            if ($$1x.glyphStates != null) {
               for(GuiElementRenderState $$3 : $$1x.glyphStates) {
                  $$0.accept($$3);
               }
            }
         }
      }, $$1);
   }

   public void forEachItem(Consumer<GuiItemRenderState> $$0) {
      GuiRenderState.Node $$1 = this.current;
      this.traverse($$1x -> {
         if ($$1x.itemStates != null) {
            this.current = $$1x;

            for(GuiItemRenderState $$2 : $$1x.itemStates) {
               $$0.accept($$2);
            }
         }
      }, GuiRenderState.TraverseRange.ALL);
      this.current = $$1;
   }

   public void forEachText(Consumer<GuiTextRenderState> $$0) {
      GuiRenderState.Node $$1 = this.current;
      this.traverse($$1x -> {
         if ($$1x.textStates != null) {
            for(GuiTextRenderState $$2 : $$1x.textStates) {
               this.current = $$1x;
               $$0.accept($$2);
            }
         }
      }, GuiRenderState.TraverseRange.ALL);
      this.current = $$1;
   }

   public void forEachPictureInPicture(Consumer<PictureInPictureRenderState> $$0) {
      GuiRenderState.Node $$1 = this.current;
      this.traverse($$1x -> {
         if ($$1x.picturesInPictureStates != null) {
            this.current = $$1x;

            for(PictureInPictureRenderState $$2 : $$1x.picturesInPictureStates) {
               $$0.accept($$2);
            }
         }
      }, GuiRenderState.TraverseRange.ALL);
      this.current = $$1;
   }

   public void sortElements(Comparator<GuiElementRenderState> $$0) {
      this.traverse($$1 -> {
         if ($$1.elementStates != null) {
            if (SharedConstants.DEBUG_SHUFFLE_UI_RENDERING_ORDER) {
               Collections.shuffle($$1.elementStates);
            }

            $$1.elementStates.sort($$0);
         }
      }, GuiRenderState.TraverseRange.ALL);
   }

   private void traverse(Consumer<GuiRenderState.Node> $$0, GuiRenderState.TraverseRange $$1) {
      int $$2 = 0;
      int $$3 = this.strata.size();
      if ($$1 == GuiRenderState.TraverseRange.BEFORE_BLUR) {
         $$3 = Math.min(this.firstStratumAfterBlur, this.strata.size());
      } else if ($$1 == GuiRenderState.TraverseRange.AFTER_BLUR) {
         $$2 = this.firstStratumAfterBlur;
      }

      for(int $$4 = $$2; $$4 < $$3; ++$$4) {
         GuiRenderState.Node $$5 = (GuiRenderState.Node)this.strata.get($$4);
         this.traverse($$5, $$0);
      }
   }

   private void traverse(GuiRenderState.Node $$0, Consumer<GuiRenderState.Node> $$1) {
      $$1.accept($$0);
      if ($$0.up != null) {
         this.traverse($$0.up, $$1);
      }
   }

   public void reset() {
      this.itemModelIdentities.clear();
      this.strata.clear();
      this.firstStratumAfterBlur = Integer.MAX_VALUE;
      this.nextStratum();
   }

   static class Node {
      @Nullable
      public final GuiRenderState.Node parent;
      @Nullable
      public GuiRenderState.Node up;
      @Nullable
      public List<GuiElementRenderState> elementStates;
      @Nullable
      public List<GuiElementRenderState> glyphStates;
      @Nullable
      public List<GuiItemRenderState> itemStates;
      @Nullable
      public List<GuiTextRenderState> textStates;
      @Nullable
      public List<PictureInPictureRenderState> picturesInPictureStates;

      Node(@Nullable GuiRenderState.Node $$0) {
         this.parent = $$0;
      }

      public void submitItem(GuiItemRenderState $$0) {
         if (this.itemStates == null) {
            this.itemStates = new ArrayList();
         }

         this.itemStates.add($$0);
      }

      public void submitText(GuiTextRenderState $$0) {
         if (this.textStates == null) {
            this.textStates = new ArrayList();
         }

         this.textStates.add($$0);
      }

      public void submitPicturesInPictureState(PictureInPictureRenderState $$0) {
         if (this.picturesInPictureStates == null) {
            this.picturesInPictureStates = new ArrayList();
         }

         this.picturesInPictureStates.add($$0);
      }

      public void submitGuiElement(GuiElementRenderState $$0) {
         if (this.elementStates == null) {
            this.elementStates = new ArrayList();
         }

         this.elementStates.add($$0);
      }

      public void submitGlyph(GuiElementRenderState $$0) {
         if (this.glyphStates == null) {
            this.glyphStates = new ArrayList();
         }

         this.glyphStates.add($$0);
      }
   }

   public static enum TraverseRange {
      ALL,
      BEFORE_BLUR,
      AFTER_BLUR;
   }
}
