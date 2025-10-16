package net.minecraft.client.gui.components.debug;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

public class DebugEntryLookingAtEntity implements DebugScreenEntry {
   private static final ResourceLocation GROUP = ResourceLocation.withDefaultNamespace("looking_at_entity");

   @Override
   public void display(DebugScreenDisplayer $$0, @Nullable Level $$1, @Nullable LevelChunk $$2, @Nullable LevelChunk $$3) {
      Minecraft $$4 = Minecraft.getInstance();
      Entity $$5 = $$4.crosshairPickEntity;
      List<String> $$6 = new ArrayList();
      if ($$5 != null) {
         $$6.add(ChatFormatting.UNDERLINE + "Targeted Entity");
         $$6.add(String.valueOf(BuiltInRegistries.ENTITY_TYPE.getKey($$5.getType())));
      }

      $$0.addToGroup(GROUP, $$6);
   }
}
