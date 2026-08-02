package dev.ashenarx

import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.StatusBarWidget
import com.intellij.openapi.wm.StatusBarWidgetFactory
import com.intellij.ui.NewUI
import dev.ashenarx.widget.ToolWindowsWidget

class ToolWindowBarsWidgetFactory : StatusBarWidgetFactory {
    override fun getId(): String = ToolWindowsWidget.WIDGET_ID

    override fun getDisplayName(): String = ToolWindowBarsBundle.message("widget.display.name")

    override fun isAvailable(project: Project): Boolean = NewUI.isEnabled()

    override fun createWidget(project: Project): StatusBarWidget = ToolWindowsWidget(project)
}
