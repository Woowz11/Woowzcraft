package net.minecraft.client.gui.components.debug;

import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class DebugEntryLookingAtBlock implements DebugScreenEntry {
   private static final ResourceLocation GROUP = ResourceLocation.withDefaultNamespace("looking_at_block");

   @Override
   public void display(DebugScreenDisplayer $$0, @Nullable Level $$1, @Nullable LevelChunk $$2, @Nullable LevelChunk $$3) {
      Entity $$4 = Minecraft.getInstance().getCameraEntity();
      Level $$5 = (Level)(SharedConstants.DEBUG_SHOW_SERVER_DEBUG_VALUES ? $$1 : Minecraft.getInstance().level);
      if ($$4 != null && $$5 != null) {
         HitResult $$6 = $$4.pick(20.0, 0.0F, false);
         List<String> $$7 = new ArrayList();
         if ($$6.getType() == HitResult.Type.BLOCK) {
            BlockPos $$8 = ((BlockHitResult)$$6).getBlockPos();
            BlockState $$9 = $$5.getBlockState($$8);
            $$7.add(ChatFormatting.UNDERLINE + "Targeted Block: " + $$8.getX() + ", " + $$8.getY() + ", " + $$8.getZ());
            $$7.add(String.valueOf(BuiltInRegistries.BLOCK.getKey($$9.getBlock())));

            for(Entry<Property<?>, Comparable<?>> $$10 : $$9.getValues().entrySet()) {
               $$7.add(this.getPropertyValueString($$10));
            }

            $$9.getTags().map($$0x -> "#" + $$0x.location()).forEach($$7::add);
         }

         $$0.addToGroup(GROUP, $$7);
      }
   }

   private String getPropertyValueString(Entry<Property<?>, Comparable<?>> $$0) {
      Property<?> $$1 = (Property)$$0.getKey();
      Comparable<?> $$2 = (Comparable)$$0.getValue();
      String $$3 = Util.getPropertyName($$1, $$2);
      if (Boolean.TRUE.equals($$2)) {
         $$3 = ChatFormatting.GREEN + $$3;
      } else if (Boolean.FALSE.equals($$2)) {
         $$3 = ChatFormatting.RED + $$3;
      }

      return $$1.getName() + ": " + $$3;
   }
}
