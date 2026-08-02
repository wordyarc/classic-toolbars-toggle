package dev.ashenarx.classic.toolbars.toggle.widget

import com.intellij.ide.ui.UISettings
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.util.Disposer
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import com.intellij.ui.NewUiValue
import dev.ashenarx.classic.toolbars.toggle.service.ClassicToolbarsToggleSettings
import dev.ashenarx.classic.toolbars.toggle.service.ToolWindowBarsPosition
import java.awt.event.MouseEvent
import javax.swing.JComponent

class ToolWindowsWidgetIntegrationTest : BasePlatformTestCase() {
    private lateinit var settings: ClassicToolbarsToggleSettings
    private lateinit var originalPosition: ToolWindowBarsPosition
    private var originalHideToolStripes = false

    override fun setUp() {
        super.setUp()
        NewUiValue.overrideNewUiForOneRemDevSession(true)
        settings = ClassicToolbarsToggleSettings.getInstance()
        originalPosition = settings.position
        originalHideToolStripes = UISettings.getInstance().hideToolStripes
    }

    override fun tearDown() {
        try {
            settings.position = originalPosition
            UISettings.getInstance().hideToolStripes = originalHideToolStripes
            UISettings.getInstance().fireUISettingsChanged()
        } finally {
            super.tearDown()
        }
    }

    fun testOnlyTheFactoryForTheSelectedPositionIsAvailable() {
        val factories = listOf(
            ToolWindowBarsPosition.FIRST to ToolWindowBarsFirstWidgetFactory(),
            ToolWindowBarsPosition.BEFORE_POSITION to ToolWindowBarsBeforePositionWidgetFactory(),
            ToolWindowBarsPosition.BEFORE_LINE_SEPARATOR to ToolWindowBarsBeforeLineSeparatorWidgetFactory(),
            ToolWindowBarsPosition.BEFORE_ENCODING to ToolWindowBarsBeforeEncodingWidgetFactory(),
            ToolWindowBarsPosition.BEFORE_POWER_SAVE to ToolWindowBarsBeforePowerSaveWidgetFactory(),
            ToolWindowBarsPosition.BEFORE_NOTIFICATIONS to ToolWindowBarsBeforeNotificationsWidgetFactory(),
            ToolWindowBarsPosition.LAST to ToolWindowBarsWidgetFactory(),
        )

        for ((selectedPosition, _) in factories) {
            settings.position = selectedPosition

            for ((position, factory) in factories) {
                assertEquals(position.widgetId, factory.id)
                assertEquals(position == selectedPosition, factory.isAvailable(project))
                assertFalse(factory.isConfigurable)
            }
        }
    }

    fun testClickTogglesToolWindowBarsAndRefreshesThePresentation() {
        val uiSettings = UISettings.getInstance()
        uiSettings.hideToolStripes = false
        uiSettings.fireUISettingsChanged()
        val widget = ToolWindowsWidget(project, ToolWindowBarsPosition.LAST.widgetId)

        try {
            lateinit var component: JComponent
            lateinit var visibleBarsIcon: javax.swing.Icon

            ApplicationManager.getApplication().invokeAndWait {
                component = widget.component
                component.setSize(component.preferredSize)
                visibleBarsIcon = (component as javax.swing.JLabel).icon
                component.mouseListeners.forEach { listener ->
                    listener.mousePressed(
                        MouseEvent(
                            component,
                            MouseEvent.MOUSE_PRESSED,
                            System.currentTimeMillis(),
                            0,
                            1,
                            1,
                            1,
                            false,
                            MouseEvent.BUTTON1,
                        ),
                    )
                }
            }

            assertTrue(uiSettings.hideToolStripes)
            assertEquals("Show Tool Window Bars", component.toolTipText)
            assertNotSame(visibleBarsIcon, (component as javax.swing.JLabel).icon)
        } finally {
            Disposer.dispose(widget)
        }
    }
}
