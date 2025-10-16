package net.minecraft.client.renderer.block.model;

import com.mojang.math.Quadrant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.QuadCollection;
import net.minecraft.client.resources.model.SpriteGetter;
import net.minecraft.client.resources.model.UnbakedGeometry;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import org.joml.Vector3f;

public class ItemModelGenerator implements UnbakedModel {
   public static final ResourceLocation GENERATED_ITEM_MODEL_ID = ResourceLocation.withDefaultNamespace("builtin/generated");
   public static final List<String> LAYERS = List.of("layer0", "layer1", "layer2", "layer3", "layer4");
   private static final float MIN_Z = 7.5F;
   private static final float MAX_Z = 8.5F;
   private static final TextureSlots.Data TEXTURE_SLOTS = new TextureSlots.Data.Builder().addReference("particle", "layer0").build();
   private static final BlockElementFace.UVs SOUTH_FACE_UVS = new BlockElementFace.UVs(0.0F, 0.0F, 16.0F, 16.0F);
   private static final BlockElementFace.UVs NORTH_FACE_UVS = new BlockElementFace.UVs(16.0F, 0.0F, 0.0F, 16.0F);

   @Override
   public TextureSlots.Data textureSlots() {
      return TEXTURE_SLOTS;
   }

   @Override
   public UnbakedGeometry geometry() {
      return ItemModelGenerator::bake;
   }

   @Nullable
   @Override
   public UnbakedModel.GuiLight guiLight() {
      return UnbakedModel.GuiLight.FRONT;
   }

   private static QuadCollection bake(TextureSlots $$0, ModelBaker $$1, ModelState $$2, ModelDebugName $$3) {
      return bake($$0, $$1.sprites(), $$2, $$3);
   }

   private static QuadCollection bake(TextureSlots $$0, SpriteGetter $$1, ModelState $$2, ModelDebugName $$3) {
      List<BlockElement> $$4 = new ArrayList();

      for(int $$5 = 0; $$5 < LAYERS.size(); ++$$5) {
         String $$6 = (String)LAYERS.get($$5);
         Material $$7 = $$0.getMaterial($$6);
         if ($$7 == null) {
            break;
         }

         SpriteContents $$8 = $$1.get($$7, $$3).contents();
         $$4.addAll(processFrames($$5, $$6, $$8));
      }

      return SimpleUnbakedGeometry.bake($$4, $$0, $$1, $$2, $$3);
   }

   private static List<BlockElement> processFrames(int $$0, String $$1, SpriteContents $$2) {
      Map<Direction, BlockElementFace> $$3 = Map.of(
         Direction.SOUTH,
         new BlockElementFace(null, $$0, $$1, SOUTH_FACE_UVS, Quadrant.R0),
         Direction.NORTH,
         new BlockElementFace(null, $$0, $$1, NORTH_FACE_UVS, Quadrant.R0)
      );
      List<BlockElement> $$4 = new ArrayList();
      $$4.add(new BlockElement(new Vector3f(0.0F, 0.0F, 7.5F), new Vector3f(16.0F, 16.0F, 8.5F), $$3));
      $$4.addAll(createSideElements($$2, $$1, $$0));
      return $$4;
   }

   private static List<BlockElement> createSideElements(SpriteContents $$0, String $$1, int $$2) {
      float $$3 = (float)$$0.width();
      float $$4 = (float)$$0.height();
      List<BlockElement> $$5 = new ArrayList();

      for(ItemModelGenerator.Span $$6 : getSpans($$0)) {
         float $$7 = 0.0F;
         float $$8 = 0.0F;
         float $$9 = 0.0F;
         float $$10 = 0.0F;
         float $$11 = 0.0F;
         float $$12 = 0.0F;
         float $$13 = 0.0F;
         float $$14 = 0.0F;
         float $$15 = 16.0F / $$3;
         float $$16 = 16.0F / $$4;
         float $$17 = (float)$$6.getMin();
         float $$18 = (float)$$6.getMax();
         float $$19 = (float)$$6.getAnchor();
         ItemModelGenerator.SpanFacing $$20 = $$6.getFacing();
         switch($$20.ordinal()) {
            case 0:
               $$11 = $$17;
               $$7 = $$17;
               $$9 = $$12 = $$18 + 1.0F;
               $$13 = $$19;
               $$8 = $$19;
               $$10 = $$19;
               $$14 = $$19 + 1.0F;
               break;
            case 1:
               $$13 = $$19;
               $$14 = $$19 + 1.0F;
               $$11 = $$17;
               $$7 = $$17;
               $$9 = $$12 = $$18 + 1.0F;
               $$8 = $$19 + 1.0F;
               $$10 = $$19 + 1.0F;
               break;
            case 2:
               $$11 = $$19;
               $$7 = $$19;
               $$9 = $$19;
               $$12 = $$19 + 1.0F;
               $$14 = $$17;
               $$8 = $$17;
               $$10 = $$13 = $$18 + 1.0F;
               break;
            case 3:
               $$11 = $$19;
               $$12 = $$19 + 1.0F;
               $$7 = $$19 + 1.0F;
               $$9 = $$19 + 1.0F;
               $$14 = $$17;
               $$8 = $$17;
               $$10 = $$13 = $$18 + 1.0F;
         }

         $$7 *= $$15;
         $$9 *= $$15;
         $$8 *= $$16;
         $$10 *= $$16;
         $$8 = 16.0F - $$8;
         $$10 = 16.0F - $$10;
         $$11 *= $$15;
         $$12 *= $$15;
         $$13 *= $$16;
         $$14 *= $$16;
         Map<Direction, BlockElementFace> $$21 = Map.of(
            $$20.getDirection(), new BlockElementFace(null, $$2, $$1, new BlockElementFace.UVs($$11, $$13, $$12, $$14), Quadrant.R0)
         );
         switch($$20.ordinal()) {
            case 0:
               $$5.add(new BlockElement(new Vector3f($$7, $$8, 7.5F), new Vector3f($$9, $$8, 8.5F), $$21));
               break;
            case 1:
               $$5.add(new BlockElement(new Vector3f($$7, $$10, 7.5F), new Vector3f($$9, $$10, 8.5F), $$21));
               break;
            case 2:
               $$5.add(new BlockElement(new Vector3f($$7, $$8, 7.5F), new Vector3f($$7, $$10, 8.5F), $$21));
               break;
            case 3:
               $$5.add(new BlockElement(new Vector3f($$9, $$8, 7.5F), new Vector3f($$9, $$10, 8.5F), $$21));
         }
      }

      return $$5;
   }

