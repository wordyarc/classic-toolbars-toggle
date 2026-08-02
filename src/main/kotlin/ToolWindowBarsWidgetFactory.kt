package dev.ashenarx

import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.StatusBarWidget
import com.intellij.openapi.wm.StatusBarWidgetFactory
import com.intellij.ui.NewUI
import dev.ashenarx.widget.ToolWindowsWidget

abstract class ToolWindowBarsWidgetFactoryBase(
    private val position: ToolWindowBarsPosition,
) : StatusBarWidgetFactory {
    override fun getId(): String = position.widgetId

    override fun getDisplayName(): String = ToolWindowBarsBundle.message("widget.display.name")

    override fun isAvailable(project: Project): Boolean {
        return NewUI.isEnabled() && ToolWindowBarsSettings.getInstance().position == position
    }

    override fun createWidget(project: Project): StatusBarWidget = ToolWindowsWidget(project, id)

    override fun isConfigurable(): Boolean = false
}

class ToolWindowBarsFirstWidgetFactory : ToolWindowBarsWidgetFactoryBase(ToolWindowBarsPosition.FIRST)

class ToolWindowBarsBeforePositionWidgetFactory :
    ToolWindowBarsWidgetFactoryBase(ToolWindowBarsPosition.BEFORE_POSITION)

class ToolWindowBarsBeforeLineSeparatorWidgetFactory :
    ToolWindowBarsWidgetFactoryBase(ToolWindowBarsPosition.BEFORE_LINE_SEPARATOR)

class ToolWindowBarsBeforeEncodingWidgetFactory :
    ToolWindowBarsWidgetFactoryBase(ToolWindowBarsPosition.BEFORE_ENCODING)

class ToolWindowBarsBeforePowerSaveWidgetFactory :
    ToolWindowBarsWidgetFactoryBase(ToolWindowBarsPosition.BEFORE_POWER_SAVE)

class ToolWindowBarsBeforeNotificationsWidgetFactory :
    ToolWindowBarsWidgetFactoryBase(ToolWindowBarsPosition.BEFORE_NOTIFICATIONS)

class ToolWindowBarsWidgetFactory : ToolWindowBarsWidgetFactoryBase(ToolWindowBarsPosition.LAST)
