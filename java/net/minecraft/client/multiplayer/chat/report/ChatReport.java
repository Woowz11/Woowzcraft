package net.minecraft.client.multiplayer.chat.report;

import com.google.common.collect.Lists;
import com.mojang.authlib.minecraft.report.AbuseReport;
import com.mojang.authlib.minecraft.report.AbuseReportLimits;
import com.mojang.authlib.minecraft.report.ReportChatMessage;
import com.mojang.authlib.minecraft.report.ReportEvidence;
import com.mojang.authlib.minecraft.report.ReportedEntity;
import com.mojang.datafixers.util.Either;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.nio.ByteBuffer;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.Optionull;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.reporting.ChatReportScreen;
import net.minecraft.client.multiplayer.chat.LoggedChatMessage;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.SignedMessageBody;
import net.minecraft.network.chat.SignedMessageLink;
import org.apache.commons.lang3.StringUtils;

public class ChatReport extends Report {
   final IntSet reportedMessages = new IntOpenHashSet();

   ChatReport(UUID $$0, Instant $$1, UUID $$2) {
      super($$0, $$1, $$2);
   }

   public void toggleReported(int $$0, AbuseReportLimits $$1) {
      if (this.reportedMessages.contains($$0)) {
         this.reportedMessages.remove($$0);
      } else if (this.reportedMessages.size() < $$1.maxReportedMessageCount()) {
         this.reportedMessages.add($$0);
      }
   }

   public ChatReport copy() {
      ChatReport $$0 = new ChatReport(this.reportId, this.createdAt, this.reportedProfileId);
      $$0.reportedMessages.addAll(this.reportedMessages);
      $$0.comments = this.comments;
      $$0.reason = this.reason;
      $$0.attested = this.attested;
      return $$0;
   }

   @Override
   public Screen createScreen(Screen $$0, ReportingContext $$1) {
      return new ChatReportScreen($$0, $$1, this);
   }

   public static class Builder extends Report.Builder<ChatReport> {
      public Builder(ChatReport $$0, AbuseReportLimits $$1) {
         super($$0, $$1);
      }

      public Builder(UUID $$0, AbuseReportLimits $$1) {
         super(new ChatReport(UUID.randomUUID(), Instant.now(), $$0), $$1);
      }

      public IntSet reportedMessages() {
         return this.report.reportedMessages;
      }

      public void toggleReported(int $$0) {
         this.report.toggleReported($$0, this.limits);
      }

      public boolean isReported(int $$0) {
         return this.report.reportedMessages.contains($$0);
      }

      @Override
      public boolean hasContent() {
         return StringUtils.isNotEmpty(this.comments()) || !this.reportedMessages().isEmpty() || this.reason() != null;
      }

      @Nullable
      @Override
      public Report.CannotBuildReason checkBuildable() {
         if (this.report.reportedMessages.isEmpty()) {
            return Report.CannotBuildReason.NO_REPORTED_MESSAGES;
         } else if (this.report.reportedMessages.size() > this.limits.maxReportedMessageCount()) {
            return Report.CannotBuildReason.TOO_MANY_MESSAGES;
         } else if (this.report.reason == null) {
            return Report.CannotBuildReason.NO_REASON;
         } else {
            return this.report.comments.length() > this.limits.maxOpinionCommentsLength() ? Report.CannotBuildReason.COMMENT_TOO_LONG : super.checkBuildable();
         }
      }

      @Override
      public Either<Report.Result, Report.CannotBuildReason> build(ReportingContext $$0) {
         Report.CannotBuildReason $$1 = this.checkBuildable();
         if ($$1 != null) {
            return Either.right($$1);
         } else {
            String $$2 = ((ReportReason)Objects.requireNonNull(this.report.reason)).backendName();
            ReportEvidence $$3 = this.buildEvidence($$0);
            ReportedEntity $$4 = new ReportedEntity(this.report.reportedProfileId);
            AbuseReport $$5 = AbuseReport.chat(this.report.comments, $$2, $$3, $$4, this.report.createdAt);
            return Either.left(new Report.Result(this.report.reportId, ReportType.CHAT, $$5));
         }
      }

      private ReportEvidence buildEvidence(ReportingContext $$0) {
         List<ReportChatMessage> $$1 = new ArrayList();
         ChatReportContextBuilder $$2 = new ChatReportContextBuilder(this.limits.leadingContextMessageCount());
         $$2.collectAllContext(
            $$0.chatLog(), this.report.reportedMessages, ($$1x, $$2x) -> $$1.add(this.buildReportedChatMessage($$2x, this.isReported($$1x)))
         );
         return new ReportEvidence(Lists.reverse($$1));
      }

      private ReportChatMessage buildReportedChatMessage(LoggedChatMessage.Player $$0, boolean $$1) {
         SignedMessageLink $$2 = $$0.message().link();
         SignedMessageBody $$3 = $$0.message().signedBody();
         List<ByteBuffer> $$4 = $$3.lastSeen().entries().stream().map(MessageSignature::asByteBuffer).toList();
         ByteBuffer $$5 = Optionull.map($$0.message().signature(), MessageSignature::asByteBuffer);
         return new ReportChatMessage($$2.index(), $$2.sender(), $$2.sessionId(), $$3.timeStamp(), $$3.salt(), $$4, $$3.content(), $$5, $$1);
      }

      public ChatReport.Builder copy() {
         return new ChatReport.Builder(this.report.copy(), this.limits);
      }
   }
}
