package dev.ashenarx.classic.toolbars.toggle.service

import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.openapi.components.service
import dev.ashenarx.classic.toolbars.toggle.ClassicToolbarsToggleBundle

enum class ToolWindowBarsPosition(val widgetId: String, private val messageKey: String) {
    FIRST("ClassicToolbarsToggle.First", "settings.position.first"),
    BEFORE_POSITION("ClassicToolbarsToggle.BeforePosition", "settings.position.before.position"),
    BEFORE_LINE_SEPARATOR("ClassicToolbarsToggle.BeforeLineSeparator", "settings.position.before.line.separator"),
    BEFORE_ENCODING("ClassicToolbarsToggle.BeforeEncoding", "settings.position.before.encoding"),
    BEFORE_POWER_SAVE("ClassicToolbarsToggle.BeforePowerSave", "settings.position.before.power.save"),
    BEFORE_NOTIFICATIONS("ClassicToolbarsToggle.BeforeNotifications", "settings.position.before.notifications"),
    LAST("ClassicToolbarsToggle", "settings.position.last");

    override fun toString(): String = ClassicToolbarsToggleBundle.message(messageKey)
}

@Service(Service.Level.APP)
@State(name = "ClassicToolbarsToggleSettings", storages = [Storage("classicToolbarsToggle.xml")])
class ClassicToolbarsToggleSettings : PersistentStateComponent<ClassicToolbarsToggleSettings.State> {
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
        fun getInstance(): ClassicToolbarsToggleSettings = service()
    }
}
