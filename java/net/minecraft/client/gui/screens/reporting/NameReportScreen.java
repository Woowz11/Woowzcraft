package net.minecraft.client.gui.screens.reporting;

import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.CommonLayouts;
import net.minecraft.client.gui.layouts.LayoutSettings;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.chat.report.NameReport;
import net.minecraft.client.multiplayer.chat.report.ReportingContext;
import net.minecraft.network.chat.Component;

public class NameReportScreen extends AbstractReportScreen<NameReport.Builder> {
   private static final Component TITLE = Component.translatable("gui.abuseReport.name.title");
   private static final Component COMMENT_BOX_LABEL = Component.translatable("gui.abuseReport.name.comment_box_label");
   @Nullable
   private MultiLineEditBox commentBox;

   private NameReportScreen(Screen $$0, ReportingContext $$1, NameReport.Builder $$2) {
      super(TITLE, $$0, $$1, $$2);
   }

   public NameReportScreen(Screen $$0, ReportingContext $$1, UUID $$2, String $$3) {
      this($$0, $$1, new NameReport.Builder($$2, $$3, $$1.sender().reportLimits()));
   }

   public NameReportScreen(Screen $$0, ReportingContext $$1, NameReport $$2) {
      this($$0, $$1, new NameReport.Builder($$2, $$1.sender().reportLimits()));
   }

   @Override
   protected void addContent() {
      Component $$0 = Component.literal(this.reportBuilder.report().getReportedName()).withStyle(ChatFormatting.YELLOW);
      this.layout
         .addChild(
            new StringWidget(Component.translatable("gui.abuseReport.name.reporting", $$0), this.font), $$0x -> $$0x.alignHorizontallyCenter().padding(0, 8)
         );
      this.commentBox = this.createCommentBox(280, 9 * 8, $$0x -> {
         this.reportBuilder.setComments($$0x);
         this.onReportChanged();
      });
      this.layout.addChild(CommonLayouts.labeledElement(this.font, this.commentBox, COMMENT_BOX_LABEL, $$0x -> $$0x.paddingBottom(12)));
   }

   @Override
   public boolean mouseReleased(MouseButtonEvent $$0) {
      if (super.mouseReleased($$0)) {
         return true;
      } else {
         return this.commentBox != null ? this.commentBox.mouseReleased($$0) : false;
      }
   }
}
