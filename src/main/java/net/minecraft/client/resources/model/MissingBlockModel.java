package net.minecraft.client.resources.model;

import com.mojang.math.Quadrant;
import java.util.List;
import java.util.Map;
import net.minecraft.Util;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.block.model.SimpleUnbakedGeometry;
import net.minecraft.client.renderer.block.model.TextureSlots;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import org.joml.Vector3f;

public class MissingBlockModel {
   private static final String TEXTURE_SLOT = "missingno";
   public static final ResourceLocation LOCATION = ResourceLocation.withDefaultNamespace("builtin/missing");

   public static UnbakedModel missingModel() {
      BlockElementFace.UVs $$0 = new BlockElementFace.UVs(0.0F, 0.0F, 16.0F, 16.0F);
      Map<Direction, BlockElementFace> $$1 = Util.makeEnumMap(Direction.class, $$1x -> new BlockElementFace($$1x, -1, "missingno", $$0, Quadrant.R0));
      BlockElement $$2 = new BlockElement(new Vector3f(0.0F, 0.0F, 0.0F), new Vector3f(16.0F, 16.0F, 16.0F), $$1);
      return new BlockModel(
         new SimpleUnbakedGeometry(List.of($$2)),
         null,
         null,
         ItemTransforms.NO_TRANSFORMS,
         new TextureSlots.Data.Builder()
            .addReference("particle", "missingno")
            .addTexture("missingno", new Material(TextureAtlas.LOCATION_BLOCKS, MissingTextureAtlasSprite.getLocation()))
            .build(),
         null
      );
   }
}
