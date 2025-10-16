package net.minecraft.client.multiplayer.chat.report;

import com.mojang.authlib.minecraft.report.AbuseReport;
import com.mojang.authlib.minecraft.report.AbuseReportLimits;
import com.mojang.authlib.minecraft.report.ReportedEntity;
import com.mojang.datafixers.util.Either;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.reporting.SkinReportScreen;
import net.minecraft.core.ClientAsset;
import net.minecraft.world.entity.player.PlayerSkin;
import org.apache.commons.lang3.StringUtils;

public class SkinReport extends Report {
   final Supplier<PlayerSkin> skinGetter;

   SkinReport(UUID $$0, Instant $$1, UUID $$2, Supplier<PlayerSkin> $$3) {
      super($$0, $$1, $$2);
      this.skinGetter = $$3;
   }

   public Supplier<PlayerSkin> getSkinGetter() {
      return this.skinGetter;
   }

   public SkinReport copy() {
      SkinReport $$0 = new SkinReport(this.reportId, this.createdAt, this.reportedProfileId, this.skinGetter);
      $$0.comments = this.comments;
      $$0.reason = this.reason;
      $$0.attested = this.attested;
      return $$0;
   }

   @Override
   public Screen createScreen(Screen $$0, ReportingContext $$1) {
      return new SkinReportScreen($$0, $$1, this);
   }

   public static class Builder extends Report.Builder<SkinReport> {
      public Builder(SkinReport $$0, AbuseReportLimits $$1) {
         super($$0, $$1);
      }

      public Builder(UUID $$0, Supplier<PlayerSkin> $$1, AbuseReportLimits $$2) {
         super(new SkinReport(UUID.randomUUID(), Instant.now(), $$0, $$1), $$2);
      }

      @Override
      public boolean hasContent() {
         return StringUtils.isNotEmpty(this.comments()) || this.reason() != null;
      }

      @Nullable
      @Override
      public Report.CannotBuildReason checkBuildable() {
         if (this.report.reason == null) {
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
            ReportedEntity $$3 = new ReportedEntity(this.report.reportedProfileId);
            PlayerSkin $$4 = (PlayerSkin)this.report.skinGetter.get();
            ClientAsset.Texture var8 = $$4.body();
            String $$6 = var8 instanceof ClientAsset.DownloadedTexture $$5 ? $$5.url() : null;
            AbuseReport $$7 = AbuseReport.skin(this.report.comments, $$2, $$6, $$3, this.report.createdAt);
            return Either.left(new Report.Result(this.report.reportId, ReportType.SKIN, $$7));
         }
      }
   }
}
