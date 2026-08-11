package com.github.acecode0.localdictionary.hover

import com.github.acecode0.localdictionary.dictionary.DictionaryLookupService
import com.github.acecode0.localdictionary.status.DictionaryStatus
import com.intellij.openapi.Disposable
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.service
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.editor.EditorFactory
import com.intellij.openapi.editor.event.EditorMouseEvent
import com.intellij.openapi.editor.event.EditorMouseMotionListener
import com.intellij.openapi.ui.popup.Balloon
import com.intellij.openapi.ui.popup.JBPopupFactory
import com.intellij.ui.awt.RelativePoint
import com.intellij.util.Alarm
import java.awt.Point
import java.util.concurrent.atomic.AtomicLong
import javax.swing.JTextArea

@Service(Service.Level.APP)
class DictionaryHoverService : Disposable, EditorMouseMotionListener {
    private val lookupService = service<DictionaryLookupService>()
    private val status = service<DictionaryStatus>()
    private val alarm = Alarm(Alarm.ThreadToUse.SWING_THREAD, this)
    private val delayController = HoverDelayController(object : HoverScheduler {
        override fun cancelAll() {
            alarm.cancelAllRequests()
        }

        override fun schedule(delayMillis: Int, action: () -> Unit) {
            alarm.addRequest(action, delayMillis)
        }
    })
    private val latestRequest = AtomicLong()
    private var translationBalloon: Balloon? = null

    init {
        EditorFactory.getInstance().eventMulticaster.addEditorMouseMotionListener(this, this)
    }

    override fun mouseMoved(event: EditorMouseEvent) {
        val editor = event.editor
        val request = latestRequest.incrementAndGet()
        val pointer = Point(event.mouseEvent.point)
        hideTranslationBalloon()
        val identifier = identifierAt(editor, pointer.x, pointer.y)
        if (identifier == null) {
            delayController.cancel()
            return
        }
        delayController.schedule {
            ApplicationManager.getApplication().executeOnPooledThread {
                try {
                    if (request != latestRequest.get()) return@executeOnPooledThread
                    val definitions = lookupService.lookupIdentifier(identifier)
                    ApplicationManager.getApplication().invokeLater {
                        if (request != latestRequest.get()) return@invokeLater
                        if (definitions.isEmpty()) {
                            status.reportMissing()
                        } else {
                            val (word, translation) = definitions.first()
                            status.reportDefinition(word, translation)
                            showTranslationBalloon(
                                editor,
                                pointer,
                                definitions.joinToString("\n") { (definitionWord, definition) -> "$definitionWord: $definition" },
                            )
                        }
                    }
                } catch (error: Exception) {
                    ApplicationManager.getApplication().invokeLater {
                        if (request == latestRequest.get()) {
                            status.reportError(error)
                        }
                    }
                }
            }
        }
    }

    override fun mouseDragged(event: EditorMouseEvent) = Unit

    override fun dispose() {
        latestRequest.incrementAndGet()
        delayController.cancel()
        hideTranslationBalloon()
    }

    private fun identifierAt(editor: Editor, x: Int, y: Int): String? {
        val offset = editor.logicalPositionToOffset(editor.xyToLogicalPosition(java.awt.Point(x, y)))
        val text = editor.document.charsSequence
        if (offset !in text.indices || !isIdentifierCharacter(text[offset])) return null

        var start = offset
        var end = offset + 1
        while (start > 0 && isIdentifierCharacter(text[start - 1])) start--
        while (end < text.length && isIdentifierCharacter(text[end])) end++
        return text.subSequence(start, end).toString()
    }

    private fun isIdentifierCharacter(character: Char) = character == '_' || character.isLetterOrDigit()

    private fun showTranslationBalloon(editor: Editor, pointer: Point, text: String) {
        hideTranslationBalloon()
        translationBalloon = JBPopupFactory.getInstance()
            .createBalloonBuilder(
                JTextArea(text).apply {
                    isEditable = false
                    isFocusable = false
                    isOpaque = false
                },
            )
            .setAnimationCycle(0)
            .setCloseButtonEnabled(false)
            .setHideOnAction(false)
            .setHideOnClickOutside(false)
            .setHideOnKeyOutside(false)
            .createBalloon()
            .also { balloon ->
                balloon.show(RelativePoint(editor.contentComponent, pointer), Balloon.Position.above)
            }
    }

    private fun hideTranslationBalloon() {
        translationBalloon?.hide()
        translationBalloon = null
    }
}
