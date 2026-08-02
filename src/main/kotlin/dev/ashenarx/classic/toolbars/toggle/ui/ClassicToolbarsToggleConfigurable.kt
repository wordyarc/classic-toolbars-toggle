package dev.ashenarx.classic.toolbars.toggle.ui

import com.intellij.openapi.options.BoundConfigurable
import com.intellij.openapi.ui.DialogPanel
import com.intellij.ui.dsl.builder.bindItem
import com.intellij.ui.dsl.builder.panel
import com.intellij.ui.dsl.listCellRenderer.textListCellRenderer
import dev.ashenarx.classic.toolbars.toggle.ClassicToolbarsToggleBundle
import dev.ashenarx.classic.toolbars.toggle.service.ClassicToolbarsToggleSettings
import dev.ashenarx.classic.toolbars.toggle.service.ToolWindowBarsPosition
import dev.ashenarx.classic.toolbars.toggle.widget.ToolWindowBarsWidgetUpdater

class ClassicToolbarsToggleConfigurable : BoundConfigurable(ClassicToolbarsToggleBundle.message("settings.display.name")) {
    private var selectedPosition: ToolWindowBarsPosition? = ClassicToolbarsToggleSettings.getInstance().position

    override fun createPanel(): DialogPanel = panel {
        row(ClassicToolbarsToggleBundle.message("settings.position.label")) {
            comboBox(
                ToolWindowBarsPosition.entries,
                textListCellRenderer { it?.toString().orEmpty() },
            ).bindItem(::selectedPosition)
        }
    }

    override fun apply() {
        val settings = ClassicToolbarsToggleSettings.getInstance()
        val previousPosition = settings.position
        super.apply()
        val newPosition = selectedPosition ?: ToolWindowBarsPosition.LAST
        if (newPosition == previousPosition) return

        settings.position = newPosition
        ToolWindowBarsWidgetUpdater.updateAllProjects()
    }
}
