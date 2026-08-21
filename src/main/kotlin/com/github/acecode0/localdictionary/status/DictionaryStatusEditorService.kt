package com.github.acecode0.localdictionary.status

import com.github.acecode0.localdictionary.dictionary.DictionaryLookupService
import com.github.acecode0.localdictionary.dictionary.IdentifierAtOffset
import com.github.acecode0.localdictionary.documentation.DictionaryDocumentationSettings
import com.intellij.openapi.Disposable
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.service
import com.intellij.openapi.diagnostic.logger
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.editor.EditorFactory
import com.intellij.openapi.editor.event.CaretEvent
import com.intellij.openapi.editor.event.CaretListener
import com.intellij.openapi.editor.event.EditorFactoryEvent
import com.intellij.openapi.editor.event.EditorFactoryListener
import com.intellij.openapi.editor.event.SelectionEvent
import com.intellij.openapi.editor.event.SelectionListener
import com.intellij.util.Alarm
import java.awt.event.FocusAdapter
import java.awt.event.FocusEvent
import java.util.concurrent.CancellationException
import java.util.concurrent.atomic.AtomicLong

@Service(Service.Level.APP)
class DictionaryStatusEditorService : Disposable, CaretListener, SelectionListener, EditorFactoryListener {
    private val refreshAlarm = Alarm(Alarm.ThreadToUse.SWING_THREAD, this)
    private val latestRequest = AtomicLong()
    private val focusListener = object : FocusAdapter() {
        override fun focusGained(event: FocusEvent) = refresh(event.component as? javax.swing.JComponent)

        override fun focusLost(event: FocusEvent) {
            latestRequest.incrementAndGet()
            refreshAlarm.cancelAllRequests()
            service<DictionaryStatus>().clear()
        }
    }

    init {
        val editorFactory = EditorFactory.getInstance()
        editorFactory.eventMulticaster.apply {
            addCaretListener(this@DictionaryStatusEditorService, this@DictionaryStatusEditorService)
            addSelectionListener(this@DictionaryStatusEditorService, this@DictionaryStatusEditorService)
        }
        editorFactory.addEditorFactoryListener(this, this)
        editorFactory.allEditors.forEach { it.contentComponent.addFocusListener(focusListener) }
    }

    override fun editorCreated(event: EditorFactoryEvent) {
        event.editor.contentComponent.addFocusListener(focusListener)
    }

    override fun editorReleased(event: EditorFactoryEvent) {
        event.editor.contentComponent.removeFocusListener(focusListener)
    }

    override fun caretPositionChanged(event: CaretEvent) = refresh(event.editor)

    override fun selectionChanged(event: SelectionEvent) = refresh(event.editor)

    private fun refresh(component: javax.swing.JComponent?) {
        val editor = EditorFactory.getInstance().allEditors.firstOrNull { it.contentComponent === component }
        if (editor == null) service<DictionaryStatus>().clear() else refresh(editor)
    }

    private fun refresh(editor: Editor) {
        val request = latestRequest.incrementAndGet()
        refreshAlarm.cancelAllRequests()
        refreshAlarm.addRequest({
            val settings = service<DictionaryDocumentationSettings>()
            if (!settings.statusBarEnabled) {
                service<DictionaryStatus>().clear()
                return@addRequest
            }
            if (!editor.contentComponent.isFocusOwner) {
                if (EditorFactory.getInstance().allEditors.none { it.contentComponent.isFocusOwner }) {
                    service<DictionaryStatus>().clear()
                }
                return@addRequest
            }
            val selection = editor.selectionModel.selectedText
            val identifier = selection?.takeIf(IdentifierAtOffset::isIdentifier)
                ?: IdentifierAtOffset.extract(editor.document.charsSequence, editor.caretModel.offset)
            if (identifier == null) {
                service<DictionaryStatus>().clear()
                return@addRequest
            }
            ApplicationManager.getApplication().executeOnPooledThread {
                try {
                    if (request != latestRequest.get()) return@executeOnPooledThread
                    val result = service<DictionaryLookupService>().lookupResult(identifier)
                    ApplicationManager.getApplication().invokeLater {
                        if (request != latestRequest.get()) return@invokeLater
                        if (result.definitions.isEmpty()) service<DictionaryStatus>().clear()
                        else service<DictionaryStatus>().reportDefinitions(result)
                    }
                } catch (_: CancellationException) {
                    // IntelliJ cancels stale caret requests when a newer request supersedes them.
                } catch (error: Exception) {
                    ApplicationManager.getApplication().invokeLater {
                        if (request == latestRequest.get()) {
                            LOG.warn("Local Dictionary status lookup failed", error)
                            service<DictionaryStatus>().reportError(error)
                        }
                    }
                }
            }
        }, REFRESH_DELAY_MILLIS)
    }

    override fun dispose() = Unit

    private companion object {
        const val REFRESH_DELAY_MILLIS = 100
        val LOG = logger<DictionaryStatusEditorService>()
    }
}
