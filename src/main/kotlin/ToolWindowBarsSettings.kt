package dev.ashenarx

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.openapi.components.service
import com.intellij.openapi.options.BoundConfigurable
import com.intellij.openapi.project.ProjectManager
import com.intellij.openapi.ui.DialogPanel
import com.intellij.openapi.wm.StatusBarWidgetFactory
import com.intellij.openapi.wm.impl.status.widget.StatusBarWidgetsManager
import com.intellij.ui.dsl.builder.bindItem
import com.intellij.ui.dsl.builder.panel
import com.intellij.ui.dsl.listCellRenderer.textListCellRenderer

enum class ToolWindowBarsPosition(val widgetId: String, private val messageKey: String) {
    FIRST("ToolWindowBarsToggle.First", "settings.position.first"),
    BEFORE_POSITION("ToolWindowBarsToggle.BeforePosition", "settings.position.before.position"),
    BEFORE_LINE_SEPARATOR("ToolWindowBarsToggle.BeforeLineSeparator", "settings.position.before.line.separator"),
    BEFORE_ENCODING("ToolWindowBarsToggle.BeforeEncoding", "settings.position.before.encoding"),
    BEFORE_POWER_SAVE("ToolWindowBarsToggle.BeforePowerSave", "settings.position.before.power.save"),
    BEFORE_NOTIFICATIONS("ToolWindowBarsToggle.BeforeNotifications", "settings.position.before.notifications"),
    LAST("ToolWindowBarsToggle", "settings.position.last");

    override fun toString(): String = ToolWindowBarsBundle.message(messageKey)
}

@Service(Service.Level.APP)
@State(name = "ToolWindowBarsSettings", storages = [Storage("toolWindowBars.xml")])
class ToolWindowBarsSettings : PersistentStateComponent<ToolWindowBarsSettings.State> {
    data class State(var position: ToolWindowBarsPosition = ToolWindowBarsPosition.LAST)

    private var state = State()

    var position: ToolWindowBarsPosition
        get() = state.position
        set(value) {
            state.position = value
        }

    override fun getState(): State = state

    override fun loadState(state: State) {
        this.state = state
    }

    companion object {
        fun getInstance(): ToolWindowBarsSettings = service()
    }
}

class ToolWindowBarsConfigurable : BoundConfigurable(ToolWindowBarsBundle.message("settings.display.name")) {
    private var selectedPosition: ToolWindowBarsPosition? = ToolWindowBarsSettings.getInstance().position

    override fun createPanel(): DialogPanel = panel {
        row(ToolWindowBarsBundle.message("settings.position.label")) {
            comboBox(
                ToolWindowBarsPosition.entries,
                textListCellRenderer { it?.toString().orEmpty() },
            ).bindItem(::selectedPosition)
        }
    }

    override fun apply() {
        val settings = ToolWindowBarsSettings.getInstance()
        val previousPosition = settings.position
        super.apply()
        val newPosition = selectedPosition ?: ToolWindowBarsPosition.LAST
        if (newPosition == previousPosition) return

        settings.position = newPosition
        updateWidgets()
    }

    private fun updateWidgets() {
        val factoryClasses: List<Class<out StatusBarWidgetFactory>> = listOf(
            ToolWindowBarsFirstWidgetFactory::class.java,
            ToolWindowBarsBeforePositionWidgetFactory::class.java,
            ToolWindowBarsBeforeLineSeparatorWidgetFactory::class.java,
            ToolWindowBarsBeforeEncodingWidgetFactory::class.java,
            ToolWindowBarsBeforePowerSaveWidgetFactory::class.java,
            ToolWindowBarsBeforeNotificationsWidgetFactory::class.java,
            ToolWindowBarsWidgetFactory::class.java,
        )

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
