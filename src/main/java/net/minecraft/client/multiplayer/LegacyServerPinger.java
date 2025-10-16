package net.minecraft.client.multiplayer;

import com.google.common.base.Splitter;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import java.util.List;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.server.network.LegacyProtocolUtils;
import net.minecraft.util.Mth;

public class LegacyServerPinger extends SimpleChannelInboundHandler<ByteBuf> {
   private static final Splitter SPLITTER = Splitter.on('\u0000').limit(6);
   private final ServerAddress address;
   private final LegacyServerPinger.Output output;

   public LegacyServerPinger(ServerAddress $$0, LegacyServerPinger.Output $$1) {
      this.address = $$0;
      this.output = $$1;
   }

   @Override
   public void channelActive(ChannelHandlerContext $$0) throws Exception {
      super.channelActive($$0);
      ByteBuf $$1 = $$0.alloc().buffer();

      try {
         $$1.writeByte(254);
         $$1.writeByte(1);
         $$1.writeByte(250);
         LegacyProtocolUtils.writeLegacyString($$1, "MC|PingHost");
         int $$2 = $$1.writerIndex();
         $$1.writeShort(0);
         int $$3 = $$1.writerIndex();
         $$1.writeByte(127);
         LegacyProtocolUtils.writeLegacyString($$1, this.address.getHost());
         $$1.writeInt(this.address.getPort());
         int $$4 = $$1.writerIndex() - $$3;
         $$1.setShort($$2, $$4);
         $$0.channel().writeAndFlush($$1).addListener(ChannelFutureListener.CLOSE_ON_FAILURE);
      } catch (Exception var6) {
         $$1.release();
         throw var6;
      }
   }

   protected void channelRead0(ChannelHandlerContext $$0, ByteBuf $$1) {
      short $$2 = $$1.readUnsignedByte();
      if ($$2 == 255) {
         String $$3 = LegacyProtocolUtils.readLegacyString($$1);
         List<String> $$4 = SPLITTER.splitToList($$3);
         if ("\u00a71".equals($$4.get(0))) {
            int $$5 = Mth.getInt((String)$$4.get(1), 0);
            String $$6 = (String)$$4.get(2);
            String $$7 = (String)$$4.get(3);
            int $$8 = Mth.getInt((String)$$4.get(4), -1);
            int $$9 = Mth.getInt((String)$$4.get(5), -1);
            this.output.handleResponse($$5, $$6, $$7, $$8, $$9);
         }
      }

      $$0.close();
   }

   @Override
   public void exceptionCaught(ChannelHandlerContext $$0, Throwable $$1) {
      $$0.close();
   }

   @FunctionalInterface
   public interface Output {
      void handleResponse(int var1, String var2, String var3, int var4, int var5);
   }
}
