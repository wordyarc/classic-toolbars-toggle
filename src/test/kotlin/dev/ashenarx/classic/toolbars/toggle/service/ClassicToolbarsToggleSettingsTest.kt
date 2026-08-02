package dev.ashenarx.classic.toolbars.toggle.service

import org.junit.Assert.assertEquals
import org.junit.Test

class ClassicToolbarsToggleSettingsTest {
    @Test
    fun `last position is used by default`() {
        assertEquals(ToolWindowBarsPosition.LAST, ClassicToolbarsToggleSettings().position)
    }

    @Test
    fun `persisted position is restored`() {
        val settings = ClassicToolbarsToggleSettings()

        settings.loadState(ClassicToolbarsToggleSettings.State(ToolWindowBarsPosition.BEFORE_ENCODING))

        assertEquals(ToolWindowBarsPosition.BEFORE_ENCODING, settings.position)
        assertEquals(ToolWindowBarsPosition.BEFORE_ENCODING, settings.state.position)
    }
}
