package dev.ashenarx.classic.toolbars.toggle.widget

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.service
import com.intellij.openapi.project.Project
import com.intellij.openapi.project.ProjectManager
import com.intellij.openapi.wm.StatusBarWidget
import com.intellij.openapi.wm.StatusBarWidgetFactory
import com.intellij.openapi.wm.impl.status.widget.StatusBarWidgetsManager
import com.intellij.ui.NewUI
import dev.ashenarx.classic.toolbars.toggle.ClassicToolbarsToggleBundle
import dev.ashenarx.classic.toolbars.toggle.service.ClassicToolbarsToggleSettings
import dev.ashenarx.classic.toolbars.toggle.service.ToolWindowBarsPosition

abstract class ToolWindowBarsWidgetFactoryBase(
    private val position: ToolWindowBarsPosition,
) : StatusBarWidgetFactory {
    override fun getId(): String = position.widgetId

    override fun getDisplayName(): String = ClassicToolbarsToggleBundle.message("widget.display.name")

    override fun isAvailable(project: Project): Boolean {
        return NewUI.isEnabled() && ClassicToolbarsToggleSettings.getInstance().position == position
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

object ToolWindowBarsWidgetUpdater {
    private val factoryClasses: List<Class<out StatusBarWidgetFactory>> = listOf(
        ToolWindowBarsFirstWidgetFactory::class.java,
        ToolWindowBarsBeforePositionWidgetFactory::class.java,
        ToolWindowBarsBeforeLineSeparatorWidgetFactory::class.java,
        ToolWindowBarsBeforeEncodingWidgetFactory::class.java,
        ToolWindowBarsBeforePowerSaveWidgetFactory::class.java,
        ToolWindowBarsBeforeNotificationsWidgetFactory::class.java,
        ToolWindowBarsWidgetFactory::class.java,
    )

    fun updateAllProjects() {
        ApplicationManager.getApplication().invokeLater {
            ProjectManager.getInstance().openProjects
                .filterNot { it.isDisposed }
                .forEach { project ->
                    val manager = project.service<StatusBarWidgetsManager>()
                    factoryClasses.forEach(manager::updateWidget)
                }
        }
    }
}
