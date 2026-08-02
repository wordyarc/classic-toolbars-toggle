package dev.ashenarx

import com.intellij.openapi.application.EDT
import com.intellij.openapi.diagnostic.logger
import com.intellij.openapi.project.Project
import com.intellij.openapi.startup.ProjectActivity
import com.intellij.openapi.util.Disposer
import com.intellij.openapi.wm.StatusBarWidget
import com.intellij.openapi.wm.WindowManager
import com.intellij.openapi.wm.impl.status.IdeStatusBarImpl
import com.intellij.ui.NewUI
import dev.ashenarx.widget.ToolWindowsWidget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.withContext
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Method
import kotlin.coroutines.Continuation
import kotlin.coroutines.intrinsics.suspendCoroutineUninterceptedOrReturn

class ToolWindowBarsStartupActivity : ProjectActivity {
    override suspend fun execute(project: Project) {
        if (!NewUI.isEnabled()) return

        val statusBar = WindowManager.getInstance().getStatusBar(project) as? IdeStatusBarImpl
        if (statusBar == null) {
            LOG.warn("The project status bar is not an IdeStatusBarImpl")
            return
        }
        if (statusBar.getWidget(ToolWindowsWidget.WIDGET_ID) != null) return

        val widget = withContext(Dispatchers.EDT) {
            val listenerDisposable = Disposer.newDisposable("Tool Window Bars widget listeners")
            ToolWindowsWidget(listenerDisposable, statusBar).also {
                Disposer.register(it, listenerDisposable)
            }
        }

        try {
            addWidgetToLeft(statusBar, widget)
            awaitCancellation()
        } finally {
            withContext(NonCancellable + Dispatchers.EDT) {
                if (statusBar.getWidget(ToolWindowsWidget.WIDGET_ID) === widget) {
                    statusBar.removeWidget(ToolWindowsWidget.WIDGET_ID)
                } else {
                    Disposer.dispose(widget)
                }
            }
        }
    }

    private suspend fun addWidgetToLeft(statusBar: IdeStatusBarImpl, widget: StatusBarWidget) {
        suspendCoroutineUninterceptedOrReturn<Unit> { continuation ->
            try {
                ADD_WIDGET_TO_LEFT.invoke(statusBar, widget, continuation)
            } catch (exception: InvocationTargetException) {
                throw exception.targetException
            }
        }
    }

    private companion object {
        val LOG = logger<ToolWindowBarsStartupActivity>()

        val ADD_WIDGET_TO_LEFT: Method = IdeStatusBarImpl::class.java.methods.single { method ->
            method.name.startsWith("addWidgetToLeft") &&
                method.parameterTypes.contentEquals(
                    arrayOf(StatusBarWidget::class.java, Continuation::class.java),
                )
        }
    }
}
