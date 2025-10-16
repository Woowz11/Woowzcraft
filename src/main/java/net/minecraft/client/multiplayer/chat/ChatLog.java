package net.minecraft.client.multiplayer.chat;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;

public class ChatLog {
   private final LoggedChatEvent[] buffer;
   private int nextId;

   public static Codec<ChatLog> codec(int $$0) {
      return Codec.list(LoggedChatEvent.CODEC)
         .comapFlatMap(
            $$1 -> {
               int $$2 = $$1.size();
               return $$2 > $$0
                  ? DataResult.error(() -> "Expected: a buffer of size less than or equal to " + $$0 + " but: " + $$2 + " is greater than " + $$0)
                  : DataResult.success(new ChatLog($$0, $$1));
            },
            ChatLog::loggedChatEvents
         );
   }

   public ChatLog(int $$0) {
      this.buffer = new LoggedChatEvent[$$0];
   }

   private ChatLog(int $$0, List<LoggedChatEvent> $$1) {
      this.buffer = (LoggedChatEvent[])$$1.toArray($$1x -> new LoggedChatEvent[$$0]);
      this.nextId = $$1.size();
   }

   private List<LoggedChatEvent> loggedChatEvents() {
      List<LoggedChatEvent> $$0 = new ArrayList(this.size());

      for(int $$1 = this.start(); $$1 <= this.end(); ++$$1) {
         $$0.add(this.lookup($$1));
      }

      return $$0;
   }

   public void push(LoggedChatEvent $$0) {
      this.buffer[this.index(this.nextId++)] = $$0;
   }

   @Nullable
   public LoggedChatEvent lookup(int $$0) {
      return $$0 >= this.start() && $$0 <= this.end() ? this.buffer[this.index($$0)] : null;
   }

   private int index(int $$0) {
      return $$0 % this.buffer.length;
   }

   public int start() {
      return Math.max(this.nextId - this.buffer.length, 0);
   }

   public int end() {
      return this.nextId - 1;
   }

   private int size() {
      return this.end() - this.start() + 1;
   }
}
