package net.minecraft.client.gui.screens.reporting;

import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.components.PlayerSkinWidget;
import net.minecraft.client.gui.layouts.CommonLayouts;
import net.minecraft.client.gui.layouts.LayoutSettings;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.chat.report.ReportReason;
import net.minecraft.client.multiplayer.chat.report.ReportType;
import net.minecraft.client.multiplayer.chat.report.ReportingContext;
import net.minecraft.client.multiplayer.chat.report.SkinReport;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.PlayerSkin;

public class SkinReportScreen extends AbstractReportScreen<SkinReport.Builder> {
   private static final int SKIN_WIDTH = 85;
   private static final int FORM_WIDTH = 178;
   private static final Component TITLE = Component.translatable("gui.abuseReport.skin.title");
   private MultiLineEditBox commentBox;
   private Button selectReasonButton;

   private SkinReportScreen(Screen $$0, ReportingContext $$1, SkinReport.Builder $$2) {
      super(TITLE, $$0, $$1, $$2);
   }

   public SkinReportScreen(Screen $$0, ReportingContext $$1, UUID $$2, Supplier<PlayerSkin> $$3) {
      this($$0, $$1, new SkinReport.Builder($$2, $$3, $$1.sender().reportLimits()));
   }

   public SkinReportScreen(Screen $$0, ReportingContext $$1, SkinReport $$2) {
      this($$0, $$1, new SkinReport.Builder($$2, $$1.sender().reportLimits()));
   }

   @Override
   protected void addContent() {
      LinearLayout $$0 = this.layout.addChild(LinearLayout.horizontal().spacing(8));
      $$0.defaultCellSetting().alignVerticallyMiddle();
      $$0.addChild(new PlayerSkinWidget(85, 120, this.minecraft.getEntityModels(), this.reportBuilder.report().getSkinGetter()));
      LinearLayout $$1 = $$0.addChild(LinearLayout.vertical().spacing(8));
      this.selectReasonButton = Button.builder(
            SELECT_REASON, $$0x -> this.minecraft.setScreen(new ReportReasonSelectionScreen(this, this.reportBuilder.reason(), ReportType.SKIN, $$0xx -> {
                  this.reportBuilder.setReason($$0xx);
                  this.onReportChanged();
               }))
         )
         .width(178)
         .build();
      $$1.addChild(CommonLayouts.labeledElement(this.font, this.selectReasonButton, OBSERVED_WHAT_LABEL));
      this.commentBox = this.createCommentBox(178, 9 * 8, $$0x -> {
         this.reportBuilder.setComments($$0x);
         this.onReportChanged();
      });
      $$1.addChild(CommonLayouts.labeledElement(this.font, this.commentBox, MORE_COMMENTS_LABEL, $$0x -> $$0x.paddingBottom(12)));
   }

   @Override
   protected void onReportChanged() {
      ReportReason $$0 = this.reportBuilder.reason();
      if ($$0 != null) {
         this.selectReasonButton.setMessage($$0.title());
      } else {
         this.selectReasonButton.setMessage(SELECT_REASON);
      }

      super.onReportChanged();
   }

   @Override
   public boolean mouseReleased(MouseButtonEvent $$0) {
      return super.mouseReleased($$0) ? true : this.commentBox.mouseReleased($$0);
   }
}
