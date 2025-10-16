package net.minecraft.client.renderer.block.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.math.Quadrant;
import java.lang.reflect.Type;
import javax.annotation.Nullable;
import net.minecraft.core.Direction;
import net.minecraft.util.GsonHelper;

public record BlockElementFace(@Nullable Direction cullForDirection, int tintIndex, String texture, @Nullable BlockElementFace.UVs uvs, Quadrant rotation) {
   public static final int NO_TINT = -1;

   public static float getU(BlockElementFace.UVs $$0, Quadrant $$1, int $$2) {
      return $$0.getVertexU($$1.rotateVertexIndex($$2)) / 16.0F;
   }

   public static float getV(BlockElementFace.UVs $$0, Quadrant $$1, int $$2) {
      return $$0.getVertexV($$1.rotateVertexIndex($$2)) / 16.0F;
   }

   protected static class Deserializer implements JsonDeserializer<BlockElementFace> {
      private static final int DEFAULT_TINT_INDEX = -1;
      private static final int DEFAULT_ROTATION = 0;

      public BlockElementFace deserialize(JsonElement $$0, Type $$1, JsonDeserializationContext $$2) throws JsonParseException {
         JsonObject $$3 = $$0.getAsJsonObject();
         Direction $$4 = getCullFacing($$3);
         int $$5 = getTintIndex($$3);
         String $$6 = getTexture($$3);
         BlockElementFace.UVs $$7 = getUVs($$3);
         Quadrant $$8 = getRotation($$3);
         return new BlockElementFace($$4, $$5, $$6, $$7, $$8);
      }

      private static int getTintIndex(JsonObject $$0) {
         return GsonHelper.getAsInt($$0, "tintindex", -1);
      }

      private static String getTexture(JsonObject $$0) {
         return GsonHelper.getAsString($$0, "texture");
      }

      @Nullable
      private static Direction getCullFacing(JsonObject $$0) {
         String $$1 = GsonHelper.getAsString($$0, "cullface", "");
         return Direction.byName($$1);
      }

      private static Quadrant getRotation(JsonObject $$0) {
         int $$1 = GsonHelper.getAsInt($$0, "rotation", 0);
         return Quadrant.parseJson($$1);
      }

      @Nullable
      private static BlockElementFace.UVs getUVs(JsonObject $$0) {
         if (!$$0.has("uv")) {
            return null;
         } else {
            JsonArray $$1 = GsonHelper.getAsJsonArray($$0, "uv");
            if ($$1.size() != 4) {
               throw new JsonParseException("Expected 4 uv values, found: " + $$1.size());
            } else {
               float $$2 = GsonHelper.convertToFloat($$1.get(0), "minU");
               float $$3 = GsonHelper.convertToFloat($$1.get(1), "minV");
               float $$4 = GsonHelper.convertToFloat($$1.get(2), "maxU");
               float $$5 = GsonHelper.convertToFloat($$1.get(3), "maxV");
               return new BlockElementFace.UVs($$2, $$3, $$4, $$5);
            }
         }
      }
   }

   public static record UVs(float minU, float minV, float maxU, float maxV) {
      public float getVertexU(int $$0) {
         return $$0 != 0 && $$0 != 1 ? this.maxU : this.minU;
      }

      public float getVertexV(int $$0) {
         return $$0 != 0 && $$0 != 3 ? this.maxV : this.minV;
      }
   }
}