   private static List<ItemModelGenerator.Span> getSpans(SpriteContents $$0) {
      int $$1 = $$0.width();
      int $$2 = $$0.height();
      List<ItemModelGenerator.Span> $$3 = new ArrayList();
      $$0.getUniqueFrames().forEach($$4 -> {
         for(int $$5 = 0; $$5 < $$2; ++$$5) {
            for(int $$6 = 0; $$6 < $$1; ++$$6) {
               boolean $$7 = !isTransparent($$0, $$4, $$6, $$5, $$1, $$2);
               checkTransition(ItemModelGenerator.SpanFacing.UP, $$3, $$0, $$4, $$6, $$5, $$1, $$2, $$7);
               checkTransition(ItemModelGenerator.SpanFacing.DOWN, $$3, $$0, $$4, $$6, $$5, $$1, $$2, $$7);
               checkTransition(ItemModelGenerator.SpanFacing.LEFT, $$3, $$0, $$4, $$6, $$5, $$1, $$2, $$7);
               checkTransition(ItemModelGenerator.SpanFacing.RIGHT, $$3, $$0, $$4, $$6, $$5, $$1, $$2, $$7);
            }
         }
      });
      return $$3;
   }

   private static void checkTransition(
      ItemModelGenerator.SpanFacing $$0, List<ItemModelGenerator.Span> $$1, SpriteContents $$2, int $$3, int $$4, int $$5, int $$6, int $$7, boolean $$8
   ) {
      boolean $$9 = isTransparent($$2, $$3, $$4 + $$0.getXOffset(), $$5 + $$0.getYOffset(), $$6, $$7) && $$8;
      if ($$9) {
         createOrExpandSpan($$1, $$0, $$4, $$5);
      }
   }

   private static void createOrExpandSpan(List<ItemModelGenerator.Span> $$0, ItemModelGenerator.SpanFacing $$1, int $$2, int $$3) {
      ItemModelGenerator.Span $$4 = null;

      for(ItemModelGenerator.Span $$5 : $$0) {
         if ($$5.getFacing() == $$1) {
            int $$6 = $$1.isHorizontal() ? $$3 : $$2;
            if ($$5.getAnchor() == $$6) {
               $$4 = $$5;
               break;
            }
         }
      }

      int $$7 = $$1.isHorizontal() ? $$3 : $$2;
      int $$8 = $$1.isHorizontal() ? $$2 : $$3;
      if ($$4 == null) {
         $$0.add(new ItemModelGenerator.Span($$1, $$8, $$7));
      } else {
         $$4.expand($$8);
      }
   }

   private static boolean isTransparent(SpriteContents $$0, int $$1, int $$2, int $$3, int $$4, int $$5) {
      return $$2 >= 0 && $$3 >= 0 && $$2 < $$4 && $$3 < $$5 ? $$0.isTransparent($$1, $$2, $$3) : true;
   }

   static class Span {
      private final ItemModelGenerator.SpanFacing facing;
      private int min;
      private int max;
      private final int anchor;

      public Span(ItemModelGenerator.SpanFacing $$0, int $$1, int $$2) {
         this.facing = $$0;
         this.min = $$1;
         this.max = $$1;
         this.anchor = $$2;
      }

      public void expand(int $$0) {
         if ($$0 < this.min) {
            this.min = $$0;
         } else if ($$0 > this.max) {
            this.max = $$0;
         }
      }

      public ItemModelGenerator.SpanFacing getFacing() {
         return this.facing;
      }

      public int getMin() {
         return this.min;
      }

      public int getMax() {
         return this.max;
      }

      public int getAnchor() {
         return this.anchor;
      }
   }

   static enum SpanFacing {
      UP(Direction.UP, 0, -1),
      DOWN(Direction.DOWN, 0, 1),
      LEFT(Direction.EAST, -1, 0),
      RIGHT(Direction.WEST, 1, 0);

      private final Direction direction;
      private final int xOffset;
      private final int yOffset;

      private SpanFacing(final Direction param3, final int param4, final int param5) {
         this.direction = $$0;
         this.xOffset = $$1;
         this.yOffset = $$2;
      }

      public Direction getDirection() {
         return this.direction;
      }

      public int getXOffset() {
         return this.xOffset;
      }

      public int getYOffset() {
         return this.yOffset;
      }

      boolean isHorizontal() {
         return this == DOWN || this == UP;
      }
   }
}
